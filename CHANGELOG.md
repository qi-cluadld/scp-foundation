# Changelog

## 0.1.2 — publish metadata

- The issue tracker now points at this repository instead of the sibling Backrooms project.
- README gained source/feedback links and the exact environment requirements.
- Submitted to Modrinth: project `scpfoundation` (`UdxgYBfz`), version `0.1.2` (`9vnShsb0`);
  publish kit for BBSMC / MC百科 / Modrinth lives in `docs/publish/`.
- No gameplay changes; 0.1.1 is the first build that works with The Backrooms 1.3.1.

## 0.1.1 — the squad survives the Backrooms

- **Fixed**: the dispatched squad vanished the moment it entered a Backrooms level. Cause: The
  Backrooms' `SpawnGuard` sweeps every mob inside its dimensions that is not one of its own, and
  it discarded our guards and Nine-Tailed Fox operatives. The Backrooms 1.3.1 now honours the
  `thebackrooms:visitor` tag; SCP Foundation tags every guard, operative and SCP-173 with it, and
  the tag lives in NBT so it survives the dimension change.
- **Changed dispatch flow**: the squad now waits with the player ("队伍已待命") and follows them
  through the rift when they enter the Backrooms, instead of being teleported into a level the
  player was not in. If the original squad cannot be found on arrival, a fresh Epsilon-11 team is
  deployed as reinforcements.
- Cross-dimension teleport is now covered by the headless self-test (a tagged guard is moved to
  the Nether and must still be alive and tagged afterwards).

## 0.1.0 — first drop

The Foundation opens a field office in the overworld.

- **Containment sites** — a new worldgen feature places a concrete hut with a ladder shaft and a
  glass-caged containment chamber below it. Sites spawn rarely in every overworld biome
  (`rarity_filter: 160`), and the two supply chests hold ID cards, badges and a detector.
- **SCP-173** — concrete statue that only moves when nobody is looking at it. Line of sight is
  sampled through glass, so containment glass is not a blindfold. It snaps necks
  (9 damage, nausea, brief blindness) and cannot be pushed.
- **Clearance cards** — Level 1-5 ID cards, O5 Council card, MTF operative and commander badges.
  Clearance is read from your inventory at runtime.
- **Salute** — Foundation guards stop and salute players carrying Level 3+ clearance; Nine-Tailed
  Fox operatives do the same for Level 4+. The salute is rendered by a custom player-model
  animation (right arm up to the temple) and confirmed with an action-bar line.
- **Foundation terminal** — right-click with Level 4+ clearance to dispatch 3 guards and 3 MTF
  operatives.
- **Backrooms compatibility (optional)** — the mod never compiles against The Backrooms. At
  runtime it checks the mod list, dimension namespaces and the block registry; when a Backrooms
  level exists, the dispatched squad walks into it after four seconds. Without the Backrooms mod
  the same terminal simply deploys the squad around you.
- **Anomaly detector** — right-click for a scan of Backrooms signature, dimension, clearance and
  nearby anomalies.
- **Commands** — `/scp info`, `/scp squad`, `/scp site`, `/scp salute`.
- **Self-test** — `-Dscp.selftest=true` runs a headless check of registries, datapack loading,
  biome inclusion and an actual site build.
