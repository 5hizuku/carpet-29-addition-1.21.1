package Carpet29Addition.commands;
/*
import carpet.commands.CounterCommand;//不需要mixin也能实现
import org.spongepowered.asm.mixin.Mixin;
*/
import carpet.helpers.HopperCounter;
import carpet.utils.Messenger;

import Carpet29Addition.commands.validators.Requires;
import Carpet29Addition.helpers.DyeColors;
import Carpet29Addition.utils.CommandRegistrar;
import Carpet29Addition.utils.rules.HopperCounterBoxLoaderInterface;

import com.mojang.brigadier.CommandDispatcher;
//? if < 26.4{
import static com.mojang.brigadier.arguments.IntegerArgumentType.integer;
import static com.mojang.brigadier.arguments.IntegerArgumentType.getInteger;
//?}else{
/*import static net.minecraft.commands.arguments.IntegerArgument.integer;
import static net.minecraft.commands.arguments.IntegerArgument.getInteger;
*///?}
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static Carpet29Addition.RegistrationRules.hopperCounterCalculateBoxLoader;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;
//? if < 26.4{
import static net.minecraft.commands.SharedSuggestionProvider.suggest;
 //?}else{
/*import static net.minecraft.commands.suggestions.SuggestLiteralString.suggestLiteral;
*///?}

/*
让每种物品的后面多一个打包机数量和打包机倍数，即“<数量>个<倍速>倍打包机”
要获取物品的效率，然后得到打包机的效率，这是还没指定打包机的倍速
就要注册三个指令
        /counter <打包机倍速>
        /counter <color> <打包机倍速>
        /counter <color> realtime <打包机倍速>      //这个感觉不需要
保留不输入打包机倍速的情况，让计数器输出原本的样式
也就是不需要修改没有输入倍速时的输出样式，不修改原本的方法
仅添加新的指令，这里不知道是否一定要混入/counter的注册指令，还是说我可以自己再注册/counter……
感觉可以自己再注册，会自动合并
*/
//Mixin(CounterCommand.class)  不用mixin也可以实现
public class HopperCounterCalculateBoxLoaderCommands implements CommandRegistrar
{
    public void register(CommandDispatcher<CommandSourceStack> dispatcher)// 注册上面提到的指令
    {
        LiteralArgumentBuilder<CommandSourceStack> counterCommand = literal("counter");
        //    /counter <打包机倍速>限制范围为最小值为1的正整数
        counterCommand.then
                (
                        argument("box_loader_rate", integer(1))
                                // 需要规则和漏斗计数器启用（默认关闭）
                                .requires(Requires.booleanRulesAndOps(() -> hopperCounterCalculateBoxLoader))
                                .suggests(
                                        //? if < 26.4{
                                        (ctx, suggestionsBuilder)
                                        -> suggest(Arrays.stream(new String[]{"12","6"}), suggestionsBuilder)//打包机倍速建议值
                                       //?}else{
                                        /*suggestLiteral("12","6")
                                *///?}
                )
                                .executes(c ->
                                        addBoxLoaderAmount(c.getSource(), null, getInteger(c, "box_loader_rate"))
                                         )
                );
        //    /counter 羊毛颜色 <打包机倍速>
        for (DyeColor dyeColor : DyeColor.values())
        {
            counterCommand.then
                    (
                            //颜色名统一小写（DyeColor#toString 会得到大写 RED，和 /counterBox red 对不上）
                            literal(DyeColors.commandName(dyeColor))
                                    .then
                                    (
                                            argument("box_loader_rate", integer(1))
                                                    .requires(Requires.booleanRulesAndOps(() -> hopperCounterCalculateBoxLoader))// 需要规则和漏斗计数器启用（默认关闭）
                                                    .suggests(
                                                            //? if < 26.4{
                                                            (ctx, suggestionsBuilder)
                                                            -> suggest(Arrays.stream(new String[]{"12","6"}), suggestionsBuilder)
                                                            //?}else{
                                                            /*suggestLiteral("12","6")
                                                            *///?}
                                                    )
                                                    .executes(c ->
                                                            addBoxLoaderAmount(c.getSource(), dyeColor, getInteger(c, "box_loader_rate"))
                                                    )
                                    )
                    );
        }
        dispatcher.register(counterCommand);
    }

    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context){}

    @SuppressWarnings("SameReturnValue")
    private static int addBoxLoaderAmount(CommandSourceStack sourceStack, DyeColor color, int box_Loader_Rate)
    {
        if (color != null)
        {
            send(sourceStack, HopperCounter.getCounter(color), box_Loader_Rate);
            return 1;
        }
        List<Component> messages = new ArrayList<>();
        for (DyeColor dyeColor : DyeColor.values())
        {
            List<Component> temp = ((HopperCounterBoxLoaderInterface) HopperCounter.getCounter(dyeColor))
                    .Carpet29Addition$formatWithBoxLoader(sourceStack.getServer(), false, box_Loader_Rate);
            if (temp.size() > 1)
            {
                if (!messages.isEmpty())
                {
                    messages.add(Messenger.s(""));
                }
                messages.addAll(temp);
            }
        }
        if (messages.isEmpty())
        {
            messages.add(Messenger.s("No items have been counted yet."));
        }
        for (Component message : messages)
        {
            sourceStack.sendSuccess(() -> message, false);
        }
        return 1;
    }

    private static void send(CommandSourceStack sourceStack, HopperCounter counter, int box_Loader_Rate)
    {
        for (Component message : ((HopperCounterBoxLoaderInterface) counter)
                .Carpet29Addition$formatWithBoxLoader(sourceStack.getServer(), false, box_Loader_Rate))
        {
            sourceStack.sendSuccess(() -> message, false);
        }
    }
}