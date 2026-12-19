# UPR-ZX, but it opens Boundless Black 2

A fork of [Universal Pokemon Randomizer ZX](https://github.com/Ajarmar/universal-pokemon-randomizer-zx) 4.6.1
that can randomize **Pokemon Boundless Black 2 v1.1.0**.

## How this was made

I wanted to randomize Boundless Black 2. I asked an AI to make it happen and went to do something else.
It came back with a few thousand lines of changes, a reverse-engineered TM table, a homemade build
pipeline and fixes for bugs I didn't know existed.

I have not read any of it.

What I can tell you is that I loaded the ROM, clicked Randomize, and the game booted.
That's the full extent of my quality assurance.

If it breaks, I'll be as surprised as you, and about as qualified to fix it. Good luck.

## Using it

1. Download `PokeRandoZX-BoundlessBB2.zip` from the [Releases](../../releases) page and unzip it.
2. Have Java 8 or newer installed.
3. Run the launcher for your system (`launcher_WINDOWS.bat`, `launcher_UNIX.sh` or `launcher_MAC.command`),
   open your Boundless Black 2 v1.1.0 ROM and randomize like normal. **Save to a new file**, don't
   overwrite your ROM.

Want to build it yourself anyway? `./build.sh` (needs a JDK and Maven) gives you `dist/PokeRandoZX.jar`.

Normal Gen 1-7 ROMs should still work exactly like upstream, according to the AI.

## Stuff it apparently does

- All 1025 species, regional formes, Megas, Gen 9 moves, the Fairy type and new abilities
- All 194 TMs (not just the first 95), the hack's new items, starter sprites, Pokedex areas
- Generation limits up to Gen 9
- A new **Keep Starter Evolutions** checkbox, so your starter evolves properly even with random evolutions

The AI's own notes, if you want the technical details: [BOUNDLESS_BLACK_2.md](BOUNDLESS_BLACK_2.md).

## Credits

All the real work is from [Ajarmar's UPR-ZX](https://github.com/Ajarmar/universal-pokemon-randomizer-zx)
(with darkeye and cleartonic), based on Dabomstew's Universal Pokemon Randomizer, and from the
Boundless Black 2 team for the hack itself. The original README is in [README_UPSTREAM.md](README_UPSTREAM.md).
GPL-3.0 like upstream. No ROMs here, bring your own.
