# MCmod_ProjectileSync

A client mod that makes fast projectiles fly straight instead of appearing to curve.
Use it together with the server plugin [MCplugin_ProjectileSync](https://github.com/kwangsoo-assemble/MCplugin_ProjectileSync).
Made with AI tools.

## At a glance

| | 1.21.8 (`main`) |
|---|---|
| Version | `0.1.0` |
| Target | Minecraft 1.21.8, Fabric, client only |
| Requires | Fabric API |
| Pair | server plugin MCplugin_ProjectileSync `0.1.0` (payload version 1) |
| Works well with | Flashback (optional) |
| Java | 21 |

Downloads are on the [Releases](https://github.com/kwangsoo-assemble/MCmod_ProjectileSync/releases) page.

## What it does

- Fast arrows no longer look like they curve or jump on the client.
- It sets each projectile to the true position and velocity that the server plugin sends.
- It only receives, so server-side hits and trajectories do not change.
- On a server without the plugin it does nothing.
- It can also write the payloads into Flashback recordings.

## More

The [wiki](https://github.com/kwangsoo-assemble/MCmod_ProjectileSync/wiki) has the details.

- [How it works](https://github.com/kwangsoo-assemble/MCmod_ProjectileSync/wiki/How-it-works): why projectiles curve and what the mod does
- [Flashback](https://github.com/kwangsoo-assemble/MCmod_ProjectileSync/wiki/Flashback): the recording setting
- [Building](https://github.com/kwangsoo-assemble/MCmod_ProjectileSync/wiki/Building)

## License

MIT (`LICENSE`).
