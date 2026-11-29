package kr.asmbl.projectilesync;

import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * 녹화 중이면 받은 본문을 Flashback 녹화에도 끼운다 — 리플레이에서 같은 시점에 다시 들어와 곧게 그려진다.
 * 설정 recordToFlashback 이 켜져 있을 때만(기본 꺼짐 — Flashback 이 서버 페이로드를 저절로 기록하는지 먼저 본다).
 *
 * <p>Flashback 은 리플렉션으로만 부른다(컴파일 의존 없음 · «Do not redistribute» 라 jar 를 저장소에 두지 않는다).
 * 이름은 Flashback 0.39.10 — 우리 figura_flashback 의 FlashbackAccess 와 같다. 못 찾으면 이 기능만 꺼진다.
 */
final class RecordingBridge {

    private static Method isInReplay;
    private static Field recorder;
    private static Method writePacketAsync;
    private static boolean ready;

    private RecordingBridge() {}

    static void init() {
        try {
            Class<?> flashback = Class.forName("com.moulberry.flashback.Flashback");
            isInReplay = flashback.getMethod("isInReplay");
            recorder = flashback.getField("RECORDER");
            writePacketAsync = Class.forName("com.moulberry.flashback.record.Recorder")
                    .getMethod("writePacketAsync", Packet.class, ConnectionProtocol.class);
            ready = true;
        } catch (ClassNotFoundException e) {
            ProjectileSyncClient.LOGGER.info("Flashback 이 없다 — 녹화 끼우기는 쓰지 않는다");
        } catch (Throwable e) {
            ProjectileSyncClient.LOGGER.warn("Flashback 이름이 바뀌었다 — 녹화 끼우기를 끈다", e);
        }
    }

    static void maybeWrite(MotionPayload payload) {
        if (!ready || !ProjectileSyncClient.config().recordToFlashback()) {
            return;
        }
        try {
            if ((boolean) isInReplay.invoke(null)) {
                return;
            }
            Object rec = recorder.get(null);
            if (rec != null) {
                writePacketAsync.invoke(rec, new ClientboundCustomPayloadPacket(payload), ConnectionProtocol.PLAY);
            }
        } catch (Throwable e) {
            ready = false;
            ProjectileSyncClient.LOGGER.warn("녹화 끼우기 실패 — 이번 실행에서는 끈다", e);
        }
    }
}
