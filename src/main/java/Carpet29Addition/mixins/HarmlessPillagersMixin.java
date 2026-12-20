package Carpet29Addition.mixins;

import Carpet29Addition.RegistrationRules;

import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
//? if < 26.1{
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraft.world.entity.monster.Pillager;
//?}else{
/*import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.monster.illager.Pillager;
*///?}
import net.minecraft.world.level.Level;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Pillager.class)
public abstract class HarmlessPillagersMixin extends AbstractIllager
{
    protected HarmlessPillagersMixin(EntityType<? extends AbstractIllager> type, Level level) {super(type, level);}
    @Inject(method = "populateDefaultEquipmentSlots", at = @At("HEAD"), cancellable = true)
    private void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty, CallbackInfo ci)
    {
        if (RegistrationRules.harmlessPillagers) ci.cancel();
    }
}
