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

## Configuration

Settings are in `config/backup-on-leave.json`, created with defaults on first start. Restart the server after editing it.

```json
{
  "enabled": true,
  "onLeave": true,
  "onShutdown": false,
  "command": "backup create {name}",
  "leaveNamePrefix": "auto-leave-",
  "shutdownNamePrefix": "auto-shutdown-",
  "timestampFormat": "yyyyMMdd-HHmmss",
  "leaveDelayTicks": 0,
  "minIntervalMinutes": 0,
  "resourceChecks": true,
  "minFreeDiskPercent": 10,
  "maxLoadPerCore": 1.0,
  "maxAverageTickMillis": 45.0
}
```

| Setting | Default | Meaning |
| --- | --- | --- |
| `enabled` | `true` | Turns the mod off entirely when `false`. |
| `onLeave` | `true` | Back up when the last player leaves. |
| `onShutdown` | `false` | Back up when the server stops. |
| `command` | `backup create {name}` | Server command to run. `{name}` is replaced with the backup name. It must contain `{name}`. |
| `leaveNamePrefix` | `auto-leave-` | Prefix for backups made when the last player leaves. |
| `shutdownNamePrefix` | `auto-shutdown-` | Prefix for backups made when the server stops. |
| `timestampFormat` | `yyyyMMdd-HHmmss` | [`java.time` pattern](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/time/format/DateTimeFormatter.html) for the timestamp in the name. |
| `leaveDelayTicks` | `0` | Ticks to wait after the last player leaves before backing up. 20 ticks = 1 second. |
| `minIntervalMinutes` | `0` | Minimum minutes between leave-triggered backups. `0` means no limit. |
| `resourceChecks` | `true` | Check the machine before a leave-triggered backup. Shutdown backups always run. |
| `minFreeDiskPercent` | `10` | Skip the backup if free space on the game disk is below this percentage. `0` disables it. |
| `maxLoadPerCore` | `1.0` | Skip the backup if the 1-minute system load per CPU core is above this. `0` disables it. |
| `maxAverageTickMillis` | `45.0` | Skip the backup if the server's average tick time is above this. Vanilla targets 50 ms. `0` disables it. |

Unknown keys are ignored. Invalid values are replaced with their defaults, and a warning is logged for each one.

---

## How it works

When the last player leaves, the mod waits `leaveDelayTicks`, then checks that the server is running, that nobody is online, and that `minIntervalMinutes` has passed since the last backup. If all of that holds and `resourceChecks` is on, it checks free disk space, system load, and server tick time against the thresholds above. If any check fails, the backup is skipped and a warning is logged. If all of that holds, it runs `command` with the name `leaveNamePrefix` plus the timestamp.

A measurement that can't be taken never blocks a backup.

If `onShutdown` is enabled, it also runs `command` with `shutdownNamePrefix` when the server stops.

The mod doesn't check whether the backup succeeded. Run `/backup list` to confirm.

---

## Building

```sh
./gradlew build
```

The mod JAR is written to `build/libs/`. The build runs the unit tests first.

---

## Support

If you find this project useful, consider supporting its development:

[![GitHub Sponsors](https://img.shields.io/badge/GitHub%20Sponsors-30363D?style=for-the-badge&logo=github&logoColor=white)](https://github.com/sponsors/ewanc26)

The server console shows this link at most once every 180 days. To turn it off, set `opted_out=true` in `config/backup-on-leave/support-notice.properties`.

## Licence

[GNU AGPL v3](LICENSE)
