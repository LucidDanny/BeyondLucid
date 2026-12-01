# Renderer Backends (P0)

Three profiles:
- **Universal** — vanilla renderer; all gameplay + VFX work; no post FX required.
- **Performance-first** — Embeddium; no Veil class loading; universal VFX path.
- **Enhanced shader** — Iris + Sodium + optional Veil; if init fails, revert to Universal.

Veil 4.5.x is incompatible with Embeddium → Veil is optional/isolated, never required, never referenced from common code. The Veil adapter owns all Veil references and is disabled in the Embeddium profile.