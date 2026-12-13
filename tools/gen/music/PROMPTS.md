# The pack's music

Prompts for a music AI, and the tracks made from them. Save a track here (`<name>.mp3`, `.wav`, `.flac` or `.ogg`) and
run `python3 -I tools/gen/music.py .`: it brings the track to the same loudness as the others and writes it into the
companion mod as `sounds/music/<name>.ogg`. A new track also needs a sound event (`registry/ModSounds`), an entry in
`sounds.json` (`tools/gen/gen_data.py`) and somewhere to play (`client/ThemeMusic`).

Set the generator to instrumental, make a few takes and keep the best, and name no composer or game in the prompt.
Check its terms allow handing the music out with the pack: free plans usually don't (Suno's, makebestmusic.com's).
Make the tracks while subscribed: Suno doesn't license songs made before.

## theme.mp3: the main theme, "Blocks at Dusk"

Made on Suno with a Pro plan, which gives a commercial licence for songs made while subscribed. Plays on the title
screen and every other screen with no world loaded, and under the legend's telling.

**Style:** ambient instrumental, gentle solo piano, warm analog synth pads, soft strings, slow tempo around 70 bpm,
wistful and hopeful, spacious reverb, video game soundtrack

**Description:** An original instrumental theme for a fantasy adventure game called The Eternal Blade, set in a world
built of blocks. Calm, wistful and a little mysterious, like walking alone at dusk. It opens with a sparse, slow solo
piano melody over soft, warm synth pads, with lots of space between the notes. The melody is simple and memorable: a
phrase that rises and then falls gently back home, repeated with small changes. About halfway through, low strings and a
faint choir-like pad swell in. The harmony darkens for a while, with minor chords and a distant low rumble, as if
something dangerous is stirring far away. Then it clears, and the opening piano melody returns, more hopeful than
before. It ends quietly on a held piano chord that fades into the pads. No vocals, no lyrics, no drums or percussion.
Gentle throughout and never loud, so it can sit under gameplay. About two and a half minutes long.

## Variations

All are made. Make each from the main theme with the generator's cover, remix or extend feature where it has one, so the melody
carries over.

### halcyon.mp3: Halcyon (chapter 7), "Islands at Dusk", while in Halcyon

Made on Suno with a Pro plan, from this prompt.

**Style:** ambient instrumental, melancholic solo piano, airy synth pads, distant thunder, slow 60 bpm, vast and
lonely, spacious reverb, video game soundtrack

**Description:** A variation on the main theme for a lost world held at dusk forever, where floating islands drift over
ruined towns and storms never stop. The theme's simple piano melody (a phrase that rises and falls gently back home)
returns slower and more broken, with long pauses, as if remembered rather than played. Wide, airy pads and soft
wind-like textures fill the space. Distant rolling thunder and faint rain sit far in the background, never loud. Now
and then a high, glassy bell tone echoes the melody, like something left behind by the people who lived here.
Beautiful but sad. No vocals, no drums. About three minutes, ending as quietly as it began so it can play again without
a jump.

### entropy.mp3: the Fold, during the fight with Entropy, "Cracked Violet Stone"

Made on Suno with a Pro plan, from this prompt.

**Style:** dark orchestral, driving low strings, deep synth bass, heavy taiko and timpani, distorted pulses, choir,
tense, epic boss battle, 120 bpm, video game soundtrack

**Description:** A dark, intense variation on the main theme for the final battle against Entropy, a machine that
unmakes everything it touches, inside a prison dimension of cracked violet stone. It opens with a low, pulsing synth
drone and deep drums building tension. Then driving low strings take up the main theme's melody in a minor key, harsh
and urgent, under a powerful choir. Glitching, crackling electronic textures cut through now and then, as if the music
itself is being torn apart. Midway there's a short, quieter moment where a lone piano plays the original melody gently,
a reminder of what's at stake, before everything crashes back in harder. Relentless and heroic. No lyrics; wordless
choir only. About three minutes, staying at full intensity to the end with no big finale, so it can repeat for as long
as the fight lasts.

### ending.mp3: the ending, under the closing text, "The Final Homecoming"

Made on Suno with a Pro plan, from this prompt.

**Style:** cinematic orchestral, warm solo piano, soaring strings, gentle choir, emotional, triumphant then peaceful,
72 bpm, video game soundtrack

**Description:** The full, final version of the main theme, for the ending of a long adventure. The fight is over and
the world is saved. It begins with the solo piano melody exactly as in the main theme, quiet and familiar. Then strings
join, then a warm, wordless choir, and the melody grows into a full, soaring orchestral statement: triumphant and
emotional, the theme at its most complete. After the peak it settles down again, layer by layer, until only the piano
is left, playing the melody one last time, slower. It ends on a long, soft, hopeful chord. Gratitude and rest, a sense
of coming home. No lyrics. About three and a half minutes.

### vault.mp3: the sting, the first time a vault's door opens

Made on Suno with a Pro plan, from this prompt.

**Style:** short orchestral fanfare, bright piano, shimmering bells, warm strings swell, magical, triumphant, video
game reward sound

**Description:** A very short musical cue, 6 to 10 seconds, for the moment a sealed ancient vault opens or a legendary
artifact is finished. A bright piano plays the first few notes of the main theme's melody, answered by shimmering bells
and a quick, warm swell of strings that resolves on a full major chord and rings out. Magical and rewarding, but brief.
No vocals, no drums.

## The rest

Thirteen more, all made, for fifteen downloads, keeping two for retakes (a sting that runs long, a loop with a jump in it). Make the
variations from the main theme with Suno's cover or extend feature, as before, so the melody carries over; the second
phase of the fight is made from "Cracked Violet Stone" instead. A track that repeats (marked "loops") should end as it
began, with no big finale, so it can start again without a jump. Each needs wiring up once it's here; where it plays
is the plan.

### Story moments

#### ada.mp3: Ada's theme, from her cell opening until the ending

Made on Suno with a Pro plan, from this prompt.

**Style:** intimate instrumental, music box and solo piano, soft cello, warm pads, tender, hopeful, 66 bpm, video game
soundtrack

**Description:** A gentle variation on the main theme for a character who sealed herself away in a frozen moment to
guard a prison, and has just been woken after a very long time. It opens with the theme's simple melody (a phrase that
rises and falls gently back home) on a delicate music box, slightly slow, as if a clock is starting again. A soft solo
piano joins and answers it, then a warm cello carries the melody, tender and a little amused, like an old friend
catching up. A faint pad underneath grows brighter toward the end, leading toward home. Quiet, personal and warm,
never grand. No vocals, no drums. About two minutes, ending softly on a held chord.

#### fold.mp3: the Fold, outside the fight (loops)

Made on Suno with a Pro plan, from this prompt.

**Style:** dark ambient, deep drones, distant metallic resonances, sparse detuned piano, eerie, still, 50 bpm, video
game soundtrack

**Description:** Ambient music for a prison dimension of cracked violet stone floating in nothing, where a machine that
unmakes everything waits. Deep, slowly shifting drones and low hums, like enormous machinery heard through walls.
Faint metallic pings and glassy resonances drift past now and then. Every so often a few notes of the main theme's
melody appear on a detuned, distant piano, broken off before they finish, as if the place itself is unmaking them.
Uneasy and lonely, never loud, with no beat. No vocals, no drums. About three minutes, the same at the end as at the
start.

#### entropy2.mp3: the fight's second half, once the crystals light again (loops)

Made on Suno with a Pro plan, from this prompt.

Make this one from entropy.mp3 with Suno's cover or extend feature.

**Style:** dark orchestral, faster driving strings, heavy taiko, distorted synth bass, glitching electronics, full
choir, desperate, epic boss battle, 135 bpm, video game soundtrack

**Description:** The second, harder phase of the final battle against Entropy, after it has drawn new power and raised
its shield again. Faster and heavier than the first phase, the same dark minor-key take on the main theme's melody
now played by full strings and brass over relentless drums. The electronic glitches are louder and more frequent,
tearing through the orchestra, and the choir is urgent. No quiet moment this time: it pushes forward the whole way,
desperate but heroic. No lyrics; wordless choir only. About three minutes, at full intensity to the end with no finale.

#### blade.mp3: the sting, when the Eternal Forge finishes the Eternal Blade

Made on Suno with a Pro plan, from this prompt.

**Style:** short orchestral fanfare, full brass, soaring strings, choir, bells, timpani roll, triumphant, legendary,
video game reward sound

**Description:** A short, grand musical cue, 10 to 15 seconds, for the moment a legendary sword is finally forged after
a whole adventure. A timpani roll and rising strings lead into the first notes of the main theme's melody played boldly
by full brass and choir, with bright bells ringing over it, resolving on a huge, shining major chord that rings out and
fades. The biggest reward in the game: awe and triumph. No lyrics; wordless choir only.

#### relic.mp3: the sting, when a Relic is made

Made on Suno with a Pro plan, from this prompt.

**Style:** short magical cue, bright celesta, plucked harp, soft string swell, wonder, video game item reward sound

**Description:** A very short musical cue, 4 to 6 seconds, for crafting an ancient artifact. A bright celesta plays the
first four notes of the main theme's melody, answered by a quick harp flourish and a small, warm string swell that
resolves on a major chord. Smaller and lighter than a big fanfare, satisfying enough to hear nine times. No vocals, no
drums.

### Places

#### breach.mp3: the Breach, while a Breach Stabilizer holds its crack open (loops)

Made on Suno with a Pro plan, from this prompt.

**Style:** tense electronic orchestral, ticking pulse, low strings ostinato, metallic percussion, rising synths,
suspense, defend the machine, 110 bpm, video game soundtrack

**Description:** Music for defending a humming machine for five minutes while it holds open a crack into a prison
dimension, and things reach through. A steady ticking pulse, like a countdown, under an anxious ostinato in low strings.
Metallic hits and crackling electronic bursts suggest something trying to break through. The main theme's melody
appears in fragments on a high, strained synth, never completed. Tense and driving but less overwhelming than a final
battle: this is a first glimpse of the enemy. No vocals. About three minutes, steady to the end.

#### maelstrom.mp3: the Maelstrom in Halcyon, near the engine's ruins (loops)

Made on Suno with a Pro plan, from this prompt.

**Style:** stormy orchestral, roaring low brass, churning strings, mechanical rhythmic percussion, wind and thunder
textures, urgent, epic, 100 bpm, video game soundtrack

**Description:** Music for crossing an endless superstorm around the ruins of a giant ancient weather machine, through
tornadoes and earthquakes, to tear out its still-beating heart. Churning strings swirl like wind, low brass roars like
the storm, and a heavy mechanical rhythm, like great gears and pistons, drives underneath. The main theme's melody
breaks through on horns now and then, defiant, before being swept away. Thunder and wind blend into the music. Urgent
and huge. No vocals. About three minutes, the same intensity at the end as at the start.

#### archive.mp3: Dov Arkell's Archive, deep in an Ancient City (loops)

Made on Suno with a Pro plan, from this prompt.

**Style:** dark ambient, very quiet, low sustained cello, soft choir pad, distant chimes, deep reverb, reverent,
hushed, 55 bpm, video game soundtrack

**Description:** Very quiet music for creeping through a vast, dark underground library of an ancient civilization,
hidden inside a city where a blind monster listens for every sound. Low, sustained cello notes and a faint wordless
choir pad, far away. Soft chimes ring once in a while like distant crystals. Fragments of the main theme's melody on
the cello, slow and reverent, like reading the last pages of a long story. Hushed and careful, never sudden or loud.
No vocals, no drums. About three minutes, ending as quietly as it began.

#### mining.mp3: the mining dimension (loops)

Made on Suno with a Pro plan, from this prompt.

**Style:** calm ambient electronic, soft plucked synth arpeggios, warm bass, gentle piano, light steady pulse, focused,
relaxed, 80 bpm, video game soundtrack

**Description:** Relaxed background music for long sessions of digging and building in a quiet, flat world made for
mining. Soft plucked synth patterns repeat and slowly change, over a warm bass and a light, steady pulse like a
heartbeat. Now and then a gentle piano plays a few notes of the main theme's melody, then steps back. Focused and
comfortable, never demanding attention. No vocals, no heavy drums. About four minutes, the same at the end as at the
start.

### Everyday, mixed in with vanilla's game music

#### day.mp3: the overworld by day

Made on Suno with a Pro plan, from this prompt.

**Style:** ambient instrumental, gentle piano, warm strings, soft acoustic guitar, airy pads, peaceful, curious, 76
bpm, video game soundtrack

**Description:** A calm, open variation on the main theme for wandering a world of blocks on a sunny day: green hills,
forests and rivers. A gentle piano plays the theme's melody lightly, with soft guitar and warm strings around it, and
plenty of space and breath between phrases. Curious and content, with a hint of adventure further on. No vocals, no
drums. About three minutes, ending quietly.

#### night.mp3: the overworld at night

Made on Suno with a Pro plan, from this prompt.

**Style:** ambient instrumental, sparse solo piano, soft synth pads, faint chimes, calm, starry, a little lonely, 60
bpm, video game soundtrack

**Description:** A quiet variation on the main theme for a clear night in a world of blocks, under stars and a bright
moon. A sparse solo piano plays the melody slowly, with long pauses, over soft pads like night air. Faint, high chimes
glint like stars. Peaceful and a little lonely, with something watchful in the dark. No vocals, no drums. About three
minutes, ending quietly.

#### underground.mp3: caves and deep underground

Made on Suno with a Pro plan, from this prompt.

**Style:** dark ambient, low drones, echoing piano, dripping water textures, deep reverb, mysterious, 55 bpm, video
game soundtrack

**Description:** A low, echoing variation on the main theme for exploring deep caves of stone and ore. Low drones hum
like the earth itself, with soft drips and distant echoes. An echoing piano plays fragments of the melody far off, as
if heard down a long tunnel. Mysterious and a bit tense, but calm enough to mine to. No vocals, no drums. About three
minutes, ending quietly.

#### journal.mp3: the sting, when a Meridian journal is picked up

Made on Suno with a Pro plan, from this prompt.

**Style:** tiny musical cue, soft piano, gentle bell, warm, discovery, video game pickup sound

**Description:** A tiny musical cue, 2 to 3 seconds, for finding an old journal left by an ancient engineer. A soft
piano plays the first three notes of the main theme's melody, with a gentle bell on the last one that rings out
briefly. Warm and curious, like opening a letter. No vocals, no drums.
