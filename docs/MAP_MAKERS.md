# Map-maker notes

Use pressure plates, tripwire, buttons, levers, wooden doors, trapdoors, and fence gates to build timing puzzles. Iron doors should be driven by redstone, never replayed as manual use. Keep interaction targets within four blocks of the recorded echo path and inside already-loaded chunks.

Server operators can tune duration, distance, cooldown, interaction families, owner labels, opacity, and effects in `config/pastecho.json`, then run `/pastecho config reload`. Administrative commands require Minecraft's admin permission.

For robust maps, provide alternate non-color cues, leave tolerance around tick-perfect mechanisms, and avoid depending on item inventories or damage: Past Echo intentionally never replays those actions.
