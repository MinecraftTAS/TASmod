package com.minecrafttas.tasmod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.minecrafttas.tasmod.util.TicksyncTimer;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Timer;

@Mixin(Minecraft.class)
public class MixinTimer {
	@ModifyExpressionValue(method = "<init>", at = @At(value = "NEW", target = "Lnet/minecraft/util/Timer;"))
	public Timer modify_timer(Timer original) {
		return new TicksyncTimer(20f);
	}
}
