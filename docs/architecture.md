# LOTM — Architecture (P0)

## Layers
1. **LOTM Core** (`core`, `pathway`, `ability`, `state`, `services`) — no optional-mod imports.
2. **NeoForge Integration** — registries, events, attachments, networking, data.
3. **Internal Service Interfaces** (`services/LotmServices`) — targeting, entity policy, VFX.
4. **Optional Compat Adapters** (`compat/*`) — isolated, presence-checked, no shading.
5. **Presentation** (`client/ui`) — custom manhwa "System" panel framework (not vanilla, not browser).

## Packages
`dev.lucid.lotm.{core, registry, state, network, client, client.ui, compat, services, item, pathway, ability}`

## Rules
- Server-authoritative; client only input/UI/visuals.
- Abilities call services, never third-party classes.
- Optional API classes never load when the mod is absent.
- Data-driven balance via datapacks/config (later phases).
- UI: custom `Screen` + custom widgets, original assets, Tensura-style behavior.