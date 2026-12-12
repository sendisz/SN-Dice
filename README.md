# SN-Dice

A Java plugin for head-to-head Minecraft dice duels. A player sends a wager, their opponent accepts it, and both watch the roll in an animated inventory. Servers can settle wagers through Vault, use XP levels, or run the game for fun.

[SpigotMC release history](https://www.spigotmc.org/resources/sn-dice-the-ultimate-dice-duel-plugin.127475/updates) · [Gameplay video](https://youtu.be/2YWaQWjfvng)

## Play a duel

1. Send `/dice offer Alex 20k` to challenge Alex for 20,000. The configured wager limits apply after expanding the suffix.
2. Alex can use `/dice accept <sender>` or `/dice deny <sender>`. Each sender can keep one outgoing offer. A recipient can choose among several incoming offers until they expire.
3. Acceptance rechecks both balances and the region. The higher roll wins the pot after tax. A draw returns each stake. Use `/dice stats [player]` to view results.

Server owners can configure offer expiry, inbox limits, rank cooldowns, bypass permissions, a permitted play region, sounds, dice faces and Discord notifications.

## Architecture

| Component | Responsibility |
| --- | --- |
| `SNDice` | Bukkit entry point. Loads configuration, selects integrations, and registers the command and listeners. |
| `commands/handlers` | Validates command input and routes offers, responses, stats and administrative actions. |
| `managers/dice/DiceManager` | Tracks pending offers, active players and cooldowns in memory. Coordinates withdrawals and settlement. |
| `gui/DiceGameGUI` | Schedules animation ticks, detects disconnects during rolling and passes the result to the manager. |
| `economy/EconomyProvider` | Common interface for Vault money, whole XP levels and no-economy play. |
| `managers/stats/PlayerStats`, `placeholders/Placeholder` | Stores statistics in per-UUID YAML files and exposes them through the optional PlaceholderAPI expansion. |

## Build and install

Use JDK 17 and Maven 3.9. From the project root run:

```sh
mvn clean verify
```

Copy `target/SN-Dice-1.0.3.jar` into the server's `plugins/` directory and restart it. The plugin targets the Spigot 1.19.4 API and accepts Minecraft 1.19.x, 1.20.x and 1.21.x at startup. Use the Java runtime required by your server.

For money wagers, install Vault and an economy plugin that registers a Vault provider. XP and no-economy modes use the built-in adapters. Install PlaceholderAPI to use placeholders such as `%sn-dice_stats_gamesplayed%` and `%sn-dice_stats_gameswon%`.

The plugin generates `config.yml` for game rules and integrations, `lang.yml` for messages and `numbers.yml` for dice faces. Use `/dice reload` for messages, wager settings and dice layouts. Restart after changing economy integrations or aliases. Configure real Discord webhook URLs only in the server's generated config.

## Settlement notes

This source snapshot preserves the 1.0.3 gameplay implementation. A review of its settlement paths identified these limitations:

- Vault balance checks and withdrawals are separate calls. The game currently starts even if a withdrawal fails, and deposit failures are not reconciled.
- The winner receives the two stakes less tax on the entire pot. With two stakes of 100 and 10% tax, the payout is 180 and the winner's net gain is 80. The profit statistic records 90 in this case.
- XP transfers truncate fractional levels, including fractional payouts. The displayed wager and recorded statistics can differ from the actual level change.
- Disconnect forfeits are detected on animation ticks. The final tick settles the roll before checking online status. If both players leave earlier, the first offline check can award the duel to the other offline player.
- Active stakes live in memory. A server shutdown between withdrawal and settlement has no persistent refund record.
