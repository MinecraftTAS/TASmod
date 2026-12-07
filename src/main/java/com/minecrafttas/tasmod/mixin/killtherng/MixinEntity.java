package com.minecrafttas.tasmod.mixin.killtherng;

import java.util.Random;
import java.util.UUID;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.minecrafttas.tasmod.TASmod;
import com.minecrafttas.tasmod.ktrng.builtin.EntityRNG;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;

@Mixin(Entity.class)
public class MixinEntity {

	@ModifyExpressionValue(method = "<init>", at = @At(value = "NEW", target = "Ljava/util/Random;"))
	public Random modify_entityRandom(Random original, World world) {
		if (!world.isRemote) {
			return new EntityRNG((Entity) (Object) this);
		}
		return original;
	}

	@WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/MathHelper;getRandomUUID(Ljava/util/Random;)Ljava/util/UUID;"))
	private UUID wrap_getRandomUUID(Random rand, Operation<UUID> original, World world) {
//		return original.call(TASmod.uuidHandler.getNewUUID());
		if (!world.isRemote)
			return TASmod.uuidHandler.getNewUUID();
		return original.call(new Random());
	}

	@Inject(method = "readFromNBT", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/Entity;entityUniqueID:Ljava/util/UUID;", opcode = Opcodes.PUTFIELD))
	public void inject_readUUID(CallbackInfo ci) {
		TASmod.uuidHandler.reverseOnce();
	}
}
