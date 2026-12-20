package Carpet29Addition.mixins;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
//? if < 26.1{
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.animal.SnowGolem;
//?}else{
/*import net.minecraft.world.entity.animal.golem.AbstractGolem;
import net.minecraft.world.entity.animal.golem.SnowGolem;
*///?}
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import static Carpet29Addition.RegistrationRules.snowGolemImmuneMelting;

@Mixin(SnowGolem.class)
public abstract class SnowGolemImmuneMeltingMixin extends AbstractGolem
{
    protected SnowGolemImmuneMeltingMixin(EntityType<? extends AbstractGolem> type, Level level) {
        super(type, level);
    }

    //免疫恶地、沙漠、热带草原、下界生物群系以及它们的变种等生物群系（来自中文mc wiki）和下界的融化（SNOW_GOLEM_MELTS控制）
    //? if < 26.1{
    //1.21.4 的融化判定在 aiStep 内：getBiome(pos).is(BiomeTags.SNOW_GOLEM_MELTS) 成立时调用 hurtServer(serverLevel, onFire, 1)
    //直接拦截这次火焰伤害即可，无需触碰环境属性系统
    @WrapOperation
            (
                    method = "aiStep",
                    at = @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/world/entity/animal/SnowGolem;hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z"
                            )
            )
    private boolean BiomeAndNether(SnowGolem instance, ServerLevel serverLevel, DamageSource source, float amount, Operation<Boolean> original)
    {
        if(snowGolemImmuneMelting) return false;
        return original.call(instance, serverLevel, source, amount);
    }
    //?}else{
    /*@ModifyExpressionValue
            (
                    method = "aiStep",
                    at = @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/world/attribute/EnvironmentAttributeSystem;getValue(Lnet/minecraft/world/attribute/EnvironmentAttribute;Lnet/minecraft/world/phys/Vec3;)Ljava/lang/Object;"
                            )
            )
    private Object BiomeAndNether(Object original)
    {
        if(snowGolemImmuneMelting) return Boolean.FALSE;
        return original;
    }
    *///?}

    //免疫水方块和下雨的融化（其实不该叫融化，因为不受SNOW_GOLEM_MELTS控制）
    @ModifyReturnValue(method = "isSensitiveToWater", at = @At("RETURN"),require = 1)
    private boolean water(boolean original)
    {
        return !snowGolemImmuneMelting && original; //免疫水true -> 对水敏感false，因此要取反
    }
}
