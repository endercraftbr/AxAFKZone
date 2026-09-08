# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build Commands

```bash
mvn package              # Build shaded plugin JAR (output: target/)
mvn package -DskipTests  # Skip tests during build
```

## Architecture

This is a **Spigot/Paper/Folia** Minecraft plugin (Java 21, target API 1.20.2) built on the **AxAPI** framework.

### Plugin lifecycle

`AxAFKZone.java` is the entry point. On enable it:
1. Loads `config.yml` and `lang.yml` via AxAPI wrappers
2. Loads all zone YAML files from `plugins/AxAFKZone/zones/` via `Zones.java`
3. Starts `TickZones` scheduler (drives per-zone ticks)
4. Starts `GlobalRewardScheduler` (global AFK rewards)
5. Registers `CommandManager` and event listeners

### Zone system

- `zones/Zones.java` — static `ConcurrentHashMap` registry of all loaded zones; provides `isPlayerInAnyZone(Player)` used by `GlobalRewardScheduler`
- `zones/Zone.java` — one instance per zone file; ticks every 20 ticks (1 s); tracks players with `ConcurrentHashMap`; handles rewards, bossbar, title, actionbar, and IP-based multi-account limiting
- Each zone is stored as a YAML file under `plugins/AxAFKZone/zones/`; template at `src/main/resources/zones/example-zone.yml`

### Reward systems

| System | Class | Trigger |
|---|---|---|
| Zone rewards | `Zone.java` tick | Player inside zone for configured duration |
| Global rewards | `GlobalRewardScheduler.java` | Player AFK *outside* any zone; pauses on zone entry |

`GlobalRewardScheduler` uses `ScheduledExecutorService` (not `BukkitScheduler`) for Folia compatibility. Weighted random selection is handled by `RandomUtils`. Permission: `axafkzone.globalreward`.

### Thread safety

All player state maps use `ConcurrentHashMap`. Any Bukkit API calls from async scheduler threads must be dispatched back to the main thread.

### Key dependencies (pom.xml)

| Dependency | Purpose |
|---|---|
| AxAPI | Config/Lang wrappers, feature flags |
| PlaceholderAPI | Placeholder parsing in rewards/messages |
| bstats | Plugin metrics |
| commons-math3 | Weighted reward math |

## Configuration files

- `config.yml` — command aliases, timer formats, IP limit, global rewards block
- `lang.yml` — all user-facing strings
- `zones/<name>.yml` — per-zone region, rewards, UI settings

`/axaz reload` reloads all of the above via `Reload.java`.
