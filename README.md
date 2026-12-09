# Grapple Unbound

Grappling hooks, ender staffs, wall running and long fall boots for Forge 1.20.1, working with Valkyrien Skies ships: hooks attach to ships, track them as they move and turn, wrap their rope round hulls and terrain, and pay out rope when a hooked ship pulls away. A fork of [yyon's Grappling Hook Mod](https://github.com/yyon/grapplemod) by way of its 1.20.1 port Grappling Hook Mod: Reforged; formerly GrappleVS. Both sides. GPL-3.0.

## Install

The jar into `mods` on the server and every client, with [Cloth Config API](https://www.curseforge.com/minecraft/mc-mods/cloth-config-forge) `[11,12)` and [Camafy](https://github.com/Camawama/Camafy) 0.1.93 or later (below 0.2), both mandatory. Valkyrien Skies 2.4.11 or later 2.4.x is optional: everything works without it, and the ship integration wakes up when it is installed. Config: `config/grappleunbound.toml` (Cloth Config; also a screen in the mod list).

**Coming from GrappleVS** (mod id `grapplemod`): worlds carry over (every `grapplemod:*` entry is remapped to `grappleunbound:*` when the world loads), `config/grapplemod.toml` is moved to `config/grappleunbound.toml` on the first start, and the key binds reset once (`key.grappleunbound.*`).

## Features

### Hooks and upgrades
The Grappling Hook, its upgrades on a Grappling Hook Modifier block (rope, swing, hook thrower, motor, smart motor, double hook, magnet, forcefield, rocket, ender staff, limits; smithing-style), the Ender Grappling Hook, the Magnetic Grappling Hook and Forcefield, Motorized and Rocket hooks, the Ender Staff, Long Fall Boots and Wallrunning Boots; the enchantments Wall Running, Double Jump and Sliding. Config `options.grapplinghook.custom` (`rope`, `hookthrower`, `motor`, `swing`, `enderstaff`, `forcefield`, `magnet`, `doublehook`, `rocket`), `options.longfallboots`, `options.enderstaff`, `options.enchantments` (`wallrun`, `doublejump`, `slide`).

### Keys
Throw left and right (`leftthrow`, `rightthrow`, `boththrow`), climb (`climb`, `climbup`, `climbdown`), slow, jump and detach, motor on and off, rocket, ender launch, slide, hook config (`hookconfig`; the default collides with Full Stop's F3+V and Nice Catch's old cut-line key).

### Valkyrien Skies
Hook attachment points and rope bend points on ships are kept in ship-local coordinates and re-projected every tick; the rope's collision sees a ship at its current pose on both sides and measures each sweep in the frame of what it hit, so a rope hooked to a moving ship wraps round terrain and hulls like one hooked to a block; a hooked ship moving away pays out rope up to the hook's maximum before it snaps; a ship that unloads detaches the hook after a few seconds; hook impacts push ships at the hit point (`hook_ship_impulse`, `hook_ship_pull_force`, `hook_ship_anchor_mass`). Valkyrien Skies is reached only through Camafy.

### Zero and low gravity
The rope's pull follows the local gravity Camafy reports (VS Genesis' space, Ad Astra's planets, Gravity Unbound's fields): a swing in space is a tether, any rope can be climbed there, the slow key brakes in every direction and the jump key lets go; the hook's flight drops by the local gravity; on a light ship a rope pulls with the player's weight at that gravity.

### Servers and minigames
A swing, launch or wall run is simulated on the client, which tells the server where it put the player; the server takes such a move only from a player who has a hook out or carries something of this mod (or did within ten seconds), never into or through a wall and never more than sixteen blocks a tick; ending a grapple acts on the sender's own hooks only; numbers that aren't numbers are refused. A host can switch the hook off for a player through Camafy's match policies (`grappleunbound:grapple`; Game Start's `grappling` rule). The hook claims the player's `MOTION` through Camafy's `PhysicsOwnership` while it moves them.

## Configuration

`config/grappleunbound.toml`, the server's settings under `options`: `options.grapplinghook` (`custom`: the per-hook customisation ranges and defaults; `blocks`: `grapplingBlocks`, `grapplingNonBlocks`, `grappleBreakBlocks`; `other`: `hookaffectsentities`, `rope_snap_buffer`, `default_durability`, `rope_jump_power`, `rope_jump_at_angle`, `rope_jump_cooldown_s`, `climb_speed`, `hook_entity_damage`, `hook_entity_retract_speed`, the ship keys `hook_ship_impulse`, `hook_ship_pull_force`, `hook_ship_anchor_mass`, and `hook_release_distance`), `options.longfallboots` (`longfallbootsrecipe`), `options.enderstaff` (`ender_staff_strength`, `ender_staff_recharge`), `options.enchantments` (`wallrun`: `wall_jump_up`, `wallrun_speed` and the rest; `doublejump`: `doublejumpforce`; `slide`: `slidingjumpforce`; each with its rarity), `options.other` (`override_allowflight`, `airstrafe_max_speed`, `airstrafe_acceleration`, `dont_override_movement_in_air`); the client's own under `clientOptions`: `camera` (the wall-run tilt) and `sounds` (the volumes).

## Building and testing

Java 17, Forge 1.20.1, **Gradle 7.5**: `./gradlew build` after Camafy's `./gradlew publishToMavenLocal`; the build also runs the headless rope tests in `src/test` (`./gradlew test` alone). `./gradlew runClient` for a dev client. The manual checklist is the `Testing` file, with a Valkyrien Skies section; `CODEBASE_AUDIT.md` the audit the 1.0.x fixes answered.

## Upstream, credits and licence

Original mod by yyon ([CurseForge](https://www.curseforge.com/minecraft/mc-mods/grappling-hook-mod), [GitHub](https://github.com/yyon/grapplemod)), GPL-3.0, as is this fork (`COPYING`). Fork, Valkyrien Skies compatibility and Grapple Unbound by Cama. Upstream credits: yyon (the mod), Nyfaria (the 1.18 update), Mayesnake (textures), Grappling Hook Mod: Reforged (Yyon, Nyfaria, Mayesnake, Chummycho: the 1.20.1 port this fork started from), Random832 and LachimHeigrim (bug fixes), Blueberryy, Neerwan and Eufranio (Russian, French and Brazilian Portuguese), Iwan Gabovitch and Outroelison (sounds, CC0), Shivaxi (bug finding).
