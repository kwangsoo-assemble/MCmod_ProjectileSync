package kr.asmbl.projectilesync;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 바닐라 1.21.8 은 투사체 속도를 축마다 ±3.9 블록/틱으로 잘라 보낸다. 클라는 그 값으로 화살을 혼자 날리다가
 * 서버 위치(화살은 20틱마다)가 오면 그 자리로 튄다 — «휘어 보이는» 까닭이다.
 * 서버 플러그인 ProjectileSync 가 보낸 진짜 위치 · 속도로 덮어써 클라 계산을 서버와 같게 만든다.
 *
 * <p>받기만 한다 — 서버 판정 · 궤도는 바뀌지 않는다. 플러그인이 없는 서버에서는 아무 일도 안 한다.
 */
public final class ProjectileSyncClient implements ClientModInitializer {

    public static final Logger LOGGER = LoggerFactory.getLogger("projectile_sync");

    public record Config(boolean recordToFlashback) {}

    private static Config config = new Config(false);
    private static boolean warnedVersion;

    static Config config() {
        return config;
    }

    @Override
    public void onInitializeClient() {
        config = loadConfig(FabricLoader.getInstance().getConfigDir().resolve("projectile_sync.json"));
        RecordingBridge.init();
        PayloadTypeRegistry.playS2C().register(MotionPayload.TYPE, MotionPayload.CODEC);
        ClientPlayNetworking.registerGlobalReceiver(MotionPayload.TYPE, (payload, context) -> apply(context.client().level, payload));
    }

    /** 클라 메인 스레드 */
    static void apply(ClientLevel level, MotionPayload p) {
        if (!p.valid()) {
            if (!warnedVersion) {
                warnedVersion = true;
                LOGGER.warn("서버 플러그인과 본문 판이 다르다 — 무시한다(모드 · 플러그인 판을 맞출 것)");
            }
            return;
        }
        if (level == null || !p.finite()) {
            return;
        }
        Entity e = level.getEntity(p.id());
        if (!(e instanceof Projectile)) {
            return;
        }
        e.setPos(p.x(), p.y(), p.z());
        // 바닐라 Projectile.updateRotation 과 같은 식 · 다만 lerp 없이 바로 — 바닐라는 틱마다 20% 만 따라가
        // 잘린 속도로 틀어진 머리가 몇 틱에 걸쳐 돌아오는 것이 «휨» 으로 보인다
        double h = Math.sqrt(p.vx() * p.vx() + p.vz() * p.vz());
        e.setXRot((float) (Math.atan2(p.vy(), h) * (180.0 / Math.PI)));
        e.setYRot((float) (Math.atan2(p.vx(), p.vz()) * (180.0 / Math.PI)));
        // 이전 위치 · 회전도 옮겨야 맞추는 순간 한 프레임 동안 긴 꼬리 · 도는 모습이 그려지지 않는다
        e.setOldPosAndRot();
        // 바닐라 속도 패킷이 부르는 바로 그 길 — 화살의 «박힘» · 수명 정리도 바닐라와 같게 탄다
        e.lerpMotion(p.vx(), p.vy(), p.vz());
        RecordingBridge.maybeWrite(p);
    }

    private static Config loadConfig(Path path) {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        try {
            if (Files.exists(path)) {
                try (Reader r = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                    Config c = gson.fromJson(r, Config.class);
                    if (c != null) {
                        return c;
                    }
                }
            }
            Config c = new Config(false);
            try (Writer w = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                gson.toJson(c, w);
            }
            return c;
        } catch (IOException | RuntimeException e) {
            LOGGER.warn("설정 파일을 못 읽었다 — 기본값으로 간다: " + path, e);
            return new Config(false);
        }
    }
}
