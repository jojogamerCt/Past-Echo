package com.giuseppeprivitera.pastecho.client;

import com.giuseppeprivitera.pastecho.echo.EchoEntity;
import com.giuseppeprivitera.pastecho.config.ConfigManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;

public final class EchoEntityRenderer extends LivingEntityRenderer<EchoEntity,AvatarRenderState,PlayerModel> {
    public EchoEntityRenderer(EntityRendererProvider.Context context){super(context,new PlayerModel(context.bakeLayer(ModelLayers.PLAYER),false),0.0f);this.shadowStrength=0;this.shadowRadius=0;}
    @Override public AvatarRenderState createRenderState(){return new AvatarRenderState();}
    @Override public void extractRenderState(EchoEntity entity,AvatarRenderState state,float partialTick){
        super.extractRenderState(entity,state,partialTick);PlayerSkin skin=DefaultPlayerSkin.get(entity.ownerId());
        var connection=Minecraft.getInstance().getConnection();if(connection!=null&&connection.getPlayerInfo(entity.ownerId())!=null)skin=connection.getPlayerInfo(entity.ownerId()).getSkin();
        state.skin=skin;state.showHat=state.showJacket=state.showLeftPants=state.showRightPants=state.showLeftSleeve=state.showRightSleeve=true;state.isCrouching=entity.isCrouching();state.isVisuallySwimming=entity.isVisuallySwimming();state.isFallFlying=entity.isFallFlying();
    }
    @Override public Identifier getTextureLocation(AvatarRenderState state){return state.skin==null?DefaultPlayerSkin.getDefaultTexture():state.skin.body().texturePath();}
    @Override protected int getModelTint(AvatarRenderState state){int alpha=Math.round(ConfigManager.get().echoOpacity*255.0f);return (alpha<<24)|0xA8E8EA;}
    @Override protected RenderType getRenderType(AvatarRenderState state,boolean bodyVisible,boolean translucent,boolean glowing){return RenderTypes.entityTranslucent(getTextureLocation(state));}
    @Override protected boolean shouldShowName(EchoEntity entity,double distance){return entity.isCustomNameVisible();}
}
