# Boundless Black 2 support (fork of UPR-ZX 4.6.1)

This branch (`boundless-black-2`) teaches Universal Pokemon Randomizer ZX 4.6.1 to read and
randomize **Pokemon Boundless Black 2 v1.1.0** (game code `IMWE`), a Black 2 hack that expands the
game to all 1025 species, Gen 9 moves, Fairy type, new abilities, Mega Evolutions and regional formes.

Vanilla Gen 5 ROMs keep working exactly as before: every new code path is gated by
`ExpandedSpeciesSupport=1` in `gen5_offsets.ini`, which only the Boundless entry sets.

## How to use

Build with `./build.sh`, then run the launcher in `dist/` (or `java -jar dist/PokeRandoZX.jar`), open
the Boundless ROM and randomize as usual. Always save to a new file. The CLI works too:

```
java -Xmx4096M -jar PokeRandoZX.jar cli -s settings.rnqs -i "Boundless Black 2 v1.1.0.nds" -o out.nds -l
```

`build.sh` builds the whole jar from source. The GUI forms are compiled by `build-tools/formc`, a small
driver around JetBrains' form compiler (`java-compiler-ant-tasks`, fetched from the IntelliJ Maven
repository on the first build), so no IDE is needed.

## What is supported

| Area | Status |
| --- | --- |
| Species / formes | 1025 species (internal IDs: 1-649 national, 710-1085 new species in the hack's order) and 278 selectable alt formes. National Dex numbers come from the hack's Pokedex order table, so legendary / Ultra Beast / paradox checks use real dex numbers. |
| Battle-only formes | Megas and Primals (found through the hack's species-item table, at least one forme per stone, so Mega Floette / Zygarde and the "G" stone formes count), plus Zen/Blade/School/Busted/Crowned/Ultra/etc. Never placed on the player's or trainers' Pokemon. |
| Forme names | Taken from the game's Pokedex forme names (`Raichu-Alola`, `Rotom-W`, `Ogerpon-Wellspring-Mask`, `Lycanroc-Midnight`...); battle-only formes get their usual names. |
| Cosmetic formes | Colour variants (Vivillon, Alcremie, Flabebe line, ...) and Arceus/Silvally type formes are not separate picks; colour variants keep matching their base species. |
| Base stats, types, abilities | Yes. Fairy type and ability IDs above 255 (high byte at personal offset 0x35-0x37) are supported. Placeholder abilities are never assigned. |
| Moves / movesets / egg moves | Yes. 920 move slots, Gen 9 IDs; the hack's unused "-----" slots are skipped. |
| Evolutions | Yes, including the hack's new methods (day/night/dusk level, happiness day/night, rain, dark-type party, item to regional forme, Fairy affection, ...). Evolutions UPR can't represent are written back unchanged. Per-forme evolutions are randomized. |
| Starters | Yes (script 854), including the selection screen sprites of the new species. |
| Keep Starter Evolutions | New checkbox in the evolutions panel (all ROMs, not just Boundless): random evolutions leave the starters' whole lines alone, alt-forme branches included (Dartrix > Hisuian Decidueye, every Eeveelution). Starters are picked just before evolutions when it's on. Other species avoid evolving into a starter's line unless nothing else fits. Saved in a spare bit of the settings, so older settings files load unchanged. |
| Wild Pokemon | Yes, including alt formes. The Pokedex area data is rebuilt afterwards. |
| Trainers | Yes, all 1271 trainers. The hack's extra TrPoke entries and empty placeholder trainers are preserved. |
| Static encounters | 278 found automatically by scanning scripts for wild-battle / gift / egg commands (fossils and fake Poke Balls from the ini). |
| TMs / HMs / tutors | All 194 TMs and 7 HMs (TM96-194 and HM07 Rock Climb live in the hack's own table and compatibility file), including TM icon colours and descriptions; move tutors. |
| Items, shops, trades, pickup | Yes, including the hack's ~200 new items (Gen 6-9 held items, Mints, Mega Stones...; key items excluded). "Balance shop prices" leaves new items at their own prices. |
| Generation limits | "Limit Pokemon" offers Gen 1-9 (Gen 7 includes Meltan/Melmetal, Gen 8 runs to Enamorus). Alt formes follow their base species' generation. Hidden Grottos accept any species, as the hack's own grottos do. Vanilla Gen 5 ROMs still show Gen 1-5 only. |
| Misc tweaks | Fastest text, Ban Lucky Egg, No free Lucky Egg, Ban Big Manic items, Run without Running Shoes, Force Challenge Mode, Disable low HP music. |

## Limitations

* "National Dex at start" isn't offered (the hack rewrote that script) and "Update type effectiveness"
  isn't needed (the hack already uses the Gen 6+ chart).
* Encounter tables the hack added (files 135-218) have no Pokedex area, as in the hack's own data.
* "Update base stats to a newer generation" does nothing for this ROM (its data is already modern).

## Upstream bugs fixed along the way

These are in UPR-ZX 4.6.1 itself and affect vanilla ROMs too, though they rarely show there:

* With a generation limit, alt formes (regional formes, Rotom appliances...) ignored the limit on trainers
  and static encounters.
* A static Pokemon that can Mega Evolve, with "swap Mega Evolvables" on and no Mega-capable species
  allowed by the limit, made the randomizer loop forever. It's now replaced like any other static.
* Picking a static replacement from an empty pool also looped forever; the original is now kept.
* "Random Every Level" evolutions with "Force Change" failed outright when a small (generation-limited) pool
  left a species only its old evolution with the same EXP curve; that species now keeps its old target,
  or doesn't evolve if nothing shares its curve.

## ROM format notes (Boundless Black 2 v1.1.0)

* Personal NARC (`a/0/1/6`): 1547 entries of 76 bytes. 1-649 national species, 650-684 dummies,
  685-708 vanilla formes, 709 a Unova dex table, 710-1085 new species, 1086+ formes (found through the
  base species' forme offset 0x1C / count 0x20). Ability high bytes at 0x35-0x37.
* National Dex order: `a/0/9/7` entry 3, 1025 u16 internal IDs.
* Evolutions (`a/0/1/9`): 7 slots of (method, param, target). The target's top 5 bits hold
  **forme + 1** (0 = no forme given), unlike wild encounters and scripts, which store the forme directly.
* Species-locked items (Mega Stones, orbs...): arm9 0xB1480, 174 (item, species) pairs.
* TM01-95 / HMs: vanilla table at arm9 0x8CC84. TM96-194 + HM07: table at arm9 0xB1CBA (RAM 0x0221417A) of
  8-byte entries (item, move, number | 0x8000 for HMs, compatibility index 101-254). Compatibility for
  indices > 100 is a bit matrix in `a/0/2/5` file 1687 (magic `TML1`, u16 personal count, u16 row stride,
  then one row per index, one bit per personal ID).
* Items 639-1178: new items, pocket in bits 7-10 of the item data word at 0x08. Their icons are
  `a/0/2/5` files 1025 + 2 * n (+1 = palette), n counting items from 639 that are not in the exclusion
  list at arm9 0xB19AC.
* Pokedex forme names: text bank 450. `a/0/9/7` file 0 is a linked list over the bank for species 1-649;
  the new species' formes follow at 1180+ in internal species order, Megas/battle-only formes excluded.
* Sprites (`a/0/0/4`): vanilla 20-file blocks up to file 15064, then one block per new species at
  15065 + 20 * (species - 710); alt formes use a lookup table in the hack's code.
* Pokedex area data (`a/1/7/6`): vanilla format, indexed by internal species - 1.
* Scripts keep vanilla file numbers but offsets moved: starters in script 854, wild battles use
  opcodes 0x174 / 0x297 (with forme), gifts 0x10C / 0x10E, eggs 0x10F, cries 0xAB.
* Overlays are BLZ-compressed with header lengths above the 0x0B UPR used to accept.

## Testing done

* Read-only load of every data set; load + write-back of every data set with no changes, then a
  file-by-file diff against the original (only intended changes remain: starter text/sprites, TM
  descriptions/palettes, trainer IV rounding, hidden hollow gender ratios, trade natures).
* Full randomizations with several presets and the GUI-saved settings, re-loaded afterwards.
* 120+ randomizations with every option (and misc tweak) chosen at random, respecting the GUI's constraints.
* The GUI loads the ROM (ROM info "Support: Complete"); a randomized ROM boots in melonDS.

## Implementation notes

* `config/gen5_offsets.ini`: new `[Boundless Black 2 (U)]` entry (copies Black 2 U, then overrides file
  CRCs, starter/static offsets and adds the expanded-mode keys).
* `romhandlers/Gen5RomHandler.java`: "expanded mode" for loading/saving personal data, formes,
  evolutions, encounters, trainers, statics, TM table lookup, held items and cosmetic formes.
* `romhandlers/AbstractRomHandler.java`, `pokemon/Pokemon.java`, `pokemon/Evolution.java`,
  `constants/Gen5Constants.java`, `constants/GlobalConstants.java`: small null-safety and capacity
  changes needed by larger move/species tables.
* `cuecompressors/BLZCoder.java`: accepts the larger BLZ header lengths the hack's overlays use
  (the original exited the whole program).
