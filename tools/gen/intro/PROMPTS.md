# The intro's paintings

The prompts for the telling's title cards (the intro a player sees the first time they join), and the paintings made
from them (`1.webp` to `6.webp`, by ChatGPT). Save a painting here as `<n>.png`, `.webp` or `.jpg` and run
`python3 -I tools/gen/intro_art.py .`: it crops the painting to 16:9 from the middle,
scales it to 1280 x 720, and uses it in place of the drawn card. A card with no painting here keeps its drawing.
Card 7 is the pack's key art (`config/fml/eternal-blade-loading.png`) unless a `7.png` is put here too.

Each card's line of the legend is drawn over the bottom of the picture, so keep the lower fifth calm and darkish.
Wide (landscape) images fit best; a 3:2 one loses a strip off the top and bottom, so keep what matters away from
those edges.

Every prompt ends with the same style, so the cards match the key art and each other:

> Style: Minecraft-style voxel world, painterly digital illustration in the style of a cinematic game poster, rich
> detail, soft volumetric light, deep blue and violet palette with warm gold accents. Wide landscape composition.
> No text, letters, logos, borders or UI. Keep the bottom fifth of the image calm and fairly dark.

## 1. Halcyon

> A peaceful alien world at a dusk that never ends: a deep blue sky fading to violet, early stars, a pale moon low on
> the right. Floating islands of grass and stone drift at different heights, roots hanging beneath them. In the
> middle distance, on a plateau above a still lake, stands a city of nine slender towers of pale stone and brass,
> their windows glowing warm gold, reflected in the water. Calm, orderly, beautiful. (Style.)

## 2. The Meridian and their machine

> The same dusk-lit world. A colossal spire of dark stone and brass rises from the city, and at its top hangs a
> glowing golden core inside two turning brass rings. The clouds around it circle in neat, perfect rings, like
> weather on a schedule. At the spire's foot, on a wide stone platform, stand nine small figures in long engineers'
> coats, seen from behind, looking up at what they built. Wonder and pride. (Style.)

## 3. Entropy

> The same spire, gone wrong: its core now a cracked, glowing violet orb, its brass rings broken and tilted. Violet
> lightning forks down from it into the city. The ordered rings of cloud have torn into a spiralling storm. The
> towers are coming apart into floating cubes, block by block, drifting upward as if the world is being unmade. Dark
> violet and black, lit by the lightning. Dread. (Style.)

## 4. The Fold

> A pocket of nothing: deep black space. At its heart floats a cube of cracked violet-grey stone, its fissures glowing
> bright violet, with broken fragments orbiting it in a slow ring. Around it, a sphere of darkness is held shut by
> nine glowing sigils spaced evenly in a circle, alternating gold and cyan, joined by faint lines of light like a
> lock. Imprisoned, contained, but straining. (Style.)

## 5. The Waygate

> A massive stone archway of carved blocks stands in a violet storm, rain slanting through the dark, violet
> lightning in the distance. Through the arch is a different world in bright daylight: green rolling hills, oak
> trees, blue sky, a warm sun (a Minecraft overworld). Nine figures in long engineers' coats walk in a line toward
> the light, seen from behind, the first already stepping through, the last still in the storm. Escape and hope.
> (Style.)

## 6. The nine vaults

> A wide panorama of a Minecraft overworld at night under a starry sky and a bright moon. On the left, the sea, with
> the teal glow of an ocean monument beneath the waves; a dark forest with the silhouette of a woodland mansion;
> snowy mountains; on the right, a volcano glowing red. Nine thin pillars of golden light rise into the sky from
> scattered, dangerous places: one from under the sea, one from the mansion, one from a mountain peak, one from the
> volcano, one rising toward the moon. A trail waiting to be followed. (Style.)

## 7. The Fold is failing (optional)

The pack's key art already fills this card. To replace it:

> A lone adventurer with a backpack and a red scarf stands on a ruined stone ledge at dusk, looking out over a vast
> valley of ruins, waterfalls and floating islands. Far off, a giant ancient sword stands planted in a ruined
> temple, and in the violet sky a dark cracked cube glows, ringed by fragments, with thin cracks spreading through the
> sky around it. The start of a long journey. (Style.)
