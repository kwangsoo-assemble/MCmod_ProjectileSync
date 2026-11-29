# projectile_sync — 빠른 투사체가 곧게 날게 (Fabric 1.21.8 · 클라 전용)

서버 플러그인 `mc_repositories/plugins/ProjectileSync` 가 보내는 `projectile_sync:motion`(진짜 위치 · 속도)으로 투사체를 덮어쓴다. 플러그인이 없는 서버에서는 아무 일도 안 한다.

- **짝** — 플러그인과 본문 바이트가 같아야 한다(판 1 · 53 바이트). 판이 다르면 본문을 통째로 건너뛴다(덜 읽으면 바닐라가 연결을 끊는다). 계약 검사: 하네스 `projects/mc_repositories/tests/projectile_sync/verify_golden.py`.
- **덮어쓰기** — `setPos` → `setOldPosAndRot` → `lerpMotion`(바닐라 속도 패킷과 같은 길).
- **Flashback** — `config/projectile_sync.json` `recordToFlashback`(기본 false). 켜면 녹화 중에 받은 본문을 녹화에도 끼운다(리플렉션 · 컴파일 의존 없음).
- 빌드: `JAVA_HOME` = JDK 21 · `.\gradlew.bat build` → `build/libs/projectile_sync-<버전>+1.21.8.jar` · 시험 `MotionPayloadTest`
- 배포: 하네스 `projects/_shared/deploy_mod_jars.py`(두 프로필)
- 설계 · 기록: 하네스 `projects/mc_repositories/design/투사체_속도_동기화/plan.md` · `progress.md` M72.
