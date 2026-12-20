package Carpet29Addition.mixins;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import static Carpet29Addition.RegistrationRules.ZhugeCrossbow;

@Mixin(CrossbowItem.class)
public abstract class ZhugeCrossbowMixin extends ProjectileWeaponItem
{
    public ZhugeCrossbowMixin(Properties properties) {super(properties);}
    @ModifyReturnValue(method = "getChargeDuration", at = @At("RETURN"))
    private static int modifyChargeDuration(int original, ItemStack stack, LivingEntity entity) {return ZhugeCrossbow ? 0 : original;}
}
