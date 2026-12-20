package Carpet29Addition.mixins;

//? if < 26.1{
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.monster.Zombie;
//?}else{
/*import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.monster.zombie.Zombie;
*///?}

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static Carpet29Addition.RegistrationRules.disableLeaderZombie;

@Mixin(Zombie.class)
public class DisableLeaderZombieMixin
{
    //? if < 26.1{
    //1.21.1 的领袖加成混在 handleAttributes(F) 里，用随机数判定：nextFloat() < difficulty * 0.05 时追加领袖属性
    //把这次 nextFloat 的返回值改成 1.0，使判定恒不成立，同时保留击退抗性、跟随范围等其余随机加成
    @ModifyExpressionValue(method = "handleAttributes", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextFloat()F"))
    private float disableLeader(float original)
    {
        return disableLeaderZombie ? 1.0F : original;
    }
    //?}else{
    /*@Inject(method ="handleAttributes", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextFloat()F"), cancellable = true)
    private void disableLeaderZombie(float difficultyModifier, EntitySpawnReason spawnReason, CallbackInfo ci)
    {
        if(disableLeaderZombie)ci.cancel();
    }
    *///?}
}
