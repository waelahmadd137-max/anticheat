# SubutAntiCheat

A Paper 1.21 plugin that helps prevent ESP (wallhack) and Freecam cheats.

## Features

### Anti-ESP
- Automatically hides players behind walls to prevent ESP/X-Ray cheats
- Configurable detection ranges and distances
- Uses raytrace detection to check line of sight
- Only shows players when there's a clear view

### Anti-Freecam
- Detects suspicious freecam camera movement
- Monitors players who are stationary but looking around rapidly
- Configurable violation thresholds
- Auto-kick for repeated violations
- Teleport players back when detected

## Installation

1. Download the latest release JAR file
2. Place it in your server's `plugins` folder
3. Restart your server
4. Configure the plugin in `plugins/SubutAntiCheat/config.yml`

## Building from Source

Requirements:
- Java 21 or higher
- Maven

```bash
cd SubutAntiCheat
mvn clean package
```

The compiled JAR will be in the `target` folder.

## Commands

| Command | Description | Permission |
|---------|-------------|------------|
| `/subutac reload` | Reload the configuration | `subutanticheat.admin` |
| `/subutac stats <player>` | View player violations | `subutanticheat.admin` |
| `/subutac toggle <esp\|freecam>` | Toggle checks on/off | `subutanticheat.admin` |
| `/subutac reset <player>` | Reset player violations | `subutanticheat.admin` |

Aliases: `/sac`

## Permissions

| Permission | Description | Default |
|------------|-------------|---------|
| `subutanticheat.admin` | Access to all commands | OP |
| `subutanticheat.bypass` | Bypass all anti-cheat checks | false |

## Configuration

```yaml
# Anti-ESP Settings
anti-esp:
  enabled: true
  max-wall-distance: 32        # Maximum distance to check through walls
  check-interval: 10           # Check every X ticks (20 ticks = 1 second)
  hide-distance: 48            # Hide players beyond this distance

# Anti-Freecam Settings
anti-freecam:
  enabled: true
  max-camera-distance: 8       # Maximum allowed camera distance
  check-interval: 5            # Check every X ticks
  kick-threshold: 10           # Kick after this many violations
  violation-reset-time: 60     # Reset violations after X seconds

# General Settings
general:
  debug-mode: false            # Enable verbose logging
  notify-admins: true          # Notify admins of violations
  prefix: "&c[SubutAC]&r"      # Alert message prefix

# Actions
actions:
  esp-detection:
    notify: true               # Notify admins when ESP detected
    
  freecam-detection:
    notify: true               # Notify admins when freecam detected
    teleport-back: true        # Teleport player to last known position
    kick-on-threshold: true    # Kick when threshold reached
```

## How It Works

### Anti-ESP
The plugin uses Paper's entity hiding API combined with raytrace detection:
1. Periodically checks all players' line of sight to other players
2. Uses raytrace to detect if there are blocks between players
3. Hides players that are behind walls beyond the configured distance
4. Automatically shows players when they come into view

This makes ESP/wallhack cheats ineffective as the server doesn't send player data when they're hidden behind walls.

### Anti-Freecam
Freecam is harder to detect server-side, but the plugin uses heuristics:
1. Tracks player position and head rotation
2. Detects when players are completely still but moving their camera
3. Increments violations when suspicious patterns are detected
4. Can teleport players back or kick them after multiple violations

**Note:** Freecam detection may have false positives if players are AFK while moving their mouse. Adjust the `kick-threshold` accordingly.

## Known Limitations

- **Freecam Detection**: Server-side freecam detection is imperfect. The plugin uses behavioral heuristics which may not catch all cases or may occasionally false-flag legitimate players.
- **Performance**: On servers with many players, the ESP check runs frequently. Adjust `check-interval` if you experience performance issues.
- **Client Mods**: Some sophisticated client mods may try to work around these protections.

## Compatibility

- **Server**: Paper 1.21+ (may work on other versions but not guaranteed)
- **Java**: Java 21 or higher required

## Support

If you encounter issues or have suggestions, please create an issue on the project repository.

## License

This plugin is provided as-is for use on Minecraft servers. Feel free to modify and distribute.

## Credits

Created for the Minecraft anti-cheat community. Special thanks to the Paper team for their excellent server software.
