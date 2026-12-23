import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import java.util.zip.GZIPInputStream;
import java.util.zip.InflaterInputStream;

/**
 * Finds a block with its own data (an Uplink, a chest, a machine) anywhere in a saved world, in every dimension, and says
 * where each one is. It reads the world's region files and never writes to them.
 *
 *   java tools/FindBlock.java [block id] [world folder]
 *
 * The block defaults to eternalblade:uplink, and the world to every world in the pack's CurseForge profile (the same
 * place update-profile.sh looks). Save and quit to the title screen first: a block set down since the last save isn't in
 * the files yet. Only blocks that keep data are found, since those are saved one by one with their coordinates.
 */
public class FindBlock {
    static final AtomicInteger CHUNKS = new AtomicInteger(), SKIPPED = new AtomicInteger();

    record Found(String dimension, int x, int y, int z, String owner) {}

    public static void main(String[] args) throws IOException {
        String id = args.length > 0 ? args[0] : "eternalblade:uplink";
        List<Path> worlds = args.length > 1 ? List.of(Path.of(args[1])) : worlds();
        if (worlds.isEmpty()) {
            System.err.println("No worlds found. Give the world's folder: java tools/FindBlock.java " + id + " \"<...>/saves/<world>\"");
            System.exit(1);
        }
        for (Path world : worlds) {
            if (!Files.isDirectory(world)) {
                System.err.println("There's no folder " + world);
                System.exit(1);
            }
            CHUNKS.set(0);
            SKIPPED.set(0);
            List<Found> found = search(world, id);
            System.out.println(world.getFileName() + ": " + (found.isEmpty() ? "no " + id : found.size() + " x " + id) + " ("
                    + CHUNKS + " chunks searched)");
            for (Found f : found) {
                System.out.println("  " + f.x + " " + f.y + " " + f.z + "  in " + f.dimension + (f.owner.isEmpty() ? "" : ", placed by " + f.owner));
                System.out.println("      /execute in " + f.dimension + " run tp @s " + f.x + " " + (f.y + 1) + " " + f.z);
            }
            if (SKIPPED.get() > 0) System.out.println("  Note: " + SKIPPED + " chunks couldn't be read, so this may not be all of them.");
        }
    }

    /** Every world in the pack's profile: under the home folder on Windows, under Documents on a Mac. */
    static List<Path> worlds() throws IOException {
        List<Path> worlds = new ArrayList<>();
        Path home = Path.of(System.getProperty("user.home"));
        for (String base : List.of("curseforge", "Documents/curseforge")) {
            Path saves = home.resolve(base + "/minecraft/Instances/The Eternal Blade/saves");
            if (!Files.isDirectory(saves)) continue;
            try (Stream<Path> list = Files.list(saves)) {
                list.filter(p -> Files.exists(p.resolve("level.dat"))).sorted().forEach(worlds::add);
            }
        }
        return worlds;
    }

    static List<Found> search(Path world, String id) throws IOException {
        List<Path> regions;
        try (Stream<Path> walk = Files.walk(world)) {
            regions = walk.filter(p -> p.getFileName().toString().endsWith(".mca") && p.getParent().getFileName().toString().equals("region")).toList();
        }
        byte[] needle = id.getBytes(StandardCharsets.UTF_8);
        return regions.parallelStream().flatMap(region -> scan(world, region, id, needle).stream())
                .sorted(java.util.Comparator.comparing(Found::dimension).thenComparing(Found::x).thenComparing(Found::z)).toList();
    }

    /** The dimension a region file belongs to, from its folder: dimensions/<mod>/<name>/region, or the older DIM-1, DIM1 and none. */
    static String dimension(Path world, Path region) {
        String folder = world.relativize(region.getParent()).toString().replace('\\', '/');
        folder = folder.equals("region") ? "" : folder.substring(0, folder.length() - "/region".length());
        if (folder.isEmpty()) return "minecraft:overworld";
        if (folder.equals("DIM-1")) return "minecraft:the_nether";
        if (folder.equals("DIM1")) return "minecraft:the_end";
        String name = folder.startsWith("dimensions/") ? folder.substring("dimensions/".length()) : folder;
        return name.replaceFirst("/", ":");
    }

    /** A region file: 1,024 chunks, each found from a table at the front (offset and length in 4 KiB sectors). */
    static List<Found> scan(Path world, Path region, String id, byte[] needle) {
        List<Found> found = new ArrayList<>();
        try (FileChannel file = FileChannel.open(region, StandardOpenOption.READ)) {
            if (file.size() < 8192) return found;
            ByteBuffer table = read(file, 0, 4096);
            for (int i = 0; i < 1024; i++) {
                int entry = table.getInt(i * 4);
                if (entry == 0) continue;
                try {
                    ByteBuffer head = read(file, (entry >>> 8) * 4096L, 5);
                    int length = head.getInt(0), kind = head.get(4) & 0xFF;
                    byte[] packed;
                    if ((kind & 0x80) != 0) { // too big for the region file, so in a file of its own
                        String[] at = region.getFileName().toString().split("\\.");
                        int cx = Integer.parseInt(at[1]) * 32 + i % 32, cz = Integer.parseInt(at[2]) * 32 + i / 32;
                        packed = Files.readAllBytes(region.resolveSibling("c." + cx + "." + cz + ".mcc"));
                    } else {
                        packed = read(file, (entry >>> 8) * 4096L + 5, length - 1).array();
                    }
                    byte[] chunk = unpack(packed, kind & 0x7F);
                    CHUNKS.incrementAndGet();
                    if (contains(chunk, needle)) blocks(chunk, id, dimension(world, region), found);
                } catch (IOException | RuntimeException e) {
                    SKIPPED.incrementAndGet();
                }
            }
        } catch (IOException e) {
            System.err.println("Couldn't read " + region + ": " + e.getMessage());
        }
        return found;
    }

    static ByteBuffer read(FileChannel file, long at, int length) throws IOException {
        if (length < 0 || at + length > file.size()) throw new IOException("past the end of the file");
        ByteBuffer buffer = ByteBuffer.allocate(length);
        while (buffer.hasRemaining()) if (file.read(buffer, at + buffer.position()) < 0) throw new IOException("the file ended early");
        return buffer.flip();
    }

    static byte[] unpack(byte[] packed, int kind) throws IOException {
        InputStream in = new ByteArrayInputStream(packed);
        try (InputStream out = switch (kind) {
            case 1 -> new GZIPInputStream(in);
            case 2 -> new InflaterInputStream(in);
            case 3 -> in;
            default -> throw new IOException("compression " + kind + " isn't one this reads");
        }) {
            return out.readAllBytes();
        }
    }

    static boolean contains(byte[] in, byte[] needle) {
        outer:
        for (int i = 0; i <= in.length - needle.length; i++) {
            for (int j = 0; j < needle.length; j++) if (in[i + j] != needle[j]) continue outer;
            return true;
        }
        return false;
    }

    /** The chunk's block_entities list holds each block with data: its id and where it is. */
    static void blocks(byte[] chunk, String id, String dimension, List<Found> found) throws IOException {
        DataInputStream in = new DataInputStream(new ByteArrayInputStream(chunk));
        byte type = in.readByte();
        in.readUTF();
        if (!(tag(in, type) instanceof Map<?, ?> root) || !(root.get("block_entities") instanceof List<?> all)) return;
        for (Object one : all) {
            if (one instanceof Map<?, ?> block && id.equals(block.get("id"))
                    && block.get("x") instanceof Integer x && block.get("y") instanceof Integer y && block.get("z") instanceof Integer z) {
                found.add(new Found(dimension, x, y, z, block.get("owner_name") instanceof String owner ? owner : ""));
            }
        }
    }

    /** One value of Minecraft's NBT format. */
    static Object tag(DataInputStream in, byte type) throws IOException {
        return switch (type) {
            case 1 -> in.readByte();
            case 2 -> in.readShort();
            case 3 -> in.readInt();
            case 4 -> in.readLong();
            case 5 -> in.readFloat();
            case 6 -> in.readDouble();
            case 7 -> skip(in, in.readInt());
            case 8 -> in.readUTF();
            case 9 -> {
                byte of = in.readByte();
                int size = in.readInt();
                List<Object> list = new ArrayList<>();
                for (int i = 0; i < size; i++) list.add(tag(in, of));
                yield list;
            }
            case 10 -> {
                Map<String, Object> map = new LinkedHashMap<>();
                for (byte of = in.readByte(); of != 0; of = in.readByte()) {
                    String name = in.readUTF();
                    map.put(name, tag(in, of));
                }
                yield map;
            }
            case 11 -> skip(in, in.readInt() * 4L);
            case 12 -> skip(in, in.readInt() * 8L);
            default -> throw new IOException("unknown tag " + type);
        };
    }

    static Object skip(DataInputStream in, long bytes) throws IOException {
        in.skipNBytes(bytes);
        return bytes;
    }
}
