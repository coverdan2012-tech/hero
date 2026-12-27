package ru.heroforms;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import java.util.UUID;

public class Net {
    /** action: 0..3 = выбрать персонажа, -1 = способность */
    public record Action(int action) implements CustomPacketPayload {
        public static final Type<Action> TYPE = new Type<>(Identifier.fromNamespaceAndPath("heroforms", "action"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Action> CODEC =
                StreamCodec.composite(ByteBufCodecs.VAR_INT, Action::action, Action::new);
        public Type<Action> type() { return TYPE; }
    }

    /** anim: 0 нет, 1 превращение, 2 поправить волосы */
    public record Sync(UUID player, int form, int anim, boolean flying) implements CustomPacketPayload {
        public static final Type<Sync> TYPE = new Type<>(Identifier.fromNamespaceAndPath("heroforms", "sync"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Sync> CODEC = StreamCodec.composite(
                UUIDUtil.STREAM_CODEC, Sync::player, ByteBufCodecs.VAR_INT, Sync::form,
                ByteBufCodecs.VAR_INT, Sync::anim, ByteBufCodecs.BOOL, Sync::flying, Sync::new);
        public Type<Sync> type() { return TYPE; }
    }
}
