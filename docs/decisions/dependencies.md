# Dependencies (P0)

| Artifact | Coordinates | Source | License | Side | Fallback |
|---|---|---|---|---|---|
| GeckoLib | curse.maven:geckolib-388172:5874016 | CurseForge | MIT | BOTH | — (required) |
| Curios | curse.maven:curios-309927:6529130 | CurseForge | LGPL-3.0 | BOTH | inventory/offhand |
| Patchouli | vazkii.patchouli:Patchouli:1.21.1-93-NEOFORGE | BlameJared | CC BY-NC-SA | BOTH | native guide |
| YACL | maven.modrinth:1eAoo2KR:7TVdVtxF | Modrinth | LGPL-3.0 | CLIENT | NeoForge config |
| Jade | maven.modrinth:nvQzSEkH:43sRR8f6 | Modrinth | CC BY-NC-SA 4.0 | BOTH | none |
| playerAnimator | curse.maven:playeranimator-658587:7389814 | CurseForge | MIT | BOTH | vanilla poses |
| EMI | curse.maven:emi-580555:8071081 | CurseForge | MIT | CLIENT | JEI/none |
| ManasCore | curse.maven:manascore-619025:8022425 | CurseForge | GPL-3.0 | BOTH | custom generators |
| Architectury | dev.architectury:architectury-neoforge:13.0.12 | Architectury | LGPL-3.0 | BOTH | — (ManasCore transitive) |
| Raw's Visual Keybinder | curse.maven:raws-visual-keybinder-1020759:8055151 | CurseForge | All Rights Reserved | CLIENT | none |

Rules: `compileOnly` for APIs, `localRuntime` for dev testing, no shading. Re-verify coordinates at P0.