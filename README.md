# SpearGhost

Paper plugin for Minecraft 1.21.11 (Java 21).

Hold a spear and run `/spearghost`. The spear gets a movement speed bonus that applies
while it is in your main hand. Run the command again to remove the bonus.

## Build
You need JDK 21 and Maven.

    mvn package

The jar is written to `target/SpearGhost-1.0.0.jar`. Copy it into your server's `plugins/`
folder and restart the server.

## Config (`plugins/SpearGhost/config.yml`)
- `mode: levels`, `amount: 2` gives Speed II equivalent (+40% speed). Default.
- `mode: flat` adds `amount` straight to the movement speed attribute. Normal speed is 0.1,
  so a flat 2 is about 21 times faster than walking.

Restart the server after editing; the bonus is applied to a spear when you run the command.

## Permission
`spearghost.use` (everyone by default).

## Notes
- Works on every spear type (wooden through netherite).
- The default spear attack damage and attack speed are kept when the bonus is added.
- Not compiled or tested in-game by the author. If the build or server log shows an error,
  paste it back to Claude to fix.
