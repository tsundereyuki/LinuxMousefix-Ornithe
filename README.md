# Linux Mouse Fix

A client mod for Minecraft 1.8.9 that puts the mouse cursor at the center of the window when a GUI
opens from in-game. On Linux the cursor could end up at its old position instead.

The same jar works on both [Ornithe](https://ornithemc.net) and
[Legacy Fabric](https://legacyfabric.net). No other mods are required, and it also works with
[Pylon](https://modrinth.com/mod/pylon).

## Why it happens

To open a GUI, the game centers the cursor and then releases it. LWJGL moves the cursor while it is
still grabbed, and that move can get lost. This mod centers the cursor again after it is released.

With replacement mouse backends such as Pylon, that move can get lost too, especially on compositors
without pointer-warp support such as Niri 26.04. There, the mod repeats the move until the first
mouse movement shows that the cursor really is at the center.

## Building

```sh
./gradlew build
```

This needs Java 25. The jar is written to `build/libs/`. GitHub Actions also builds it on every push;
download it from the run's artifacts.
