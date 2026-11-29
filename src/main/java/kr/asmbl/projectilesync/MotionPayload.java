package kr.asmbl.projectilesync;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * 서버 플러그인 ProjectileSync 가 보내는 projectile_sync:motion 본문 — 플러그인 MotionCodec 과 바이트가 같아야 한다.
 * byte 판(1) · int 엔티티 id · double x y z · double vx vy vz = 53 바이트 · 빅엔디언.
 *
 * <p>판이 다르면 나머지를 건너뛰고 valid=false 로 둔다 — 덜 읽고 남기면 바닐라가 «남은 바이트» 로 연결을 끊는다.
 */
public record MotionPayload(boolean valid, int id, double x, double y, double z, double vx, double vy, double vz)
        implements CustomPacketPayload {

    public static final byte VERSION = 1;
    public static final Type<MotionPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("projectile_sync", "motion"));
    public static final StreamCodec<FriendlyByteBuf, MotionPayload> CODEC =
            CustomPacketPayload.codec(MotionPayload::write, MotionPayload::decode);

    static MotionPayload decode(ByteBuf buf) {
        byte version = buf.readByte();
        if (version != VERSION) {
            buf.skipBytes(buf.readableBytes());
            return new MotionPayload(false, 0, 0, 0, 0, 0, 0, 0);
        }
        return new MotionPayload(true, buf.readInt(),
                buf.readDouble(), buf.readDouble(), buf.readDouble(),
                buf.readDouble(), buf.readDouble(), buf.readDouble());
    }

    /** 클라는 보내지 않지만 Flashback 녹화에 끼울 때 이 길로 다시 쓴다 */
    void write(ByteBuf buf) {
        buf.writeByte(VERSION);
        buf.writeInt(id);
        buf.writeDouble(x);
        buf.writeDouble(y);
        buf.writeDouble(z);
        buf.writeDouble(vx);
        buf.writeDouble(vy);
        buf.writeDouble(vz);
    }

    boolean finite() {
        return Double.isFinite(x) && Double.isFinite(y) && Double.isFinite(z)
                && Double.isFinite(vx) && Double.isFinite(vy) && Double.isFinite(vz);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
