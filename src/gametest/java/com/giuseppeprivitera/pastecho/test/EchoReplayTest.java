package com.giuseppeprivitera.pastecho.test;

import com.giuseppeprivitera.pastecho.recording.EchoState;
import com.giuseppeprivitera.pastecho.recording.RecordingManager;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Records real actions in a survival world, replays them and checks what the echo did. */
public final class EchoReplayTest implements FabricClientGameTest {
    private BlockPos base;
    private BlockPos at(int x,int y,int z){return base.offset(x,y,z);}
    private static ServerPlayer player(MinecraftServer s){return s.getPlayerList().getPlayers().getFirst();}
    private static void check(boolean ok,String what){System.out.println("PASTECHO "+(ok?"OK   ":"FAIL ")+what);if(!ok)throw new AssertionError(what);}
    private static void use(ServerPlayer p,BlockPos pos,Direction side){p.gameMode.useItemOn(p,p.level(),p.getMainHandItem(),InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(pos),side,pos,false));}
    private void build(ServerLevel l){
        for(int x=-3;x<=3;x++)for(int y=0;y<=3;y++)for(int z=1;z<=5;z++)l.setBlock(at(x,y,z),Blocks.AIR.defaultBlockState(),Block.UPDATE_ALL);
        l.setBlock(at(0,1,3),Blocks.STONE.defaultBlockState(),Block.UPDATE_ALL);
        l.setBlock(at(0,1,4),Blocks.REDSTONE_LAMP.defaultBlockState(),Block.UPDATE_ALL);
        l.setBlock(at(0,1,2),Blocks.LEVER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH),Block.UPDATE_ALL);
        l.setBlock(at(2,0,3),Blocks.DIAMOND_ORE.defaultBlockState(),Block.UPDATE_ALL);
        BlockState iron=Blocks.IRON_DOOR.defaultBlockState();l.setBlock(at(-3,0,2),iron,Block.UPDATE_ALL);iron.getBlock().setPlacedBy(l,at(-3,0,2),iron,null,ItemStack.EMPTY);
    }
    private static void give(ServerPlayer p,ItemStack... items){p.getInventory().clearContent();for(int i=0;i<items.length;i++)p.getInventory().setItem(i,items[i]);p.setItemSlot(EquipmentSlot.CHEST,new ItemStack(Items.DIAMOND_CHESTPLATE));}
    private static void hold(ServerPlayer p,int slot){p.getInventory().setSelectedSlot(slot);p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket(slot));}
    private EchoState state(TestSingleplayerContext w){return w.getServer().computeOnServer(s->RecordingManager.state(player(s)).state());}

    @Override public void runTest(ClientGameTestContext c){
        try(TestSingleplayerContext w=c.worldBuilder().create()){
            var server=w.getServer();server.runCommand("gamemode survival @a");server.runCommand("time set noon");
            server.runOnServer(s->{ServerPlayer p=player(s);base=p.blockPosition();build(p.level());p.teleportTo(base.getX()+.5,base.getY(),base.getZ()+.5);
                give(p,new ItemStack(Items.DIAMOND_BLOCK,5),new ItemStack(Items.OAK_DOOR,3),new ItemStack(Items.DIAMOND_PICKAXE));});
            c.getInput().lookAt(0,10);c.waitTicks(20);
            c.getInput().pressKey(InputConstants.KEY_R);c.waitTicks(5);check(state(w)==EchoState.RECORDING,"R starts recording");
            c.takeScreenshot("1-recording");
            server.runOnServer(s->{ServerPlayer p=player(s);hold(p,2);use(p,at(0,1,2),Direction.NORTH);use(p,at(-3,0,2),Direction.NORTH);});c.waitTicks(8);
            server.runOnServer(s->{ServerPlayer p=player(s);hold(p,0);use(p,at(-1,-1,3),Direction.UP);});c.waitTicks(8);
            server.runOnServer(s->{ServerPlayer p=player(s);hold(p,1);use(p,at(1,-1,2),Direction.UP);});c.waitTicks(8);
            server.runOnServer(s->{ServerPlayer p=player(s);hold(p,2);check(p.level().getBlockState(at(1,1,2)).is(Blocks.OAK_DOOR),"player placed a whole door");p.gameMode.destroyBlock(at(2,0,3));});c.waitTicks(8);
            c.getInput().pressKey(InputConstants.KEY_R);c.waitTicks(5);check(state(w)==EchoState.READY,"R stops recording");
            c.takeScreenshot("2-ready");

            server.runOnServer(s->{ServerPlayer p=player(s);build(p.level());p.level().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,p.getBoundingBox().inflate(12)).forEach(e->e.discard());
                give(p,new ItemStack(Items.DIAMOND_BLOCK,5),new ItemStack(Items.OAK_DOOR,3));p.teleportTo(base.getX()+3.5,base.getY(),base.getZ()-2.5);});
            c.getInput().lookAt(40,15);c.waitTicks(10);
            c.getInput().pressKey(InputConstants.KEY_V);c.waitTicks(16);check(state(w)==EchoState.REPLAYING,"V replays");
            for(int i=0;i<4;i++){c.takeScreenshot("3-replay-"+i);c.waitTicks(5);}
            c.waitTicks(40);check(state(w)==EchoState.COOLDOWN,"cooldown after the replay");c.takeScreenshot("4-cooldown");
            server.runOnServer(s->{ServerPlayer p=player(s);ServerLevel l=p.level();
                check(l.getBlockState(at(0,1,2)).getValue(BlockStateProperties.POWERED),"echo pulled the lever");
                check(l.getBlockState(at(0,1,4)).getValue(BlockStateProperties.LIT),"lamp behind the lever's block is lit");
                check(!l.getBlockState(at(-3,0,2)).getValue(BlockStateProperties.OPEN),"iron door stays closed");
                check(l.getBlockState(at(-1,0,3)).is(Blocks.DIAMOND_BLOCK),"echo placed the diamond block");
                check(l.getBlockState(at(1,0,2)).is(Blocks.OAK_DOOR)&&l.getBlockState(at(1,1,2)).is(Blocks.OAK_DOOR),"echo placed both door halves");
                check(p.getInventory().countItem(Items.DIAMOND_BLOCK)==4&&p.getInventory().countItem(Items.OAK_DOOR)==2,"placed items were taken from the owner");
                check(l.getBlockState(at(2,0,3)).isAir(),"echo mined the ore");
                int drops=l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,p.getBoundingBox().inflate(12)).stream().filter(e->e.getItem().is(Items.DIAMOND)).mapToInt(e->e.getItem().getCount()).sum()+p.getInventory().countItem(Items.DIAMOND);
                check(drops==1,"ore dropped one diamond");});

            c.getInput().pressKey(InputConstants.KEY_V);c.waitTicks(4);check(state(w)==EchoState.COOLDOWN,"V is refused during the cooldown");c.takeScreenshot("5-refused");
            server.runOnServer(s->{ServerPlayer p=player(s);build(p.level());give(p);RecordingManager.resetCooldown(p);});c.waitTicks(3);
            c.getInput().pressKey(InputConstants.KEY_V);c.waitTicks(70);
            server.runOnServer(s->{ServerLevel l=player(s).level();
                check(l.getBlockState(at(-1,0,3)).isAir()&&l.getBlockState(at(1,0,2)).isAir(),"nothing is placed without the items");
                check(l.getBlockState(at(0,1,2)).getValue(BlockStateProperties.POWERED),"the rest of the replay still works");});
        }
        System.out.println("PASTECHO ALL PASSED");
    }
}
