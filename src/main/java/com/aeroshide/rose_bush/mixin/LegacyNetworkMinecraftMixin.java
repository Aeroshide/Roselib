package com.aeroshide.rose_bush.mixin;

//? if <1.20.2 {
/*import com.aeroshide.rose_bush.api.compat.ClientNetworkingCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class LegacyNetworkMinecraftMixin {
    @Inject(method = "clearLevel(Lnet/minecraft/client/gui/screens/Screen;)V", at = @At("HEAD"))
    private void roseBush$onLegacyClientDisconnect(Screen screen, CallbackInfo ci) {
        ClientNetworkingCompat.dispatchLegacyClientDisconnect();
    }
}
*///?} else {
public abstract class LegacyNetworkMinecraftMixin {
}
//?}
