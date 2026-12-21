package com.aeroshide.rose_bush.mixin;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

//? if <1.20.2 {
/*import org.spongepowered.asm.mixin.MixinEnvironment;
import java.util.ArrayList;
*///?}

import java.util.List;
import java.util.Set;

public final class RoseBushMixinPlugin implements IMixinConfigPlugin {
    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        //? if <1.20.2 {
        /*List<String> mixins = new ArrayList<String>();
        //? if =1.16.1 {
        mixins.add("LegacyNetworkPlayerListMixin");
        //?}
        if (MixinEnvironment.getCurrentEnvironment().getSide() == MixinEnvironment.Side.CLIENT) {
            mixins.add("LegacyNetworkMinecraftMixin");
        }
        return mixins.isEmpty() ? null : mixins;
        *///?} else {
        return null;
        //?}
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
