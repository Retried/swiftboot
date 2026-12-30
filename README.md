<div align="center">

<img src="docs/swiftboot.gif" width="128" alt="A brown baby rabbit running over grass">

# Swiftboot

**Open large Minecraft modpacks in a minute or less.**

[Download](../../releases/latest)

<img src="docs/startup.png" width="900" alt="Seconds to the main menu in 11 modpacks: without Swiftboot, on the first launch with it and on later launches">

</div>

## Get started

1. [Download Swiftboot](../../releases/latest) for your mod loader.
2. Put the jar in your `mods` folder.
3. Install [ModernFix](https://modrinth.com/mod/modernfix) and launch Minecraft.

Client-side · NeoForge 1.21.1 · Forge 1.20.1 · Forge 1.19.2 (43.5.2, [startup only](#forge-1192)) · Fabric 1.21.1 (Loader 0.16.10+)

You'll get the full speedup on your second launch. If you change your mods or update Swiftboot, it'll rebuild the cache the next time you launch Minecraft.

## Faster startup

All 11 modpacks reached the main menu faster. On average, the first launch with Swiftboot took **42% less time**, and later launches took **56% less time**.

Here's where the 154 seconds it takes to launch All the Mods 10 go and how Swiftboot brings that down to 51 seconds from the second launch on.

<div align="center">

<img src="docs/launch.png" width="620" alt="Seconds each part of an All the Mods 10 launch takes, without and with Swiftboot">

</div>

- **Finding the mods (62 to 22 seconds).** The mod loader opens every jar, scans its code and works out which mods need each other. Swiftboot opens jars on several CPU cores at once and saves the scan results. Next time, only new or changed mods need scanning. On Windows, a DLL written in Rust makes Java's file checks faster.
- **Loading the mods (52 to 18 seconds).** Java loads and checks tens of thousands of classes. Swiftboot remembers which ones the last launch used and loads them ahead of time on idle CPU cores. It skips the mod loader's processing for classes no mod changes and skips checks that the code has already passed. The Windows DLL unpacks mod files faster and lets CPU cores load classes without waiting for each other.
- **Models and textures (40 to 11 seconds).** Swiftboot reads models on several CPU cores at once, combines block shapes faster and reuses shaders it has already prepared. Background tasks from other mods wait until Minecraft finishes the work it needs to do first. On NeoForge and Forge, the main menu shows before this work is done. All the Mods 10 finishes the rest behind the menu in about 4 seconds.

## Faster resource reloads

Reloading resources with F3+T takes about half the time in Better MC 4 and All Of Create.

<div align="center">

<img src="docs/reload.png" width="620" alt="Seconds to reload resources in 2 modpacks, without and with Swiftboot">

</div>

<details>
<summary>How I measured startup and resource reload times</summary>

I tested on Windows with a Ryzen 5 3600X. For each pack, I timed the first launch with Swiftboot and one later launch, and compared them to earlier runs without it.

The times end when the main menu shows. In the NeoForge and Forge packs, models and textures kept loading behind the menu for another 3 to 11 seconds.

These times include the Windows DLL. On other systems, Swiftboot runs without it and saves less time.

I used ModernFix for both runs, except in Cobblemon Official, where I added ModernFix and Swiftboot together. Smaller packs gain less.

For resource reloads, I joined a world in each pack and timed one reload.

</details>

## Compatibility

Swiftboot enables dynamic resources in ModernFix unless you've already set the option yourself.

You can remove Swiftboot at any time without affecting your worlds.

**Linux.** Swiftboot should work on Linux without the DLL, but I haven't tested it there yet.

**Windows DLL.** On 64-bit Windows with an Intel or AMD processor, Swiftboot unpacks a small DLL into `.cache/swiftboot` in your game folder. It's written in [Rust](native) and speeds up how Java reads files. It uses code from [these projects](native/THIRD-PARTY.txt).

**Internet access.** If you use Xaero's maps, Swiftboot downloads their version and supporter lists from `data.chocolateminecraft.com` earlier than usual. It skips this if you've disabled internet access in Xaero's settings. Swiftboot makes no other internet requests.

## Forge 1.19.2

This version only has the part that finds and loads mods faster. It has no Windows DLL, early menu, start timer, faster resource reloads, settings screen or patches of other mods.

- It doesn't change ModernFix's settings. Dynamic resources stay as you or the modpack set them.
- `skipRepeatedCodeChecks` is its only setting and is off by default. Edit `config/swiftboot.properties` to turn it on.

## Settings

<details>
<summary>Startup settings</summary>

On NeoForge and Forge, open the mod list in Minecraft, pick Swiftboot and click **Config**, or edit `config/swiftboot.properties`. On Fabric, edit the file; it only has `showStartTimer`. Changes apply the next time you start Minecraft.

- `skipRepeatedCodeChecks=true` skips Java's mod code verification until the main menu if you've already launched Minecraft once with the same mods. Set it to `false` to verify on every launch.
- `showMenuEarly=true` shows the main menu while textures and models are still loading. If you join a world right away, that takes 5 to 9 seconds longer. If the game crashes while loading, the menu waits for everything again until you change your mods. Set it to `false` to always wait.
- `showStartTimer=true` shows how long the start has taken so far on the loading screen, and the total in the main menu for 15 seconds. It's off by default and counts from when Java started.

</details>

<details>
<summary>Optional Java arguments</summary>

These Java arguments shave a few more seconds off startup. Java reads them before any mod loads, so you'll need to add them yourself in your launcher.

```text
-XX:+UnlockExperimentalVMOptions -XX:SymbolTableSize=2097152 -XX:StringTableSize=1048576
```

To launch once without Swiftboot, add `-Dswiftboot.disable=true`.

</details>

## Building

<details>
<summary>Build Swiftboot from source</summary>

Run `./gradlew build` with JDK 21, plus JDK 17 for Forge. For the Windows DLL, build [native](native/README.md) first.

The jars are in `neoforge/build/release`, `fabric/build/release`, `forge/build/release` and `forge-1.19.2/build/release`. The Forge 1.19.2 jar doesn't need the DLL: `./gradlew :forge-1.19.2:build`.

</details>

## Support

[GitHub Sponsors](https://github.com/sponsors/Coldobird) or Pix (chave aleatória): `f112d41c-a70d-4209-a8ad-6cb607387810`

## License

[LGPL-3.0](LICENSE). You can include Swiftboot in modpacks.

Much of Swiftboot's code was written with AI help.

Not affiliated with Mojang, Microsoft or ModernFix.
