# Create Bugfixes

> **AI disclosure:** This mod was made with the help of AI (Claude by Anthropic). Research, code, mixins and texts were largely written by the AI and are reviewed and published by Blaublue1303.

**Fixes more than 60 known bugs in Create 6.0.0 to 6.0.10 for Minecraft 1.21.1 (NeoForge) — without changing Create itself.**

Every fix targets a problem reported on [Create's GitHub page](https://github.com/Creators-of-Create/Create/issues) and can be switched off on its own in `config/createfixes.properties`. Fixes that the next Create version contains itself switch themselves off there.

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

**Items no longer disappear** (new in 0.4.0)
- [#10747](https://github.com/Creators-of-Create/Create/issues/10747) — Items that do not fit when a Packager unpacks are dropped instead of deleted.
- [#10426](https://github.com/Creators-of-Create/Create/issues/10426) — A Packager no longer loses its package when another mod asks it for 0 items.
- [#9288](https://github.com/Creators-of-Create/Create/issues/9288) — Breaking a Frogport while it catches a package drops the package instead of deleting it.
- [PR #10541](https://github.com/Creators-of-Create/Create/pull/10541) — A full Millstone stops instead of grinding items into nothing.
- [#7724](https://github.com/Creators-of-Create/Create/issues/7724) — Mixing and packing recipes give empty buckets, bottles and bowls back.

**Logistics** (new in 0.4.0)
- [#9987](https://github.com/Creators-of-Create/Create/issues/9987), [#10486](https://github.com/Creators-of-Create/Create/issues/10486) — Factory Gauges no longer order too much because stock is read as 0 for a moment or arrivals are counted twice.
- [#8761](https://github.com/Creators-of-Create/Create/issues/8761) — Toolboxes can be taken out of logistics systems again (equal toolboxes are recognised).
- [#8007](https://github.com/Creators-of-Create/Create/issues/8007), [#7681](https://github.com/Creators-of-Create/Create/issues/7681) — An empty Weighted Ejector accepts a whole stack and works with Brass Funnels.
- [PR #10395](https://github.com/Creators-of-Create/Create/pull/10395) — Weighted Ejectors work far away from the world centre.
- [PR #9891](https://github.com/Creators-of-Create/Create/pull/9891) — A belt funnel in front of a full vault stops the belt instead of letting items pass.
- [PR #10843](https://github.com/Creators-of-Create/Create/pull/10843), [PR #9294](https://github.com/Creators-of-Create/Create/pull/9294) — Empty deny-list filters let everything through.
- [PR #10141](https://github.com/Creators-of-Create/Create/pull/10141), [PR #10026](https://github.com/Creators-of-Create/Create/pull/10026) — Smart Observer: no crash when an observed tank or cauldron goes away, filled Shulker Boxes match filters.
- [PR #10471](https://github.com/Creators-of-Create/Create/pull/10471) — Stock Keeper window: server and client use the same menu.
- [deb9ff3](https://github.com/Creators-of-Create/Create/commit/deb9ff3) — Package addresses are compared faster (less server load).

**Machines and tools** (new in 0.4.0)
- [#10761](https://github.com/Creators-of-Create/Create/issues/10761) — Two fans with different effects no longer reset each other's progress on belts and depots.
- [#10669](https://github.com/Creators-of-Create/Create/issues/10669) — Mechanical Ploughs no longer stop working after 1561 uses.
- [#10587](https://github.com/Creators-of-Create/Create/issues/10587) — Mechanical Drills no longer destroy experience orbs.
- [PR #10351](https://github.com/Creators-of-Create/Create/pull/10351) — Filling an item from a tank by hand asks for the amount of one item, not of the stack.
- [PR #10742](https://github.com/Creators-of-Create/Create/pull/10742) — Tree Fertilizer no longer drops the sapling as an extra item.
- [PR #10151](https://github.com/Creators-of-Create/Create/pull/10151) — A Desk Bell no longer stays pressed after a restart.
- [PR #10136](https://github.com/Creators-of-Create/Create/pull/10136) — The Cardboard Sword does not break.
- [PR #10456](https://github.com/Creators-of-Create/Create/pull/10456) — The spawner movement setting also covers Trial Spawners.

**Crashes and lag** (new in 0.4.0)
- [#10218](https://github.com/Creators-of-Create/Create/issues/10218) — No crash when an entity is exactly in the centre of a contraption block.
- [PR #10721](https://github.com/Creators-of-Create/Create/pull/10721) — No server error when a train is moved that no longer exists.
- [#10809](https://github.com/Creators-of-Create/Create/issues/10809) — No crash when picking an entity without an item near a Toolbox.
- [#10209](https://github.com/Creators-of-Create/Create/issues/10209) — No error when a Create key is not bound.
- [#10834](https://github.com/Creators-of-Create/Create/issues/10834) — Explosions ignore Super Glue (less lag).

**Display** (new in 0.4.0)
- [PR #10741](https://github.com/Creators-of-Create/Create/pull/10741) — The train camera distance is reset when leaving a world.
- [PR #10696](https://github.com/Creators-of-Create/Create/pull/10696) — Schematic coordinates with spaces can be pasted.
- [PR #10165](https://github.com/Creators-of-Create/Create/pull/10165) — Worn Backtanks only shine when enchanted.
- [#9828](https://github.com/Creators-of-Create/Create/issues/9828) — The train display is drawn above the experience level.
- [a2a71da](https://github.com/Creators-of-Create/Create/commit/a2a71da) — Material Checklist counts stacks with the real stack size.

**Duplication and item loss** (new in 0.5.0)
- [#9302](https://github.com/Creators-of-Create/Create/issues/9302), [#9765](https://github.com/Creators-of-Create/Create/issues/9765) — Clicking a Chain Conveyor connection quickly no longer duplicates chains.
- [#9799](https://github.com/Creators-of-Create/Create/issues/9799) — Packages are no longer duplicated by moving a Postbox away from its station.
- [#10247](https://github.com/Creators-of-Create/Create/issues/10247) — Toolboxes always survive explosions with their contents.
- [#10408](https://github.com/Creators-of-Create/Create/issues/10408), [#8135](https://github.com/Creators-of-Create/Create/issues/8135) — A Packager is saved even if its remembered stock cannot be written.
- [#10054](https://github.com/Creators-of-Create/Create/issues/10054) — Orders with the same item in several slots arrive complete when several Packagers have it.

**Machines and building** (new in 0.5.0)
- [#10922](https://github.com/Creators-of-Create/Create/issues/10922) — Factory Gauges can be added by clicking any side of an existing one.
- [#10292](https://github.com/Creators-of-Create/Create/issues/10292), [#9416](https://github.com/Creators-of-Create/Create/issues/9416) — Fans blow past Drills and Pistons in every direction, not only in some.
- [#9381](https://github.com/Creators-of-Create/Create/issues/9381) — Deployers break Turtle Eggs one after the other, like players.
- [#10459](https://github.com/Creators-of-Create/Create/issues/10459) — Drilled ice turns into water even when the game rule doTileDrops is off.
- [#10289](https://github.com/Creators-of-Create/Create/issues/10289) — The Diving Helmet still gives air when you touch lava under water.

**Servers and Stock Keeper** (new in 0.5.0)
- [#10530](https://github.com/Creators-of-Create/Create/issues/10530) — The server checks what the wrench rotation menu may change.
- [#10862](https://github.com/Creators-of-Create/Create/issues/10862) — Ordering recipes from an endless stock no longer freezes the game.
- [#10166](https://github.com/Creators-of-Create/Create/issues/10166) — On servers, only addresses of nearby Clipboards are suggested.

**Tags**
- [#10674](https://github.com/Creators-of-Create/Create/issues/10674) — The Controller Rail is now part of `#minecraft:rails`.

More fixes are planned — see the [to-do list on GitHub](https://github.com/Blaublue1303/Create_Bugfixes/blob/main/TODO.md).

## Requirements
- Minecraft 1.21.1
- NeoForge 21.1 (Create 6.0.10 itself needs 21.1.219 or newer)
- Create 6.0.0 to 6.0.10 (every version is tested automatically)

Install on **both server and client**.

## Found a bug?
Report it on [GitHub](https://github.com/Blaublue1303/Create_Bugfixes/issues). Not affiliated with the Create team.
