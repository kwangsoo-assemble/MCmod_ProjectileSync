# MCmod_ProjectileSync

> A **client mod** that makes fast projectiles fly straight instead of appearing to curve — Minecraft **1.21.8**, Fabric, client only.
> Use it together with the server plugin [MCplugin_ProjectileSync](https://github.com/kwangsoo-assemble/MCplugin_ProjectileSync).
> Made with AI tools.

## At a glance

| Item | Value |
|---|---|
| Version | `0.1.0` |
| Requires | Fabric API |
| Pair | server plugin MCplugin_ProjectileSync `0.1.0` (payload version 1) |
| Works well with | Flashback (optional) |

## What it does

A vanilla 1.21.8 server clamps projectile velocity to ±3.9 blocks/tick per axis.
So fast arrows look like they curve on the client, and jump whenever a server position arrives.

This mod overwrites the projectile with the **true position and velocity** the server plugin sends (channel `projectile_sync:motion`).

- Position, velocity and heading are set at once. Velocity goes through the same path as the vanilla velocity packet (`lerpMotion`).
- It only receives. Server-side hits and trajectories do not change.
- On a server without the plugin it does nothing.
- A payload with another version is skipped whole with one log line — the connection is not dropped.

## Flashback

`config/projectile_sync.json`

| Key | Default | Meaning |
|---|---|---|
| `recordToFlashback` | `false` | when on, payloads received while recording are also written into the Flashback recording — turn it on if replays still curve |

Flashback is called only through reflection — no Flashback jar is needed to compile.

## Build

JDK 21.

```bash
./gradlew build
# → build/libs/projectile_sync-0.1.0+1.21.8.jar
```

## License

MIT (`LICENSE`).

---

# 한국어

> 빠른 투사체가 휘어 보이지 않고 곧게 날게 하는 **클라이언트 모드**다 — Minecraft **1.21.8** · Fabric · 클라이언트 전용.
> 서버 플러그인 [MCplugin_ProjectileSync](https://github.com/kwangsoo-assemble/MCplugin_ProjectileSync) 와 짝으로 쓴다.
> AI 도구로 만들었다.

## 한눈에

| 항목 | 값 |
|---|---|
| 버전 | `0.1.0` |
| 필요한 것 | Fabric API |
| 짝 | 서버 플러그인 MCplugin_ProjectileSync `0.1.0`(본문 판 1) |
| 함께 쓰면 좋은 것 | Flashback(선택) |

## 하는 일

바닐라 1.21.8 서버는 투사체 속도를 축마다 ±3.9 블록/틱으로 잘라 보낸다.
그래서 빠른 화살은 클라이언트에서 휘어 보이며 날아가고, 서버 위치가 올 때마다 튄다.

이 모드는 서버 플러그인이 보내는 **진짜 위치 · 속도**(채널 `projectile_sync:motion`)로 투사체를 덮어쓴다.

- 위치 · 속도 · 머리 방향을 한 번에 맞춘다. 속도는 바닐라 속도 패킷과 같은 길(`lerpMotion`)로 넣는다.
- 받기만 한다. 서버의 판정 · 궤도는 바뀌지 않는다.
- 플러그인이 없는 서버에서는 아무 일도 안 한다.
- 본문 판이 다르면 통째로 건너뛰고 로그 한 줄을 남긴다 — 연결이 끊기지 않는다.

## Flashback

`config/projectile_sync.json`

| 키 | 기본 | 뜻 |
|---|---|---|
| `recordToFlashback` | `false` | 켜면 녹화 중에 받은 본문을 Flashback 녹화에도 끼운다 — 리플레이에서 휘어 보이면 켠다 |

Flashback 은 리플렉션으로만 부른다 — 컴파일에 Flashback jar 가 필요 없다.

## 빌드

JDK 21.

```bash
./gradlew build
# → build/libs/projectile_sync-0.1.0+1.21.8.jar
```

## 라이선스

MIT (`LICENSE`).
