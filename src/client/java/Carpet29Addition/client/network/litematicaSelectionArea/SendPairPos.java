package Carpet29Addition.client.network.litematicaSelectionArea;

import Carpet29Addition.client.network.ClientNetworkRegistrar;
import Carpet29Addition.helpers.LitematicaSelectionHelper;
import Carpet29Addition.network.registration.LitematicaSelectionArea;

import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.selection.AreaSelection;
import fi.dy.masa.litematica.selection.Box;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

//注册客户端给服务端传投影选区角点的网络包
//实现 ClientNetworkRegistrar 后由 ClientNetworkLoader 自动扫描注册，不用再往 fabric.mod.json 里加 client 入口
public class SendPairPos implements ClientNetworkRegistrar
{
    private static final Logger LOGGER = LoggerFactory.getLogger("carpet-29-addition");
    @Override
    public void registerClientReceivers()
    {
        if (!LitematicaSelectionHelper.isAvailable())
        {
            //Litematica 是可选模组，没装它就读不了选区，直接不注册这个接收器
            //（本类对投影类的直接引用只在接收器被真正触发时才会解析，这里提前拦掉，避免玩家没装投影时收到包就报类缺失）
            LOGGER.warn("[carpet-29-addition] 未检测到 Litematica，跳过注册投影选区上报接收器");
            return;
        }
        ClientPlayNetworking.registerGlobalReceiver
                (
                        LitematicaSelectionArea.REQUEST_POS,
                        (payload, context)->
                        {
                            Minecraft client = context.client();
                            LocalPlayer player = context.player();
                            client.execute
                                            (
                                                    () ->
                                                    {
                                                        //这里直接抄的wikirender的代码
                                                        AreaSelection selection = DataManager.getSelectionManager().getCurrentSelection();
                                                        if (selection == null)
                                                        {
                                                            //投影无选区
                                                            player.displayClientMessage(Component.literal("当前没有选区！").withStyle(ChatFormatting.RED), false);
                                                            return;
                                                        }
                                                        Box box = selection.getSelectedSubRegionBox();
                                                        if (box == null)
                                                        {
                                                            //投影选区无效
                                                            player.displayClientMessage(Component.literal("当前选区无效！").withStyle(ChatFormatting.RED), false);
                                                            return;
                                                        }
                                                        BlockPos pos1 = box.getPos1();
                                                        BlockPos pos2 = box.getPos2();
                                                        if (pos1 == null || pos2 == null)
                                                        {
                                                            //坐标未加载
                                                            player.displayClientMessage(Component.literal("当前选区无效！").withStyle(ChatFormatting.RED), false);
                                                            return;
                                                        }
                                                        ClientPlayNetworking.send(new LitematicaSelectionArea.PosPairPayload(payload.action(), pos1, pos2));
                                                    }
                                            );
                        }
                );
    }
}
