# Decision 0001 — Library Stack (P0)

Target: MC 1.21.1, NeoForge 21.1.268, Java 21, ModDevGradle 2.0.149, Gradle 9.2.1.

| Need | Library | Version | Tier |
|---|---|---|---|
| Animated models | GeckoLib | 4.7+ (required) | Required |
| Datagen/worldgen helpers | ManasCore | 4.0.0.2 (compileOnly) | Optional |
| Player poses | Player Animation Library | 1.1.5 | Optional |
| Particles | Lodestone | 1.8.2 | Optional |
| Post FX | Veil | 4.5.2 | Optional, isolated, NOT Embeddium-compatible |
| Slots | Curios | 9.5.1+ | Optional |
| Guide | Patchouli | 1.21.1-93 | Optional |
| Config | YACL | 3.8.2 | Optional |
| Overlay | Jade | 15.10.3 | Optional |
| Viewers | EMI (+JEI) | 1.1.23 | Optional |
| UI | Custom framework | — | Required (not vanilla, not browser) |

See `dependencies.md` for sources/licenses/fallbacks.