# backup-on-leave

A small server-side Fabric mod that creates a world backup when the last
player leaves the server.

It listens for player disconnects. Once the server has no players left, it
runs `backup create auto-leave-<timestamp>` through the server's command
dispatcher. That command is provided by
[Simple Server Backups](https://modrinth.com/mod/simple-server-backups), which
must be installed alongside this mod.

## Build

```sh
./build.sh
```

This needs JDK 25 (set `JAVAC` and `JAR` if it isn't at the Homebrew path) and
downloads the Minecraft 26.1.2 server libraries and Fabric jars into `libs/` on
first run. The output is `build/backup-on-leave.jar`.

## Install

Copy `build/backup-on-leave.jar` into the server's `mods/` folder, next to Fabric
API and Simple Server Backups.

## Notes

- The check runs on the next server tick after a disconnect, so the player has
  been removed from the list before the count is taken.
- No backup runs while the server is shutting down.
- It doesn't check whether the backup succeeded. Use `/backup list` to confirm.
