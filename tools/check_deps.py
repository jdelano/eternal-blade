"""Check a packwiz pack's mods against each other, using each jar's own metadata.

Downloads one jar at a time from the CurseForge CDN into a scratch folder, reads
META-INF/neoforge.mods.toml (and the mods nested under META-INF/jarjar), then deletes it.
Reports required dependencies that no mod in the pack provides or whose version doesn't fit,
declared incompatibilities that apply, and Minecraft/NeoForge version ranges that exclude the
pack's versions. Nothing in a jar is run. Each jar's metadata is cached in the scratch folder,
so a second run only downloads mods that changed.

usage: python3 -I tools/check_deps.py <pack dir> <scratch dir> <report json>
Exits with status 1 if it finds a problem.
"""
import io
import json
import os
import re
import sys
import tomllib
import urllib.parse
import urllib.request
import zipfile

pack_dir, scratch, out_path = sys.argv[1:4]
os.makedirs(scratch, exist_ok=True)

with open(os.path.join(pack_dir, "pack.toml"), "rb") as f:
    pack = tomllib.load(f)
MC = pack["versions"]["minecraft"]
NEO = pack["versions"]["neoforge"]


def vkey(v):
    # text qualifiers (alpha, beta, unexpanded ${...}) sort below numbers, as in Maven; the end of a version sorts between
    # the two, so a release comes after its own pre-releases (3.0 > 3.0-alpha.1) and before what follows it (3.0 < 3.0.1)
    return [(1, int(x), "") if x.isdigit() else (0, 0, x) for x in re.split(r"[.\-+]", v.strip()) if x] + [(0.5, 0, "")]


def in_range(version, spec):
    """Maven version range check, good enough for mods.toml ranges."""
    if not spec or spec.strip() in ("*", ""):
        return True
    v = vkey(version)
    for part in re.findall(r"[\[(][^\])]*[\])]", spec) or [spec]:
        if not part[0] in "[(":
            return vkey(part) == v or True  # a bare version is a soft requirement
        lo_inc, hi_inc = part[0] == "[", part[-1] == "]"
        body = part[1:-1]
        if "," not in body:
            if vkey(body.strip()) == v:
                return True
            continue
        lo, hi = (s.strip() for s in body.split(",", 1))
        ok = True
        if lo:
            ok &= v > vkey(lo) or (lo_inc and v == vkey(lo))
        if hi:
            ok &= v < vkey(hi) or (hi_inc and v == vkey(hi))
        if ok:
            return True
    return False


def read_mods_toml(z):
    for name in ("META-INF/neoforge.mods.toml", "META-INF/mods.toml"):
        try:
            return tomllib.loads(z.read(name).decode("utf-8", "replace"))
        except KeyError:
            continue
        except tomllib.TOMLDecodeError as e:
            return {"_error": str(e)}
    return None


def scan_jar(z, depth=0):
    """Return (mod ids provided, deps by mod id) for a jar and the jars nested in it."""
    provided, deps = {}, {}
    meta = read_mods_toml(z)
    jar_version = ""
    try:
        for line in z.read("META-INF/MANIFEST.MF").decode("utf-8", "replace").splitlines():
            if line.startswith("Implementation-Version:"):
                jar_version = line.split(":", 1)[1].strip()
    except KeyError:
        pass
    if meta and "_error" not in meta:
        for m in meta.get("mods", []):
            v = str(m.get("version", ""))
            provided[m.get("modId")] = jar_version if "${" in v else v
        d = meta.get("dependencies") or {}
        if isinstance(d, list):  # a top-level [[dependencies]] array applies to every mod in the jar
            d = {m.get("modId"): d for m in meta.get("mods", [])}
        for owner, lst in d.items():
            if isinstance(lst, list):
                deps.setdefault(owner, []).extend(lst)
    if depth < 2:
        for name in z.namelist():
            if name.startswith("META-INF/jarjar/") and name.endswith(".jar"):
                try:
                    inner = zipfile.ZipFile(io.BytesIO(z.read(name)))
                    p, _ = scan_jar(inner, depth + 1)  # nested jars provide mods; their deps are their own
                    for k, v in p.items():
                        provided.setdefault(k, v)
                except zipfile.BadZipFile:
                    pass
    return provided, deps


cache_path = os.path.join(scratch, "meta_cache.json")
cache = json.load(open(cache_path)) if os.path.exists(cache_path) else {}
results = {}
mods_dir = os.path.join(pack_dir, "mods")
for fn in sorted(os.listdir(mods_dir)):
    if not fn.endswith(".pw.toml"):
        continue
    slug = fn[: -len(".pw.toml")]
    with open(os.path.join(mods_dir, fn), "rb") as f:
        pw = tomllib.load(f)
    fid = pw["update"]["curseforge"]["file-id"]
    url = pw.get("download", {}).get("url") or "https://edge.forgecdn.net/files/%d/%d/%s" % (
        fid // 1000, fid % 1000, urllib.parse.quote(pw["filename"]))
    jar = os.path.join(scratch, "current.jar")
    entry = {"name": pw["name"], "file": pw["filename"]}
    if cache.get(slug, {}).get("file") == pw["filename"] and "error" not in cache[slug]:
        results[slug] = cache[slug]
        continue
    try:
        urllib.request.urlretrieve(url, jar)
        with zipfile.ZipFile(jar) as z:
            provided, deps = scan_jar(z)
        entry["provides"] = sorted(x for x in provided if x)
        entry["versions"] = {k: v for k, v in provided.items() if k}
        entry["deps"] = deps
    except Exception as e:  # report and carry on
        entry["error"] = "%s: %s" % (type(e).__name__, e)
    finally:
        if os.path.exists(jar):
            os.remove(jar)
    results[slug] = entry
    cache[slug] = entry
    json.dump(cache, open(cache_path, "w"))
    print(slug, "error" if "error" in entry else "ok", flush=True)

provided_by, version_of = {}, {}
for slug, e in results.items():
    for mid in e.get("provides", []):
        provided_by.setdefault(mid, slug)
        v = e.get("versions", {}).get(mid, "")
        if v and (not version_of.get(mid) or vkey(v) > vkey(version_of[mid])):
            version_of[mid] = v  # NeoForge loads the newest bundled copy
builtin = {"minecraft", "neoforge", "forge", "java", "fml", "javafml"}

problems = {"missing": [], "incompatible": [], "version": [], "errors": []}
for slug, e in results.items():
    if "error" in e:
        problems["errors"].append({"mod": slug, "error": e["error"]})
        continue
    own = set(e.get("provides", []))
    for owner, lst in e.get("deps", {}).items():
        if owner not in own:
            continue
        for d in lst:
            mid = d.get("modId")
            kind = d.get("type") or ("required" if d.get("mandatory") else "optional")
            kind = kind.lower()
            rng = d.get("versionRange", "")
            if mid == "minecraft" and not in_range(MC, rng):
                problems["version"].append({"mod": slug, "needs": "minecraft " + rng})
            elif mid == "neoforge" and not in_range(NEO, rng):
                problems["version"].append({"mod": slug, "needs": "neoforge " + rng})
            elif mid in builtin:
                continue
            elif kind == "required" and mid not in provided_by:
                problems["missing"].append({"mod": slug, "needs": mid, "range": rng})
            elif kind == "required" and version_of.get(mid) and not in_range(version_of[mid], rng):
                problems["version"].append({"mod": slug, "needs": "%s %s" % (mid, rng), "has": version_of[mid]})
            elif kind == "incompatible" and mid in provided_by and version_of.get(mid) and in_range(version_of[mid], rng):
                problems["incompatible"].append({"mod": slug, "with": mid, "range": rng, "has": version_of[mid]})
                continue

with open(out_path, "w") as f:
    json.dump({"problems": problems, "provided_by": provided_by, "mods": results}, f, indent=1)
print(json.dumps(problems, indent=1))
sys.exit(1 if any(problems.values()) else 0)
