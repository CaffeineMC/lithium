_ReleaseTag_ is automatically replaced with the release tag, e.g. mc1.21.4-0.14.5
_MCVersion_ is automatically replaced with the minecraft version range (display), e.g. 26.1.x
_LithiumVersion_ is automatically replaced with the lithium version, e.g. 0.14.5
Everything above the line is ignored and not included in the changelog. Everything below will be in the
changelog on GitHub, Modrinth and CurseForge.
----------
Lithium _LithiumVersion_ for Minecraft _MCVersion_ fixes a few issues.

Make sure to take a backup of your world before using the mod and please report any bugs and mod compatibility issues at the [issue tracker](https://github.com/CaffeineMC/lithium-fabric/issues). You can check the [description of each optimization](https://github.com/CaffeineMC/lithium/blob/_ReleaseTag_/lithium-mixin-config.md) and how to disable it when encountering a problem.

## Fixes
- fix: mixin apply crash in 26.4.1
- fix: calculate comparator update pattern for non power-of-two max stack sizes correctly
- fix: allow hoppers to sleep when two extract from the same double chest
- fix: avoid counting overstacked items as "full" stack in most hopper logic like vanilla
- fix: avoid caching open shulkerbox non-suffocation in experimental entity optimization
- fix: set block tracker to null after invalidation in experimental entity optimization


