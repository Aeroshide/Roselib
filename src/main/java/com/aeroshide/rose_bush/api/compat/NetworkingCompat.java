package com.aeroshide.rose_bush.api.compat;

import net.minecraft.server.level.ServerPlayer;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}

//? if >=1.20.5 {
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.codec.StreamDecoder;
import net.minecraft.network.codec.StreamEncoder;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
//?} elif =1.16.1 {
/*import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.network.PacketConsumer;
import net.fabricmc.fabric.api.network.PacketContext;
import net.fabricmc.fabric.api.network.ServerSidePacketRegistry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
*///?} else {
/*import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
*///?}

public final class NetworkingCompat {
    //? if >=1.20.5 {
    private static final ConcurrentHashMap<String, CustomPacketPayload.Type<RawPayload>> TYPES = new ConcurrentHashMap<String, CustomPacketPayload.Type<RawPayload>>();
    private static final Set<String> REGISTERED_S2C = ConcurrentHashMap.newKeySet();
    private static final Set<String> REGISTERED_C2S = ConcurrentHashMap.newKeySet();
    //?} elif =1.16.1 {
    /*private static final List<Consumer<ServerPlayer>> JOIN_LISTENERS = new CopyOnWriteArrayList<Consumer<ServerPlayer>>();
    private static final List<Consumer<ServerPlayer>> DISCONNECT_LISTENERS = new CopyOnWriteArrayList<Consumer<ServerPlayer>>();
    *///?}

    private NetworkingCompat() {
    }

    //? if >=1.21.11 {
    static Identifier channelId(String namespace, String path) {
        return Identifier.fromNamespaceAndPath(namespace, path);
    }
    //?} elif >=1.21 {
    /*static ResourceLocation channelId(String namespace, String path) {
        return ResourceLocation.fromNamespaceAndPath(namespace, path);
    }
    *///?} else {
    /*static ResourceLocation channelId(String namespace, String path) {
        return new ResourceLocation(namespace, path);
    }
    *///?}

    //? if >=1.20.5 {
    public static final class RawPayload implements CustomPacketPayload {
        private final CustomPacketPayload.Type<RawPayload> payloadType;
        private final byte[] data;

        public RawPayload(CustomPacketPayload.Type<RawPayload> payloadType, byte[] data) {
            this.payloadType = payloadType;
            this.data = data != null ? data : new byte[0];
        }

        public byte[] getData() {
            return this.data;
        }

        @Override
        public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
            return this.payloadType;
        }
    }

    static CustomPacketPayload.Type<RawPayload> getOrCreateType(String namespace, String path) {
        String key = namespace + ":" + path;
        CustomPacketPayload.Type<RawPayload> existing = TYPES.get(key);
        if (existing != null) {
            return existing;
        }
        CustomPacketPayload.Type<RawPayload> created = new CustomPacketPayload.Type<RawPayload>(channelId(namespace, path));
        CustomPacketPayload.Type<RawPayload> raced = TYPES.putIfAbsent(key, created);
        return raced != null ? raced : created;
    }

    private static StreamCodec<FriendlyByteBuf, RawPayload> codecFor(final CustomPacketPayload.Type<RawPayload> type) {
        return StreamCodec.of(
                new StreamEncoder<FriendlyByteBuf, RawPayload>() {
                    @Override
                    public void encode(FriendlyByteBuf buf, RawPayload payload) {
                        buf.writeByteArray(payload.getData());
                    }
                },
                new StreamDecoder<FriendlyByteBuf, RawPayload>() {
                    @Override
                    public RawPayload decode(FriendlyByteBuf buf) {
                        return new RawPayload(type, buf.readByteArray());
                    }
                }
        );
    }
    //?}

    public static void registerS2C(String namespace, String path) {
        //? if >=1.20.5 {
        String key = namespace + ":" + path;
        if (!REGISTERED_S2C.add(key)) {
            return;
        }
        CustomPacketPayload.Type<RawPayload> type = getOrCreateType(namespace, path);
        StreamCodec<FriendlyByteBuf, RawPayload> codec = codecFor(type);
        //? if >=26.1 {
        PayloadTypeRegistry.clientboundPlay().register(type, codec);
        //?} else {
        /*PayloadTypeRegistry.playS2C().register(type, codec);
        *///?}
        //?}
    }

    public static void registerC2S(String namespace, String path) {
        //? if >=1.20.5 {
        String key = namespace + ":" + path;
        if (!REGISTERED_C2S.add(key)) {
            return;
        }
        CustomPacketPayload.Type<RawPayload> type = getOrCreateType(namespace, path);
        StreamCodec<FriendlyByteBuf, RawPayload> codec = codecFor(type);
        //? if >=26.1 {
        PayloadTypeRegistry.serverboundPlay().register(type, codec);
        //?} else {
        /*PayloadTypeRegistry.playC2S().register(type, codec);
        *///?}
        //?}
    }

    public static boolean canSendToPlayer(ServerPlayer player, String namespace, String path) {
        if (player == null) {
            return false;
        }
        //? if >=1.20.5 {
        return ServerPlayNetworking.canSend(player, getOrCreateType(namespace, path));
        //?} elif =1.16.1 {
        /*return ServerSidePacketRegistry.INSTANCE.canPlayerReceive(player, channelId(namespace, path));
        *///?} else {
        /*return ServerPlayNetworking.canSend(player, channelId(namespace, path));
        *///?}
    }

    public static void sendToPlayer(ServerPlayer player, String namespace, String path, byte[] data) {
        if (player == null) {
            return;
        }
        byte[] safeData = data != null ? data : new byte[0];
        //? if >=1.20.5 {
        CustomPacketPayload.Type<RawPayload> type = getOrCreateType(namespace, path);
        // 1.20.5+ negotiates channels during Configuration before JOIN; skip vanilla clients safely.
        if (!ServerPlayNetworking.canSend(player, type)) {
            return;
        }
        ServerPlayNetworking.send(player, new RawPayload(type, safeData));
        //?} elif =1.16.1 {
        /*FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeByteArray(safeData);
        ServerSidePacketRegistry.INSTANCE.sendToPlayer(player, channelId(namespace, path), buf);
        *///?} else {
        /*FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeByteArray(safeData);
        ServerPlayNetworking.send(player, channelId(namespace, path), buf);
        *///?}
    }

    public static void registerServerReceiver(String namespace, String path, final BiConsumer<ServerPlayer, byte[]> handler) {
        if (handler == null) {
            throw new IllegalArgumentException("handler cannot be null");
        }
        //? if >=1.20.5 {
        CustomPacketPayload.Type<RawPayload> type = getOrCreateType(namespace, path);
        ServerPlayNetworking.registerGlobalReceiver(type, new ServerPlayNetworking.PlayPayloadHandler<RawPayload>() {
            @Override
            public void receive(RawPayload payload, final ServerPlayNetworking.Context context) {
                final byte[] data = payload.getData();
                context.server().execute(new Runnable() {
                    @Override
                    public void run() {
                        handler.accept(context.player(), data);
                    }
                });
            }
        });
        //?} elif =1.16.1 {
        /*ServerSidePacketRegistry.INSTANCE.register(channelId(namespace, path), new PacketConsumer() {
            @Override
            public void accept(final PacketContext context, FriendlyByteBuf buf) {
                final byte[] data = buf.readByteArray();
                context.getTaskQueue().execute(new Runnable() {
                    @Override
                    public void run() {
                        Player player = context.getPlayer();
                        if (player instanceof ServerPlayer) {
                            handler.accept((ServerPlayer) player, data);
                        }
                    }
                });
            }
        });
        *///?} else {
        /*ServerPlayNetworking.registerGlobalReceiver(channelId(namespace, path), new ServerPlayNetworking.PlayChannelHandler() {
            @Override
            public void receive(MinecraftServer server, final ServerPlayer player, ServerGamePacketListenerImpl packetListener, FriendlyByteBuf buf, PacketSender sender) {
                final byte[] data = buf.readByteArray();
                server.execute(new Runnable() {
                    @Override
                    public void run() {
                        handler.accept(player, data);
                    }
                });
            }
        });
        *///?}
    }

    public static void onPlayerJoin(final Consumer<ServerPlayer> listener) {
        if (listener == null) {
            throw new IllegalArgumentException("listener cannot be null");
        }
        //? if =1.16.1 {
        /*JOIN_LISTENERS.add(listener);
        *///?} else {
        ServerPlayConnectionEvents.JOIN.register(new ServerPlayConnectionEvents.Join() {
            @Override
            public void onPlayReady(ServerGamePacketListenerImpl handler, net.fabricmc.fabric.api.networking.v1.PacketSender sender, MinecraftServer server) {
                listener.accept(handler.player);
            }
        });
        //?}
    }

    public static void onPlayerDisconnect(final Consumer<ServerPlayer> listener) {
        if (listener == null) {
            throw new IllegalArgumentException("listener cannot be null");
        }
        //? if =1.16.1 {
        /*DISCONNECT_LISTENERS.add(listener);
        *///?} else {
        ServerPlayConnectionEvents.DISCONNECT.register(new ServerPlayConnectionEvents.Disconnect() {
            @Override
            public void onPlayDisconnect(ServerGamePacketListenerImpl handler, MinecraftServer server) {
                listener.accept(handler.player);
            }
        });
        //?}
    }

    //? if =1.16.1 {
    /*public static void dispatchLegacyPlayerJoin(ServerPlayer player) {
        for (Consumer<ServerPlayer> listener : JOIN_LISTENERS) {
            listener.accept(player);
        }
    }

    public static void dispatchLegacyPlayerDisconnect(ServerPlayer player) {
        for (Consumer<ServerPlayer> listener : DISCONNECT_LISTENERS) {
            listener.accept(player);
        }
    }
    *///?}
}
