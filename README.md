<p align="center">
  <a href="https://github.com/ewanc26/backup-on-leave/actions/workflows/ci.yml"><img src="https://github.com/ewanc26/backup-on-leave/actions/workflows/ci.yml/badge.svg" alt="CI"></a>
  <a href="https://github.com/sponsors/ewanc26"><img src="https://img.shields.io/github/sponsors/ewanc26?logo=githubsponsors&logoColor=white&label=sponsors" alt="Sponsor"></a>
</p>

# backup-on-leave

A server-side Fabric mod that creates a world backup when the last player leaves the server.

---

## Requirements

- Minecraft 26.1.2 Fabric server
- Java 25+
- [Fabric API](https://modrinth.com/mod/fabric-api)
- [Fabric Language Kotlin](https://modrinth.com/mod/fabric-language-kotlin)
- [Simple Server Backups](https://modrinth.com/mod/simple-server-backups), which provides the `backup` command

---

## Installation

1. Download the latest JAR from the [releases page](https://github.com/ewanc26/backup-on-leave/releases), or build it (see below)
2. Put it in the server's `mods/` folder, next to the requirements above
3. Start the server

---

## How it works

When a player disconnects, the mod checks at the end of the current server tick. If the server is running and nobody is online, it runs:

```
backup create auto-leave-<yyyyMMdd-HHmmss>
```

It does nothing while the server is shutting down, since everyone disconnects then.

It doesn't check whether the backup succeeded. Run `/backup list` to confirm.

---

## Building

```sh
./gradlew build
```

The mod JAR is written to `build/libs/`. The build runs the unit tests first.

---

## Licence

[GNU AGPL v3](LICENSE)
