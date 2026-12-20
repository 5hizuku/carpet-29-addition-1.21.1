//? if >=26.2{
/*package Carpet29Addition.mixins;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import net.minecraft.world.entity.monster.cubemob.SulfurCube;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import static Carpet29Addition.RegistrationRules.safeTntSulfurCube;

@Mixin(SulfurCube.class)
public class SafeTntSulfurCubeMixin
{
    @ModifyExpressionValue(method = "hurtServer", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/damagesource/DamageSource;is(Lnet/minecraft/tags/TagKey;)Z"))
    private boolean safeHurtServer(boolean original) {return !safeTntSulfurCube && original;}
}
*///?}
