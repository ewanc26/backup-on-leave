# Contributing to backup-on-leave

A server-side Fabric mod that creates a world backup when the last player leaves. Thanks for wanting to help!

## Getting started

Requires Java 25+. Build with the Gradle wrapper:

```sh
./gradlew build
```

Run the unit tests with `./gradlew test`. To try the mod, copy the JAR into a Fabric 26.1.2 server's `mods/` folder with Fabric API, Fabric Language Kotlin, and Simple Server Backups.

## Notes for this project

- The disconnect callback only sets a flag. The check runs in `END_SERVER_TICK`, after the leaving player has been removed. Don't move it back into the disconnect callback or into `server.execute`: `execute` runs immediately on the server thread, so the leaving player is still in the list.
- Don't back up while the server is stopping. Everyone disconnects during shutdown, so the `isRunning` guard in `shouldBackup` must stay.
- The mod calls the `backup` command through the command dispatcher instead of Simple Server Backups' internal API. Keep it that way unless the command contract changes.

## Before opening a PR

- `./gradlew build` passes.
- Conventional commits; focused PRs; describe the verification.
- If you change behaviour, test it on a running server with a real player joining and leaving.
- AI-assisted PRs welcome; stand behind every line and run the check yourself.

## Licence

See [LICENSE](LICENSE). Contributions accepted under the same terms.
