package Carpet29Addition.commands.validators;

//? if >=26.4{
/*import carpet.utils.CommandHelper;
*///?}else{
//? if >= 26.1{
/*import net.minecraft.server.permissions.Permissions;
*///?}
//?}
import net.minecraft.commands.CommandSourceStack;

import net.minecraft.server.level.ServerPlayer;


import java.util.function.BooleanSupplier;
import java.util.function.Predicate;

public class Requires
{
    //单boolean规则+权限判断
    public static Predicate<CommandSourceStack> booleanRulesAndOps(BooleanSupplier rule)
    {
        //? if >= 26.4{
        /*return CommandHelper.andRequirements
                (
                        CommandHelper.requireCondition(rule),
                        CommandHelper.commandPermission(() -> "ops")
                );
        *///?}else{
        return c -> rule.getAsBoolean() && hasOpsPermission(c);
        //?}

    }
    //双boolean规则+权限判断
    public static Predicate<CommandSourceStack> booleanRulesAndOps(BooleanSupplier rule1, BooleanSupplier rule2)
    {
        //? if >= 26.4{
        /*return CommandHelper.andRequirements(CommandHelper.requireCondition(rule1),CommandHelper.andRequirements(CommandHelper.requireCondition(rule2), CommandHelper.commandPermission(() -> "ops")));
        *///?}else{
        return c -> rule1.getAsBoolean() && rule2.getAsBoolean() && hasOpsPermission(c);
        //?}
    }
    //单boolean规则
    public static Predicate<CommandSourceStack> booleanRules(BooleanSupplier rule)
    {
        //? if >= 26.4{
        /*return CommandHelper.requireCondition(rule);
        *///?}else{
        return c -> rule.getAsBoolean();
        //?}
    }
    //双boolean规则
    public static Predicate<CommandSourceStack> booleanRules(BooleanSupplier rule1, BooleanSupplier rule2)
    {
        //? if >= 26.4{
        /*return CommandHelper.andRequirements
                (
                        CommandHelper.requireCondition(rule1),
                        CommandHelper.requireCondition(rule2)
                );
        *///?}else{
        return c -> rule1.getAsBoolean() && rule2.getAsBoolean();
        //?}
    }
    //纯权限>=2（无规则），用于子节点
    public static Predicate<CommandSourceStack> ops()
    {
        //? if >= 26.4{
        /*return CommandHelper.commandPermission(() -> "ops");
        *///?}else{
        return Requires::hasOpsPermission;
        //?}
    }
    /**
     * 创造模式判断（执行体用）：玩家需创造模式，命令方块/控制台等非玩家来源放行。
     * 对应原 canUse 里 player.isCreative() 的部分。权限已在 requires 里检查过，这里只补创造模式。
     */
    public static boolean checkCreative(CommandSourceStack source)
    {
        ServerPlayer player = source.getPlayer();
        return player == null || player.isCreative();
    }
    /**
     * 创造模式判断（执行体用）：必须是玩家且为创造模式。
     * 对应原 opCanUse 里 player != null && player.isCreative() 的部分。
     */
    public static boolean requireCreativePlayer(CommandSourceStack source)
    {
        ServerPlayer player = source.getPlayer();
        return player != null && player.isCreative();
    }

    //权限等级 2（gamemaster / op）判断：1.21.x 使用 hasPermission(int)，26.x 使用权限注册表
    private static boolean hasOpsPermission(CommandSourceStack source)
    {
        //? if < 26.1{
        return source.hasPermission(2);
        //?}else{
        /*return source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
        *///?}
    }
}
