package com.giuseppeprivitera.pastecho.client;

import com.giuseppeprivitera.pastecho.config.ConfigManager;
import com.giuseppeprivitera.pastecho.echo.EchoEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;

public final class EchoEntityRenderer extends LivingEntityRenderer<EchoEntity,EchoEntityRenderer.State,HumanoidModel<EchoEntityRenderer.State>> {
    /** Must not be an AvatarRenderState: the game sends those to the normal player renderer, which draws no ghost. */
    public static final class State extends HumanoidRenderState { PlayerSkin skin; }

    private final HumanoidModel<State> wide,slim;
    public EchoEntityRenderer(EntityRendererProvider.Context context){
        super(context,new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)),0.0f);
        wide=model;slim=new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_SLIM));
        addLayer(new HumanoidArmorLayer<>(this,ArmorModelSet.bake(ModelLayers.PLAYER_ARMOR,context.getModelSet(),HumanoidModel::new),context.getEquipmentRenderer()));
        addLayer(new ItemInHandLayer<>(this));
    }
    @Override public State createRenderState(){return new State();}
    @Override public void extractRenderState(EchoEntity entity,State state,float partialTick){
        super.extractRenderState(entity,state,partialTick);
        HumanoidMobRenderer.extractHumanoidRenderState(entity,state,partialTick,itemModelResolver);
        state.rightArmPose=armPose(entity,state.mainArm==HumanoidArm.RIGHT);state.leftArmPose=armPose(entity,state.mainArm!=HumanoidArm.RIGHT);
        var connection=Minecraft.getInstance().getConnection();var info=connection==null?null:connection.getPlayerInfo(entity.ownerId());
        state.skin=info==null?DefaultPlayerSkin.get(entity.ownerId()):info.getSkin();
    }
    private static HumanoidModel.ArmPose armPose(EchoEntity entity,boolean mainHand){return (mainHand?entity.getMainHandItem():entity.getOffhandItem()).isEmpty()?HumanoidModel.ArmPose.EMPTY:HumanoidModel.ArmPose.ITEM;}
    @Override public void submit(State state,PoseStack pose,SubmitNodeCollector collector,CameraRenderState camera){
        model=state.skin.model()==PlayerModelType.SLIM?slim:wide;super.submit(state,pose,collector,camera);
    }
    @Override public Identifier getTextureLocation(State state){return state.skin.body().texturePath();}
    @Override protected int getModelTint(State state){int alpha=Math.round(ConfigManager.get().echoOpacity*255.0f);return (alpha<<24)|0xA8E8EA;}
    @Override protected RenderType getRenderType(State state,boolean bodyVisible,boolean translucent,boolean glowing){return RenderTypes.entityTranslucent(getTextureLocation(state));}
    @Override protected boolean shouldShowName(EchoEntity entity,double distance){return entity.isCustomNameVisible();}
}
