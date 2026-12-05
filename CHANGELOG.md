_ReleaseTag_ is automatically replaced with the release tag, e.g. mc1.21.4-0.14.5
_MCVersion_ is automatically replaced with the minecraft version range (display), e.g. 26.1.x
_LithiumVersion_ is automatically replaced with the lithium version, e.g. 0.14.5
Everything above the line is ignored and not included in the changelog. Everything below will be in the
changelog on GitHub, Modrinth and CurseForge.
----------
Lithium _LithiumVersion_ for Minecraft _MCVersion_ fixes many obscure issues.

Make sure to take a backup of your world before using the mod and please report any bugs and mod compatibility issues at the [issue tracker](https://github.com/CaffeineMC/lithium-fabric/issues). You can check the [description of each optimization](https://github.com/CaffeineMC/lithium/blob/_ReleaseTag_/lithium-mixin-config.md) and how to disable it when encountering a problem.

## Improvements
- Reuse temporary entity candidates for hard collision queries without sharing lists returned to callers.

## Fixes
- calculate and apply comparator update pattern of compound containers correctly
- avoid clamping overstacked items in failed hopper extraction attempts
- use last tick time in hopper cooldown logic correctly in interaction with sleeping hoppers optimization
- order entity section iteration by packed chunk pos for hopper item entity pickup (#816)
- avoid retaining occupied AcquirePoi retry entries
- run updated mob behaviors when a started behavior during iteration modifies the active activities
- register navigation when mob dismounts another mob to receive pathfinding block updates
- use double constant instead of float in explosion block raycast step (#813)
- count air for visual explosion size only if explosion damage calculator would actually explode it
- create unknown chunk ticket when previous ticket has higher level
- keep equipment tracking subscribed to non-empty item stacks when their size change
- cast double to long to avoid nonvanilla saturation in sine function
- save scheduled ticks in same order as vanilla
- prevent patterns in optimized pseudo-random block ticking showing
- return void air outside the world instead of accessing chunks
- correct recursive passenger iteration order
- avoid replacing subclasses of CompoundContainer with LithiumDoubleInventory
- invalidate cached block data on block tag and fluid tag reload
- fix various issues in lithium's custom collections
- avoid MoveToBlockGoal unreachable unloaded chunk fallback incorrectly moving target pos by 2 blocks (#815)

## Changes
- store last tick time of block entities explicitly (for hopper cooldown logic)
- avoid copying stack unnecessarily in item transfer to chiseled bookshelf

