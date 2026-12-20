//? if >=26.2 <26.4{
/*package Carpet29Addition.mixins;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.FlintAndSteelDispenseItemBehavior;
import net.minecraft.core.dispenser.OptionalDispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static Carpet29Addition.RegistrationRules.dispenserFlintAndSteelFailKeepDurability;
import static net.minecraft.core.dispenser.FlintAndSteelDispenseItemBehavior.tryIgniteExplosiveEntities;

//我替Mojang修bug😋
@Mixin(FlintAndSteelDispenseItemBehavior.class)
public class DispenserFlintAndSteelFailKeepDurabilityMixin extends OptionalDispenseItemBehavior
{                              //这里不能在if(this.isSuccess())的判断前面注入，因为前面已经执行了点燃，这里只是判断是否点燃
                               //想要阻止不可点燃的方块被发射器用打火石点人不消耗耐久得在执行点燃前把整个方法return
                               //也就是cir.setReturnValue(dispensed);
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private void keepDurability(BlockSource source, ItemStack dispensed, CallbackInfoReturnable<ItemStack> cir)
    {
        if(!dispenserFlintAndSteelFailKeepDurability) return;
        ServerLevel level = source.level();
        Direction facing = source.state().getValue(DispenserBlock.FACING);
        BlockPos targetPos = source.pos().relative(facing);
        BlockState target = level.getBlockState(targetPos);
        if
        (
                !tryIgniteExplosiveEntities(level, targetPos)
                && !BaseFireBlock.canBePlacedAt(level, targetPos, facing)
                && !CampfireBlock.canLight(target)
                && !CandleBlock.canLight(target)
                && !CandleCakeBlock.canLight(target)
                && !(target.getBlock() instanceof TntBlock)
        )
        {
            this.setSuccess(false);
            cir.setReturnValue(dispensed);
        }
    }
}
*///?}
