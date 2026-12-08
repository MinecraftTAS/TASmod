package com.minecrafttas.tasmod.mixin.killtherng;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.minecrafttas.tasmod.TASmod;

import net.minecraft.item.ItemMonsterPlacer;

@Mixin(ItemMonsterPlacer.class)
public class MixinItemMonsterPlacer {

	@Inject(method = "applyItemEntityDataToEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;setUniqueId(Ljava/util/UUID;)V"))
	private static void inject_setUniqueId(CallbackInfo ci) {
		TASmod.uuidHandler.setSkipReverse(true);
	}
}
