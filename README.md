# Nether Portal Accessibility

[![Downloads](http://cf.way2muchnoise.eu/full_623726_downloads.svg)](https://www.curseforge.com/minecraft/mc-mods/nether-portal-accessibility)
[![Versions](http://cf.way2muchnoise.eu/versions/623726.svg)](https://www.curseforge.com/minecraft/mc-mods/nether-portal-accessibility)
[![Discord](https://img.shields.io/discord/889561210478014504?color=%237289DA&label=Discord&logo=discord&logoColor=white)](https://discord.gg/7BSqZa9r3P)

Makes it possible to open the inventory, chat, escape and other screens while being inside a nether portal.

![](https://media.discordapp.net/attachments/864603904728629299/978749313054306364/unknown.png?width=1276&height=676)
![](https://media.discordapp.net/attachments/864603904728629299/978749540838572042/unknown.png?width=1276&height=676)

The mod only runs on the client. A server does not need it and a client with it can join any server.

## Supported versions

One branch builds every version and loader with [Stonecutter](https://stonecutter.kikugie.dev/). A node is a Minecraft
version and a loader, listed in `settings.gradle.kts`:

| Loader | Minecraft |
|---|---|
| Fabric | 1.14.4, 1.15.2, 1.16.5, 1.17.1, 1.18.2, 1.19.2, 1.20.1, 1.20.4, 1.20.6, 1.21.1, 1.21.4, 1.21.5, 1.21.8, 1.21.10, 1.21.11, 26.1.2, 26.2, 26.3, 26.4 |
| NeoForge | 1.20.4, 1.20.6, 1.21.1, 1.21.4, 1.21.5, 1.21.8, 1.21.10, 1.21.11, 26.1.2, 26.2, 26.3, 26.4 |
| Forge | 1.7.10, 1.12.2, 1.17.1, 1.18.2, 1.19.2, 1.20.1, 1.20.6, 1.21.1, 1.21.4, 1.21.5, 1.21.8, 1.21.10, 1.21.11, 26.1.2, 26.2, 26.3, 26.4 |

Each jar covers the Minecraft versions named in `stonecutter.properties.toml` and is called
`NetherPortalAccessibility-<version>+<node>.jar`.

Forge 1.12.2 is a separate Gradle build in `legacy/1.12.2-forge` and needs
[MixinBooter](https://modrinth.com/mod/mixinbooter) up to 12.4; MixinBooter 12.5 to 12.7 crash Forge 1.12.2 at startup.
Forge 1.7.10 is built the same way in `legacy/1.7.10-forge` and needs [UniMixins](https://modrinth.com/mod/unimixins).

## Building

```
./gradlew :26.3-fabric:buildAndCollect
```

builds one node into `build/libs/<version>/`. Use JDK 25 for the Gradle run; each node picks its own Java toolchain.
The older per-version code lives on the branches `1.16` to `1.19`.

## Releasing

Publishing a GitHub release `v<mod.version>` builds every node and uploads the jars to Modrinth and CurseForge
(`.github/workflows/publish.yml`). The repository needs the secrets `MODRINTH_TOKEN` and `CURSEFORGE_TOKEN`.
