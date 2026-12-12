## Original creator - [Leafia](https://github.com/ntmleafia)
### 1.12.2 [NTM-Cursed-Addon](https://github.com/ntmleafia/NTM-Cursed-Addon)

# NTM Cursed Addon (Forge 1.7.10 backport)

Separate addon for HBM's Nuclear Tech Mod 1.7.10. This port covers the DFC rework, the DFC parts
and blocks, their renderers and GUIs, the DFC explosion effects, the SPK redirection cable network, DFC processing in the
tungsten crate, pyrogel and the osmiridium puddle. Mixin hooks use UniMixins.
Models, textures and sounds are Leafia's own files, copied unchanged.

## Build

1. `./gradlew build` (Gradle 4.4.1 wrapper, JDK 8). The NTM dev jar comes from `maven.ntmr.dev`; `ntmVersion` in
   `build.gradle` selects the build (latest release at the time of writing: `1.0.27_X5863`). The addon jar lands in `build/libs/`.
2. At runtime the addon needs NTM and UniMixins (`unimixins-all-1.7.10`) in `mods/`.

Nothing in this source was compiled or run by the author of the port.

## Config (`config/ntmcursed.cfg`)

`dfcRework` off leaves NTM's own DFC untouched. `componentRange` (default 50) is how far the DFC parts search for the core.
`screenShake` and `shakeScale` control the camera shake, `postEffects` the screen blur and bloom that go with it (needs OpenGL 2.0).
