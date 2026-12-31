<h1 align="center"><img src="docs/logo-wide.png" width="560" alt="Unusual Catgirl Mod"></h1>

<p align="center">
  <a href="https://discord.gg/43WDT2afFk"><img src="https://img.shields.io/badge/Discord-join%20us-5865F2?logo=discord&logoColor=white" alt="Join the Discord"></a>
  <a href="#install"><img src="https://img.shields.io/badge/Minecraft-1.20.1%20%7C%201.21.1%20%7C%201.21.2-F58AC0" alt="Minecraft 1.20.1, 1.21.1 and 1.21.2"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-74409C" alt="MIT license"></a>
</p>

**You are the catgirl now.** A small, fast and open source Minecraft mod for Fabric, Forge and NeoForge that gives you cat ears, a tail,
whiskers and the instincts that come with them.

![Three catgirls under cherry trees, half in daylight and half at night with glowing eyes](docs/thumbnail.png)

## What you get

- **Ears and a tail with jiggle physics.** They lag, bounce and swing when you run, jump, turn and land.
- **They act like a real cat's.** Ears flick, and flatten when you are hurt. The tail sways, streams behind you when you
  sprint, goes low when you sneak and puffs up when something scares you.
- **Fast but fragile.** Catgirls are 20% faster and have 8 hearts instead of 10.
- **Your own hair colour.** The fur copies the hair on your skin, whatever skin you use. HD skins work too.
- **Glowing eyes.** The darker it gets, the more your eyes shine, in your own eye colour.
- **Flat little whiskers** that pick a colour you can see on your face.
- **Cat eyes.** Night vision that you can switch on and off.
- **Biting.** Nom players, villagers and mobs, including mobs from other mods. There is a death message for it.
- **Raw food.** Raw meat and fish fill you up much more, and raw chicken never makes you sick.
- **Meowing.** Obviously. All cat sounds are recordings of real cats, see [CREDITS](CREDITS.md).

![Five players with ears, whiskers and tails in the hair colours of their skins](docs/catgirls.png)

![The same players at night, with glowing eyes](docs/night.png)

![The ears and tails bouncing while the players hop and turn](docs/jiggle.gif)

## Install

1. Install your mod loader: [Fabric](https://fabricmc.net/use/installer/), [Forge](https://files.minecraftforge.net/) or
   [NeoForge](https://neoforged.net/).
2. Download the file for your loader and Minecraft version:

   | Minecraft | Fabric | Forge | NeoForge |
   |---|---|---|---|
   | 1.20.1 | [Download](../../raw/main/downloads/fabric/unusualcatgirlmod-1.2.0-fabric-1.20.1.jar) | [Download](../../raw/main/downloads/forge/unusualcatgirlmod-1.2.0-forge-1.20.1.jar) | [Use the Forge file](../../raw/main/downloads/forge/unusualcatgirlmod-1.2.0-forge-1.20.1.jar) |
   | 1.21.1 | [Download](../../raw/main/downloads/fabric/unusualcatgirlmod-1.2.0-fabric-1.21.1.jar) | [Download](../../raw/main/downloads/forge/unusualcatgirlmod-1.2.0-forge-1.21.1.jar) | [Download](../../raw/main/downloads/neoforge/unusualcatgirlmod-1.2.0-neoforge-1.21.1.jar) |
   | 1.21.2 | [Download](../../raw/main/downloads/fabric/unusualcatgirlmod-1.2.0-fabric-1.21.2.jar) | Forge has no 1.21.2 | [Download](../../raw/main/downloads/neoforge/unusualcatgirlmod-1.2.0-neoforge-1.21.2.jar) |

3. Only on Fabric: also download [Fabric API](https://modrinth.com/mod/fabric-api) for your version.
4. Put the files in your `mods` folder.

**Multiplayer:** the server and the players both need the mod. On a server without it you still see your own ears and
tail, but the abilities are off.

## Controls

| Key | Action |
|---|---|
| `G` | Bite whoever you are looking at |
| `Y` | Cat eyes on or off |
| `H` | Meow |

You can change the keys in Options → Controls.

| Command | What it does |
|---|---|
| `/catgirl` | Turn into a catgirl, or back |
| `/catgirl eyes` | Night vision on or off |
| `/catgirl color #ff88cc` | Pick a fur colour |
| `/catgirl color auto` | Match your hair again |
| `/catgirl jiggle 2` | How bouncy you are, from 0 to 3. Other players see it too |

Servers can change the speed bonus, the lost hearts, the bite damage and cooldown and the food bonus in
`config/unusualcatgirlmod.json`.

## For modders and modpacks

- **Works with modded mobs.** Anything that is a living entity can be bitten.
- **Works with protection mods.** Every bite first asks the loader's own attack event, and PvP and team rules apply.
- **Works with modded food.** Add items to the `unusualcatgirlmod:raw_food` item tag. The common raw meat and fish tags are
  already included.
- **Almost no mixins.** One on Fabric, which wraps the original method instead of replacing it. None on Forge and NeoForge.
- **Light.** The physics uses fixed arrays and creates no garbage. A skin is read twice in total, never per frame.
  Players more than 64 blocks away cost nothing.

## Build it yourself

You need Java 21. Gradle downloads Java 17 for Forge 1.20.1 by itself.

```
./gradlew build
```

The files are in `versions/<loader>-<minecraft version>/build/libs/`. Most of the code is in `shared/all`. The other
folders in `shared` hold the few classes that differ between loaders and Minecraft versions.

Bug reports and pull requests are welcome :3 You can also find us on [Discord](https://discord.gg/43WDT2afFk).

## License

[MIT](LICENSE). Use it, change it and share it, just keep the copyright notice.

This project was made with the help of Claude. It is not an official Minecraft product and is not approved by or
associated with Mojang or Microsoft.
