package Carpet29Addition.network.registration;

import Carpet29Addition.commands.BulkItemCounterCommands;
import Carpet29Addition.commands.ContainerCapacityCalculatorCommands;
import Carpet29Addition.network.NetworkRegistrar;

import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//? if < 26.1{
import net.minecraft.resources.ResourceLocation;
//?}else{
/*import net.minecraft.resources.Identifier;
*///?}
import net.minecraft.server.level.ServerPlayer;

import org.jspecify.annotations.NonNull;

//注册客户端给服务端传投影选区角点的网络包
//实现 NetworkRegistrar后由NetworkLoader自动扫描注册，不用再手动调用 register()
public class LitematicaSelectionArea implements NetworkRegistrar
{
    //? if < 26.1{
    private static ResourceLocation payloadId(String path)
    {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
    //?}else{
    /*private static Identifier payloadId(String path)
    {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
    *///?}

    public static final String MOD_ID ="carpet-29-addition";//引入模组名，用于下面和包名拼一起防止包名重名
    public record PosPairPayload(String action, BlockPos pos1, BlockPos pos2) implements CustomPacketPayload
    {
        //编解码规则
        public static final StreamCodec<RegistryFriendlyByteBuf, PosPairPayload> CODEC =
                StreamCodec.composite
                        (     //编码器类型            , 取的内容
                                ByteBufCodecs.STRING_UTF8, PosPairPayload::action, //需要两个角点的指令
                                BlockPos.STREAM_CODEC, PosPairPayload::pos1,
                                BlockPos.STREAM_CODEC, PosPairPayload::pos2,
                                PosPairPayload::new
                        );//注意这里坐标数量少所以可以这么写，如果坐标数量多需要用List
        //例如：
        /*
        public static final StreamCodec<RegistryFriendlyByteBuf, PosListPayload> CODEC =
            StreamCodec.composite
            (
                    ByteBufCodecs.collection(ArrayList::new, BlockPos.STREAM_CODEC),
                    PosListPayload::positions,
                    PosListPayload::new
            );
        *///记得把包名改成POS_LIST，这样看着更加简洁明
        @Override
        //发包时调用，获取传两个角点的包名和code
        public CustomPacketPayload.@NonNull Type<? extends CustomPacketPayload> type() {return POS_PAIR;}
    }

    //客户端→服务端的网络包，传投影选区的两个角点坐标，名字叫carpet-29-addition:pos_pair
    public static final CustomPacketPayload.Type<PosPairPayload> POS_PAIR
            = new CustomPacketPayload.Type<>(payloadId("pos_pair"));

    //服务端→客户端的网络包，请求客户端上报选区，名字叫carpet-29-addition:request_pos
    public static final CustomPacketPayload.Type<RequestPosPayload> REQUEST_POS
            = new CustomPacketPayload.Type<>(payloadId("request_pos"));

    //空包
    //通知客户端把坐标发过来
    public record RequestPosPayload(String action) implements CustomPacketPayload
    {
        public static final StreamCodec<RegistryFriendlyByteBuf, RequestPosPayload> CODEC =
                StreamCodec.composite
                        (
                                ByteBufCodecs.STRING_UTF8, RequestPosPayload::action,
                                RequestPosPayload::new
                        );
        @Override
        //跟上面一样，也是发包时调用，获取这个通知客户端的包的包名和code
        public CustomPacketPayload.@NonNull Type<? extends CustomPacketPayload> type() {return REQUEST_POS;}

    }

    //两个包写完就该注册了
    @Override
    public void registerPayloads()
    {
        //? if < 26.1{
        PayloadTypeRegistry.playC2S().register(POS_PAIR, PosPairPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(REQUEST_POS, RequestPosPayload.CODEC);
        //?}else{
        /*PayloadTypeRegistry.serverboundPlay().register(POS_PAIR, PosPairPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(REQUEST_POS, RequestPosPayload.CODEC);
        *///?}
    }

    //服务端接收器：客户端把投影选区的两个角点发回来后，交给指令类继续算容量
    //（计算的逻辑和指令暂存的参数都在 ContainerCapacityCalculatorCommands 里，这里只做转发）
    @Override
    public void registerServerReceivers()
    {
        ServerPlayNetworking.registerGlobalReceiver
                (
                        POS_PAIR,
                        (payload, context) ->
                        {
                            ServerPlayer player = context.player();
                            context.server().execute
                                    (() ->
                                            {
                                                switch (payload.action())
                                                {
                                                    case "ContainerCapacityCalculatorCommands":
                                                        try {ContainerCapacityCalculatorCommands.finishCapacityCalc(player, payload.pos1(), payload.pos2());}
                                                        catch (CommandSyntaxException e) {throw new RuntimeException(e);}
                                                        break;
                                                    case "BulkItemCounterCommands":
                                                        try {BulkItemCounterCommands.finishCount(player, payload.pos1(), payload.pos2());}
                                                        catch (CommandSyntaxException e) {throw new RuntimeException(e);}
                                                        break;
                                                    default:
                                                        throw new IllegalArgumentException("未知来源: " + payload.action());
                                                }
                                            }
                                    );
                        }
                );
    }
    //公开无参构造器，供 NetworkLoader 反射实例化
    public LitematicaSelectionArea(){}
}
