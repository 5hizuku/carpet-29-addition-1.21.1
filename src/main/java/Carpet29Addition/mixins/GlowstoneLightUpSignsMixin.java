package Carpet29Addition.mixins;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SignApplicator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
//? if >=26.3{
/*import net.minecraft.world.level.block.entity.SignTextSlot;
*///?}
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static Carpet29Addition.RegistrationRules.glowstoneLightUpSigns;

@Mixin(SignBlock.class)
public class GlowstoneLightUpSignsMixin implements SignApplicator
{
    @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
    public void useItemOn
            (
                    ItemStack itemStack,
                    BlockState state,
                    Level level,
                    BlockPos pos,
                    Player player,
                    InteractionHand hand,
                    BlockHitResult hitResult,
                    CallbackInfoReturnable<InteractionResult> cir
            )
    {
        //这五句判断合起来会被编译器误判恒为true，所以我就全分开写了
        if (!glowstoneLightUpSigns) return;
        if (!(level instanceof ServerLevel serverLevel)) return;
        if (!(level.getBlockEntity(pos) instanceof SignBlockEntity sign)) return;
        if (sign.isWaxed()) return;
        if (((SignBlock) (Object) this).otherPlayerIsEditingSign(player, sign)) return;
        if(itemStack.is(Items.GLOWSTONE_DUST))
        {
            boolean applied;
            //? if >=26.3{
            /*SignTextSlot slot = sign.getSlotPlayerIsFacing(player);
            applied = this.canApplyToSign(sign.getText(slot), itemStack, player) && this.tryApplyToSign(serverLevel, sign, slot, itemStack, player);
            if (applied)
            {
                sign.executeClickCommandsIfPresent(serverLevel, player, pos, slot);
            }
            *///?}
            //? if >=26.1 && <26.3{
            /*boolean isFrontText = sign.isFacingFrontText(player);
            applied = this.canApplyToSign(sign.getText(isFrontText), itemStack, player) && this.tryApplyToSign(serverLevel, sign, isFrontText, itemStack, player);
            if (applied)
            {
                sign.executeClickCommandsIfPresent(serverLevel, player, pos, isFrontText);
            }
            *///?}
            //? if <26.1{
            boolean isFrontText = sign.isFacingFrontText(player);
            applied = this.canApplyToSign(sign.getText(isFrontText), player) && this.tryApplyToSign(serverLevel, sign, isFrontText, player);
            if (applied)
            {
                sign.executeClickCommandsIfPresent(player, serverLevel, pos, isFrontText);
            }
            //?}
            if (applied)
            {
                player.awardStat(Stats.ITEM_USED.get(itemStack.getItem()));
                serverLevel.gameEvent(GameEvent.BLOCK_CHANGE, sign.getBlockPos(), GameEvent.Context.of(player, sign.getBlockState()));
                itemStack.consume(1, player);
                //? if <26.1{
                cir.setReturnValue(InteractionResult.SUCCESS);
                //?}else{
                /*cir.setReturnValue(InteractionResult.SUCCESS_SERVER);
                *///?}
            }
            else
            {
                //? if <26.1{
                cir.setReturnValue(InteractionResult.PASS);
                //?}else{
                /*cir.setReturnValue(InteractionResult.TRY_WITH_EMPTY_HAND);// ← 第二次点击的结果
                *///?}
            }
        }
    }
    //? if >=26.3{
    /*@Override
    public boolean tryApplyToSign(@NonNull Level level, @NonNull SignBlockEntity sign, @NonNull SignTextSlot slot, @NonNull ItemStack item, @NonNull Player player)
    {
        if (sign.updateText(text -> text.withGlowingText(true), slot))
        {
            level.playSound(null, sign.getBlockPos(), SoundEvents.DYE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
            return true;
        } else return false;
    }
    *///?}
    //? if >=26.1 && <26.3{
    /*@Override
    public boolean tryApplyToSign(@NonNull Level level, @NonNull SignBlockEntity sign, boolean isFrontText, @NonNull ItemStack item, @NonNull Player player)
    {
        if (sign.updateText((text) -> text.setHasGlowingText(true), isFrontText))
        {
            level.playSound(null, sign.getBlockPos(), SoundEvents.DYE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
            return true;
        } else return false;
    }
    *///?}
    //? if <26.1{
    @Override
    public boolean tryApplyToSign(Level level, SignBlockEntity sign, boolean isFrontText, Player player)
    {
        if (sign.updateText((text) -> text.setHasGlowingText(true), isFrontText))
        {
            level.playSound(null, sign.getBlockPos(), SoundEvents.DYE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
            return true;
        } else return false;
    }
    //?}
}
