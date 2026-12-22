package com.xm666.taczrefined.network;

import com.xm666.taczrefined.TaCZRefined;
import com.xm666.taczrefined.compat.BeyondDimensionsHandler;
import com.xm666.taczrefined.handler.ClientReloadHandler;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class ReloadCheckPayloads {
    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToServer(Query.TYPE, StreamCodec.composite(ByteBufCodecs.VAR_INT, Query::id, Query::new),
                (query, context) -> {
                    var player = context.player();
                    context.reply(new Reply(query.id(), BeyondDimensionsHandler.hasAmmo(player, player.getMainHandItem())));
                });
        registrar.playToClient(Reply.TYPE, StreamCodec.composite(ByteBufCodecs.VAR_INT, Reply::id,
                        ByteBufCodecs.BOOL, Reply::available, Reply::new),
                (reply, context) -> ClientReloadHandler.receive(context.player(), reply));
    }

    public record Query(int id) implements CustomPacketPayload {
        static final Type<Query> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(TaCZRefined.MODID, "reload_query"));

        public Type<Query> type() {
            return TYPE;
        }
    }

    public record Reply(int id, boolean available) implements CustomPacketPayload {
        static final Type<Reply> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(TaCZRefined.MODID, "reload_reply"));

        public Type<Reply> type() {
            return TYPE;
        }
    }
}
