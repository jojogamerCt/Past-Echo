package com.giuseppeprivitera.pastecho.echo;

import com.giuseppeprivitera.pastecho.PastEcho;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;

public final class PastEchoEntities {
    private static final ResourceKey<EntityType<?>> KEY=ResourceKey.create(Registries.ENTITY_TYPE,PastEcho.id("echo"));
    public static final EntityType<EchoEntity> ECHO=Registry.register(BuiltInRegistries.ENTITY_TYPE,KEY,
            EntityType.Builder.of(EchoEntity::new,MobCategory.MISC).sized(.6f,1.8f).clientTrackingRange(10).updateInterval(1).fireImmune().noLootTable().noSave().noSummon().build(KEY));
    private PastEchoEntities(){}
    public static void initialize(){FabricDefaultAttributeRegistry.register(ECHO,LivingEntity.createLivingAttributes());}
}
