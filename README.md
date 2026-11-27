# DEFTKEYS — Forge 1.16.5 PvP HUD

The complete project source is in [`DEFTKEYS-source.tar.gz`](./DEFTKEYS-source.tar.gz). It targets Minecraft 1.16.5, Forge 36.2.42, and Java 8.

## Build on GitHub
Every push to `main` runs the GitHub Actions build. When it succeeds, open **Actions → Build DEFTKEYS → latest run → Artifacts** and download `DEFTKEYS-Forge-1.16.5`.

## Local build
Extract `DEFTKEYS-source.tar.gz`, enter the `DEFTKEYS` folder, then run `gradle --no-daemon clean build` with JDK 8 and Gradle 7.3.3.

## Compatibility note
OptiFine is not a required dependency and the mod does not use Sodium, mixins, coremods, or shader effects. Actual OptiFine compatibility still needs an in-game test with the exact Forge/OptiFine versions.

See `BUILD_STATUS.md` inside the source archive for verification limits and known testing gaps.