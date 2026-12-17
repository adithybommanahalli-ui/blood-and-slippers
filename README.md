# Blood & Slippers 3D

Fly a mosquito through 100 nights in a bedroom filled with fans, spray, spiders, hornets and a very determined sleeper. Hover over the marked bite site until the ring fills, dodge the slipper, then carry the drop to the jar.

Version 3.1.0 runs offline on Android 8.0 or later. It uses Java, OpenGL ES 2.0 and Android Canvas.

## How to beat Night 1

Watch for the red circle. Dash out before the slap, then fly back to the jar. Deliver two drops to clear the night.

[![Night 1 walkthrough showing how to steer, turn the camera, hover, dash and boost](docs/night-one.gif)](https://raw.githubusercontent.com/adithybommanahalli-ui/blood-and-slippers/main/docs/night-one.mp4)

[Download the 19-second video with sound (MP4)](https://raw.githubusercontent.com/adithybommanahalli-ui/blood-and-slippers/main/docs/night-one.mp4)

This demo uses the game's flight logic, 3D models and audio. It's rendered at reduced speed so you can follow the controls.

## Controls

- Move with the left joystick. Release to hover.
- Drag the right side to orbit the camera. Reset returns to the starting view.
- Boost over hazards and dash through tight gaps.
- Pause and open Controls to adjust the two sensitivities or mirror the layout.

## Test the game logic

Install Node.js 18 or newer and JDK 17. Set `JAVA_HOME` if the JDK tools are not on your path. No npm dependencies are needed.

```sh
node build.cjs --test
```

This runs gameplay checks, simultaneous thumb input tests and a simulated playthrough of all 100 nights. Use a physical Android device to check rendering, audio and touch feel.

## Build a development APK

Install Android SDK Platform 36 and Build Tools 36.0.0. Set `ANDROID_HOME` to the absolute path of the SDK. From the repository root run

```sh
node build.cjs
```

The script packages the assets, compiles Java, creates DEX bytecode, signs the APK and checks its signature and alignment. The output is `build/blood-and-slippers-debug.apk`. Each build keeps intermediate files under `build/run-*`.

The script generates a development key under `build/` on first use. Keep it for subsequent local upgrades. The distributed APK uses a separate signing key held outside this repository. Android requires matching signatures to update an existing installation. Use a separate test device or emulator for a development build if you need to preserve existing saves.

## Source layout

| Location | Contents |
| --- | --- |
| `src/GameActivity.java` | Android lifecycle, menus, touch routing and saved progress |
| `src/Controls.java` | Joystick response, camera angles and pointer tracking |
| `src/Flight.java` | Campaign, enemies, pickups and progression |
| `src/Room.java` | OpenGL renderer and shaders |
| `src/Sound.java` | Music and effects playback |
| `src/assets/`, `src/res/` | Meshes, textures, icon and audio |
| `tests/` | Standalone Java checks and campaign simulation |

