# Create Bugfixes

> **AI disclosure:** This mod was made with the help of AI (Claude by Anthropic). Research, code, mixins and texts were largely written by the AI and are reviewed and published by Blaublue1303.

**Fixes known, still-open bugs in Create 6.0.10 for Minecraft 1.21.1 (NeoForge) — without changing Create itself.**

Every fix targets one reported issue on the [Create issue tracker](https://github.com/Creators-of-Create/Create/issues). Fixes that Create ships itself are removed again in later versions of this mod.

## Fixed so far

**Threshold Switch**
- [#7583](https://github.com/Creators-of-Create/Create/issues/7583) — Thresholds no longer reset to 1 item / 1 stack when the observed inventory is removed (e.g. a Portable Storage Interface disconnects).
- [#7688](https://github.com/Creators-of-Create/Create/issues/7688) — The maximum capacity is correct with non-stackable items inside.
- [#9489](https://github.com/Creators-of-Create/Create/issues/9489) — Filling a chest with 16-stackables no longer permanently changes your settings.
- [#9490](https://github.com/Creators-of-Create/Create/issues/9490) — "Stacks" mode counts real stacks: 16 ender pearls or 1 sword = 1 stack.

> In "Items" mode every slot now always counts as 64 items. Use "Stacks" mode to detect full containers of unstackable items.

**Contraptions & Equipment**
- [#8081](https://github.com/Creators-of-Create/Create/issues/8081) — Sticky Mechanical Pistons pull Gearboxes back when retracting.
- [#8087](https://github.com/Creators-of-Create/Create/issues/8087) — Potato Cannon projectiles fall down again instead of flying upwards forever.

**Logistics**
- [#7743](https://github.com/Creators-of-Create/Create/issues/7743) — A Frogport sitting on a Packager no longer sends out packages addressed to itself; they stay in the Packager, as the Ponder scene describes.
- [#9174](https://github.com/Creators-of-Create/Create/issues/9174) — Rotating or mirroring a schematic now rotates Brass Tunnel filters with it (also when a contraption is placed back down rotated).

**Decoration**
- [#10890](https://github.com/Creators-of-Create/Create/issues/10890) — Filling a Copycat block counts as using the item, so auto-refill mods (e.g. Inventory Tweaks) refill your hand.

**Tags**
- [#10674](https://github.com/Creators-of-Create/Create/issues/10674) — The Controller Rail is now part of `#minecraft:rails`.

More fixes are planned — see the [to-do list on GitHub](https://github.com/Blaublue1303/Create_Bugfixes/blob/main/TODO.md).

## Requirements
- Minecraft 1.21.1
- NeoForge 21.1.219 or newer
- Create 6.0.10 (6.0.x)

Install on **both server and client**.

## Found a bug?
Report it on [GitHub](https://github.com/Blaublue1303/Create_Bugfixes/issues). Not affiliated with the Create team.
