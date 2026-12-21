package com.aeroshide.rose_bush.mixin;

//? if =1.16.1 {
/*import com.aeroshide.rose_bush.api.compat.NetworkingCompat;
import net.minecraft.network.Connection;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerList.class)
public abstract class LegacyNetworkPlayerListMixin {
    @Inject(method = "placeNewPlayer", at = @At("RETURN"))
    private void roseBush$onLegacyPlayerJoin(Connection connection, ServerPlayer player, CallbackInfo ci) {
        NetworkingCompat.dispatchLegacyPlayerJoin(player);
    }

    @Inject(method = "remove", at = @At("HEAD"))
    private void roseBush$onLegacyPlayerDisconnect(ServerPlayer player, CallbackInfo ci) {
        NetworkingCompat.dispatchLegacyPlayerDisconnect(player);
    }
}
*///?} else {
public abstract class LegacyNetworkPlayerListMixin {
}
//?}
