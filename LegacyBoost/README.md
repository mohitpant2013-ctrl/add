# LegacyBoost — Batch 1

Client-side Fabric mod foundation for Minecraft 1.16.5, Yarn 1.16.5+build.10, Fabric Loader 0.14.21, Java 8.

## Implemented in Batch 1
- JSON config creation/loading at config/legacyboost.json, with LOD, core, 100 named optimization switches, and a separate aggressive section.
- Conservative entity distance caps in EntityRenderDispatcher.shouldRender; vanilla frustum testing remains active for entities within the cap.
- Optional 4096-entry sine/cosine lookup table.
- Render-frame counter hook for future frame-budgeted terrain work.

## Scope and safety
The 100 optimization switches are schema entries, not claims that all 100 implementations are active; they default to false. The ten experimental toggles are separate and default to false.

This batch deliberately does not replace all vanilla visibility logic, perform voxel DDA occlusion, rewrite chunk meshing, mutate block opacity, or intercept global OpenGL state. Those changes can break modded blocks, OptiFine state tracking, or world correctness without exact-version testing. No OpenGL 3.x calls, Sodium, or shader pipeline are used. Actual performance and OptiFine compatibility still require an in-game test.
