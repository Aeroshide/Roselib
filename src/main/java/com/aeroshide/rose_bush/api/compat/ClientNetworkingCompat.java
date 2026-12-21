package com.aeroshide.rose_bush.api.compat;

import java.util.function.Consumer;

//? if <1.20.2 {
/*import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
*///?}

//? if >=1.20.5 {
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//?} elif =1.16.1 {
/*import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.network.ClientSidePacketRegistry;
import net.fabricmc.fabric.api.network.PacketConsumer;
import net.fabricmc.fabric.api.network.PacketContext;
import net.minecraft.network.FriendlyByteBuf;
*///?} else {
/*import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.FriendlyByteBuf;
*///?}

public final class ClientNetworkingCompat {
    //? if <1.20.2 {
    /*private static final List<Runnable> DISCONNECT_LISTENERS = new CopyOnWriteArrayList<Runnable>();
    *///?}

    private ClientNetworkingCompat() {
    }

    public static void sendToServer(String namespace, String path, byte[] data) {
        byte[] safeData = data != null ? data : new byte[0];
        //? if >=1.20.5 {
        CustomPacketPayload.Type<NetworkingCompat.RawPayload> type = NetworkingCompat.getOrCreateType(namespace, path);
        ClientPlayNetworking.send(new NetworkingCompat.RawPayload(type, safeData));
        //?} elif =1.16.1 {
        /*FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeByteArray(safeData);
        ClientSidePacketRegistry.INSTANCE.sendToServer(NetworkingCompat.channelId(namespace, path), buf);
        *///?} else {
        /*FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeByteArray(safeData);
        ClientPlayNetworking.send(NetworkingCompat.channelId(namespace, path), buf);
        *///?}
    }

    public static void registerClientReceiver(String namespace, String path, final Consumer<byte[]> handler) {
        if (handler == null) {
            throw new IllegalArgumentException("handler cannot be null");
        }
        //? if >=1.20.5 {
        CustomPacketPayload.Type<NetworkingCompat.RawPayload> type = NetworkingCompat.getOrCreateType(namespace, path);
        ClientPlayNetworking.registerGlobalReceiver(type, new ClientPlayNetworking.PlayPayloadHandler<NetworkingCompat.RawPayload>() {
            @Override
            public void receive(NetworkingCompat.RawPayload payload, ClientPlayNetworking.Context context) {
                final byte[] data = payload.getData();
                context.client().execute(new Runnable() {
                    @Override
                    public void run() {
                        handler.accept(data);
                    }
                });
            }
        });
        //?} elif =1.16.1 {
        /*ClientSidePacketRegistry.INSTANCE.register(NetworkingCompat.channelId(namespace, path), new PacketConsumer() {
            @Override
            public void accept(PacketContext context, FriendlyByteBuf buf) {
                final byte[] data = buf.readByteArray();
                context.getTaskQueue().execute(new Runnable() {
                    @Override
                    public void run() {
                        handler.accept(data);
                    }
                });
            }
        });
        *///?} else {
        /*ClientPlayNetworking.registerGlobalReceiver(NetworkingCompat.channelId(namespace, path), new ClientPlayNetworking.PlayChannelHandler() {
            @Override
            public void receive(Minecraft client, ClientPacketListener packetListener, FriendlyByteBuf buf, PacketSender sender) {
                final byte[] data = buf.readByteArray();
                client.execute(new Runnable() {
                    @Override
                    public void run() {
                        handler.accept(data);
                    }
                });
            }
        });
        *///?}
    }

    public static void onClientDisconnect(final Runnable listener) {
        if (listener == null) {
            throw new IllegalArgumentException("listener cannot be null");
        }
        //? if <1.20.2 {
        /*// Fabric Networking <1.20.2 only fires DISCONNECT on onDisconnect(), which Minecraft.clearLevel() skips.
        DISCONNECT_LISTENERS.add(listener);
        *///?}
        //? if !=1.16.1 {
        ClientPlayConnectionEvents.DISCONNECT.register(new ClientPlayConnectionEvents.Disconnect() {
            @Override
            public void onPlayDisconnect(ClientPacketListener handler, Minecraft client) {
                listener.run();
            }
        });
        //?}
    }

    //? if <1.20.2 {
    /*public static void dispatchLegacyClientDisconnect() {
        for (Runnable listener : DISCONNECT_LISTENERS) {
            listener.run();
        }
    }
    *///?}
}
