# IdleGuard

Real-activity detection for Minecraft servers. Warns and kicks players who are actually
away from the keyboard - including players using automation scripts that simulate movement
or chat.

**NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.**

Not an anti-cheat. No client-side software, no protocol injection - pure server-side
behaviour, built on the official Paper API.

## Features

### Free

- Multi-signal activity tracking:
  chat, commands, block interactions, inventory clicks, movement (by block change),
  arm swing, hand swap, fishing, item drops, block placing, dealing damage.
- Configurable inactivity timeout, one-time warning, and kick.
- Per-world rules.
- Staff / whitelist exemptions via permissions.
- `/idleguard reload|status` admin commands.

### Pro

- Macro behaviour heuristics: repeated commands, fixed-interval actions,
  zero-variance movement, weighted scoring.
- Random captcha spot-checks to prevent false positives.
- `- /idleguard check` panel and AFK history.
- Discord webhook notifications.
- PlaceholderAPI, LuckPerms and Folia integration.

See the `/idleguard status` output or the release page for the Pro store link.

## Requirements

- Java 25+
- Paper 1.21.11 or newer (26.x supported)

## Installation

1. Drop `IdleGuard-<version>.jar` into your server's `plugins/` folder.
2. Restart the server.
3. Edit `plugins/IdleGuard/config.yml` to match your server's rules.
4. Run `/idleguard reload`.

## Configuration

```yaml
warn-after: 180      # warn after this many seconds of inactivity
kick-after: 300      # kick after this many seconds of inactivity
check-interval: 5    # how often the check task runs (seconds)
enabled-worlds: ["*"]
exempt-permissions: ["idleguard.exempt"]
```

## Permissions

| Permission | Default | Purpose |
| --- | --- | --- |
| `idleguard.admin` | op | Use `/idleguard` commands |
| `idleguard.exempt` | false | Never marked AFK |

## Support

Report issues on GitHub Issues. Include your server version, IdleGuard version,
and relevant log output.

## License

MIT - see [LICENSE](LICENSE).
