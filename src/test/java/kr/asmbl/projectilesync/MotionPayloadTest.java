package kr.asmbl.projectilesync;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.junit.jupiter.api.Test;

import java.util.HexFormat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MotionPayloadTest {

    /** 서버 플러그인 시험과 같은 바이트 — 하네스 tests/projectile_sync/golden.txt */
    static final String GOLDEN = "01"
            + "0000303a"
            + "4059000000000000" + "4050400000000000" + "c06f400000000000"
            + "4018000000000000" + "3fe0000000000000" + "c028000000000000";

    @Test
    void decodesPluginBytes() {
        ByteBuf buf = Unpooled.wrappedBuffer(HexFormat.of().parseHex(GOLDEN));
        MotionPayload p = MotionPayload.decode(buf);
        assertTrue(p.valid());
        assertEquals(0, buf.readableBytes(), "남은 바이트가 있으면 바닐라가 연결을 끊는다");
        assertEquals(12346, p.id());
        assertEquals(100.0, p.x());
        assertEquals(65.0, p.y());
        assertEquals(-250.0, p.z());
        assertEquals(6.0, p.vx());
        assertEquals(0.5, p.vy());
        assertEquals(-12.0, p.vz());
    }

    @Test
    void writeIsSameBytes() {
        ByteBuf buf = Unpooled.buffer();
        new MotionPayload(true, 12346, 100.0, 65.0, -250.0, 6.0, 0.5, -12.0).write(buf);
        byte[] out = new byte[buf.readableBytes()];
        buf.readBytes(out);
        assertEquals(GOLDEN, HexFormat.of().formatHex(out));
    }

    @Test
    void unknownVersionIsSkippedWhole() {
        ByteBuf buf = Unpooled.wrappedBuffer(HexFormat.of().parseHex("02" + GOLDEN.substring(2)));
        MotionPayload p = MotionPayload.decode(buf);
        assertFalse(p.valid());
        assertEquals(0, buf.readableBytes());
    }

    @Test
    void rejectsNonFinite() {
        assertFalse(new MotionPayload(true, 1, 0, Double.NaN, 0, 0, 0, 0).finite());
        assertTrue(new MotionPayload(true, 1, 0, 0, 0, 6, 0, 0).finite());
    }
}
