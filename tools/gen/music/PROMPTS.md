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
