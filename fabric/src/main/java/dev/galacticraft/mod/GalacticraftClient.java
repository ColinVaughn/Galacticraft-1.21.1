/*
 * Copyright (c) 2019-2026 Team Galacticraft
 * Copyright (c) 2026 Colin Vaughn
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package dev.galacticraft.mod;

import dev.galacticraft.api.client.tabs.InventoryTabRegistry;
import dev.galacticraft.api.component.GCDataComponents;
import dev.galacticraft.api.fluid.FluidData;
import dev.galacticraft.api.gas.Gases;
import dev.galacticraft.mod.client.ClientCapeLoginSync;
import dev.galacticraft.mod.client.spacerace.TeamFlagClient;
import dev.galacticraft.mod.client.GCKeyBinds;
import dev.galacticraft.mod.client.gui.screen.ingame.*;
import dev.galacticraft.mod.client.model.GCModelLoader;
import dev.galacticraft.mod.client.model.GCRenderTypes;
import dev.galacticraft.mod.client.model.types.UnbakedObjModel;
import dev.galacticraft.mod.client.particle.*;
import dev.galacticraft.mod.client.render.block.entity.GCBlockEntityRenderer;
import dev.galacticraft.mod.client.render.dimension.GCDimensionEffects;
import dev.galacticraft.mod.client.render.entity.*;
import dev.galacticraft.mod.client.render.entity.feature.OxygenMaskRenderLayer;
import dev.galacticraft.mod.client.render.entity.feature.ParachuteRenderLayer;
import dev.galacticraft.mod.client.render.entity.feature.OxygenTanksRenderLayer;
import dev.galacticraft.mod.client.render.entity.feature.ParrotOxygenGearRenderLayer;
import dev.galacticraft.mod.client.render.entity.feature.PetOxygenMaskRenderLayer;
import dev.galacticraft.mod.client.render.entity.feature.PetOxygenTanksRenderLayer;
import dev.galacticraft.mod.client.render.entity.feature.spacegear.FittedSpaceGearLayer;
import dev.galacticraft.mod.client.render.entity.feature.spacegear.SpaceGearRenderState;
import dev.galacticraft.mod.client.render.entity.model.GCEntityModelLayer;
import dev.galacticraft.mod.client.render.entity.rocket.RocketEntityRenderer;
import dev.galacticraft.mod.client.render.item.AstroMinerItemRenderer;
import dev.galacticraft.mod.client.render.item.BuggyItemRenderer;
import dev.galacticraft.mod.client.render.item.CargoRocketItemRenderer;
import dev.galacticraft.mod.client.render.item.FlagItemRenderer;
import dev.galacticraft.mod.client.render.item.RocketItemRenderer;
import dev.galacticraft.mod.client.render.rocket.GalacticraftRocketPartRenderers;
import dev.galacticraft.mod.client.resources.GCResourceReloadListener;
import dev.galacticraft.mod.client.resources.RocketTextureManager;
import dev.galacticraft.mod.client.util.ColorUtil;
import dev.galacticraft.mod.content.*;
import dev.galacticraft.mod.content.block.environment.FallenMeteorBlock;
import dev.galacticraft.mod.content.entity.vehicle.RocketEntity;
import dev.galacticraft.mod.content.item.FluidCanisterItem;
import dev.galacticraft.mod.content.item.GCItems;
import dev.galacticraft.mod.content.item.RocketModuleItem;
import dev.galacticraft.mod.compat.astrocraft.AstrocraftCompat;
import dev.galacticraft.mod.events.ClientEventHandler;
import dev.galacticraft.mod.misc.cape.CapeRegistry;
import dev.galacticraft.mod.misc.cape.CapesClientRole;
import dev.galacticraft.mod.misc.cape.CapesLoader;
import dev.galacticraft.mod.client.network.GCClientPacketReceiver;
import dev.galacticraft.mod.network.c2s.OpenGcInventoryPayload;
import dev.galacticraft.mod.network.c2s.OpenRocketPayload;
import dev.galacticraft.mod.particle.GCParticleTypes;
import dev.galacticraft.mod.screen.GCMenuTypes;
import dev.galacticraft.mod.screen.GasProcessingMenu;
import dev.galacticraft.mod.content.block.entity.machine.GasLiquefierBlockEntity;
import dev.galacticraft.mod.content.block.entity.machine.MethaneSynthesizerBlockEntity;
import dev.galacticraft.mod.screen.GCPlayerInventoryMenu;
import dev.galacticraft.mod.screen.RocketMenu;
import dev.galacticraft.mod.util.TextureUtils;
import dev.architectury.registry.menu.MenuRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import dev.architectury.networking.NetworkManager;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandler;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler;
import net.fabricmc.fabric.api.client.rendering.v1.*;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.particle.SplashParticle;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.server.packs.PackType;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.Fluids;

import java.util.HashMap;
import java.util.Map;

import static dev.galacticraft.api.component.GCDataComponents.FLUID_DATA;

@Environment(EnvType.CLIENT)
public class GalacticraftClient implements ClientModInitializer {

    private boolean colorsInitialized = false;
    private static final Map<FluidVariant, Integer> FLUID_CANISTER_COLOR_CACHE = new HashMap<>();

    @Override
    public void onInitializeClient() {
        long startInitTime = System.currentTimeMillis();
        Constant.LOGGER.info("Starting client initialization.");
        AstrocraftCompat.initialize();
        GCClientPacketReceiver.register();
        ClientEventHandler.init();
        ClientCapeLoginSync.init();
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> TeamFlagClient.onJoin());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> TeamFlagClient.onLeave());
        CapesClientRole.ensureLoadedAsync();
        CapeRegistry.bootstrap();
        CapesLoader.loadAsync();

        MenuRegistry.registerScreenFactory(GCMenuTypes.BASIC_SOLAR_PANEL, BasicSolarPanelScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.ADVANCED_SOLAR_PANEL, AdvancedSolarPanelScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.COAL_GENERATOR, CoalGeneratorScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.SHORT_RANGE_TELEPAD, ShortRangeTelepadScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.GEOTHERMAL_GENERATOR, GeothermalGeneratorScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.CIRCUIT_FABRICATOR, CircuitFabricatorScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.REFINERY, RefineryScreen::new);
        MenuRegistry.<GasProcessingMenu<GasLiquefierBlockEntity>, GasProcessingScreen<GasLiquefierBlockEntity>>registerScreenFactory(GCMenuTypes.GAS_LIQUEFIER, (menu, inventory, title) -> new GasProcessingScreen<>(menu, inventory, title));
        MenuRegistry.<GasProcessingMenu<MethaneSynthesizerBlockEntity>, GasProcessingScreen<MethaneSynthesizerBlockEntity>>registerScreenFactory(GCMenuTypes.METHANE_SYNTHESIZER, (menu, inventory, title) -> new GasProcessingScreen<>(menu, inventory, title));
        MenuRegistry.<GasProcessingMenu<dev.galacticraft.mod.content.block.entity.machine.WaterElectrolyzerBlockEntity>, GasProcessingScreen<dev.galacticraft.mod.content.block.entity.machine.WaterElectrolyzerBlockEntity>>registerScreenFactory(GCMenuTypes.WATER_ELECTROLYZER, (menu, inventory, title) -> new GasProcessingScreen<>(menu, inventory, title));
        MenuRegistry.registerScreenFactory(GCMenuTypes.WATER_PUMP, dev.galacticraft.mod.client.gui.screen.ingame.WaterPumpScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.MOISTURE_CONDENSER, dev.galacticraft.mod.client.gui.screen.ingame.MoistureCondenserScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.ELECTRIC_FURNACE, ElectricFurnaceScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.ELECTRIC_ARC_FURNACE, ElectricArcFurnaceScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.COMPRESSOR, CompressorScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.ELECTRIC_COMPRESSOR, ElectricCompressorScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.ENERGY_STORAGE_MODULE, EnergyStorageModuleScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.ENERGY_STORAGE_CLUSTER, EnergyStorageClusterScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.OXYGEN_COLLECTOR, OxygenCollectorScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.ATMOSPHERIC_COLLECTOR, dev.galacticraft.mod.client.gui.screen.ingame.jupiter.AtmosphericCollectorScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.CONDENSATE_SEPARATOR, dev.galacticraft.mod.client.gui.screen.ingame.jupiter.CondensateSeparatorScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.VEHICLE_DOCK, dev.galacticraft.mod.client.gui.screen.ingame.jupiter.VehicleDockScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.SURVEY_BEACON, dev.galacticraft.mod.client.gui.screen.ingame.jupiter.SurveyBeaconScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.STORM_CAPACITOR, dev.galacticraft.mod.client.gui.screen.ingame.jupiter.StormCapacitorScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.LIGHTNING_GROUNDER, dev.galacticraft.mod.client.gui.screen.ingame.jupiter.LightningGrounderScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.PRESSURE_STABILIZER, dev.galacticraft.mod.client.gui.screen.ingame.jupiter.PressureStabilizerScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.STORMHEART_PEDESTAL, dev.galacticraft.mod.client.gui.screen.ingame.jupiter.StormheartPedestalScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.OXYGEN_COMPRESSOR, OxygenCompressorScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.FOOD_CANNER, FoodCannerScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.PLAYER_INV_GC, GCPlayerInventoryScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.PET_INV_GC, GCPetInventoryScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.SLIMELING, SlimelingInventoryScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.OXYGEN_BUBBLE_DISTRIBUTOR, OxygenBubbleDistributorScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.TERRAFORMER, TerraformerScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.OXYGEN_STORAGE_MODULE, OxygenStorageModuleScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.OXYGEN_SEALER, OxygenSealerScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.FUEL_LOADER, FuelLoaderScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.CARGO_LOADER, CargoLoaderScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.LAUNCH_CONTROLLER, LaunchControllerScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.CARGO_UNLOADER, CargoUnloaderScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.FLUID_TANK, FluidTankScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.PAINTER, PainterScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.DECONSTRUCTOR, DeconstructorScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.AIRLOCK_CONTROLLER_MENU, AirlockControllerScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.ROCKET_WORKBENCH, RocketWorkbenchScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.ROCKET_PAINT, RocketPaintScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.ROCKET, RocketInventoryScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.BUGGY, BuggyScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.LAUNCH_PAD, LaunchPadScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.PARACHEST, ParachestScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.VEHICLE_INVENTORY, VehicleInventoryScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.ASTRO_MINER_BASE, AstroMinerBaseScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.RADAR, RadarScreen::new);
        MenuRegistry.registerScreenFactory(GCMenuTypes.CANNON, CannonScreen::new);

        EntityRendererRegistry.register(GCEntityTypes.MOON_VILLAGER, MoonVillagerRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.EVOLVED_ZOMBIE, EvolvedZombieEntityRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.EVOLVED_CREEPER, EvolvedCreeperEntityRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.EVOLVED_SKELETON, EvolvedSkeletonEntityRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.EVOLVED_SPIDER, EvolvedSpiderEntityRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.EVOLVED_ENDERMAN, EvolvedEndermanEntityRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.EVOLVED_WITCH, EvolvedWitchEntityRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.EVOLVED_EVOKER, EvolvedEvokerEntityRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.EVOLVED_PILLAGER, EvolvedPillagerEntityRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.EVOLVED_VINDICATOR, EvolvedVindicatorEntityRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.LUNAR_BURROWER, LunarBurrowerRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.BURROWER_BODY, BurrowerBodyRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.GAZER, GazerEntityRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.RUMBLER, RumblerEntityRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.COMET_CUBE, CometCubeEntityRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.OLI_GRUB, OliGrubEntityRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.GREY, GreyEntityRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.ARCH_GREY, GreyEntityRenderer::arch);
        EntityRendererRegistry.register(GCEntityTypes.FALLING_METEOR, FallingMeteorRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.LAVA_BOMB, dev.galacticraft.mod.client.render.entity.LavaBombRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.BUBBLE, BubbleEntityRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.ROCKET, RocketEntityRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.LANDER, LanderEntityRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.LANDING_BALLOONS, dev.galacticraft.mod.client.render.entity.AutomaticLanderRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.ENTRY_POD, dev.galacticraft.mod.client.render.entity.AutomaticLanderRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.VENUS_ENTRY_POD, dev.galacticraft.mod.client.render.entity.AutomaticLanderRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.BUGGY, BuggyRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.CLOUD_DIVER, dev.galacticraft.mod.client.render.entity.CloudDiverRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.DUSK_SKITTER, context -> new dev.galacticraft.mod.client.render.entity.MercuryCreatureRenderer<>(context, "dusk_skitter", 1.0F, 0.5F));
        EntityRendererRegistry.register(GCEntityTypes.MAGMA_EEL, context -> new dev.galacticraft.mod.client.render.entity.MercuryCreatureRenderer<>(context, "magma_eel", 1.0F, 0.0F));
        EntityRendererRegistry.register(GCEntityTypes.CALORIS_SENTINEL, context -> new dev.galacticraft.mod.client.render.entity.MercuryCreatureRenderer<>(context, "caloris_sentinel", 1.0F, 1.4F));
        EntityRendererRegistry.register(GCEntityTypes.CLOUD_RAY, context -> new dev.galacticraft.mod.client.render.entity.JupiterCreatureRenderer<>(context, "cloud_ray", "idle", 1.0F, 0.0F, 0.8F));
        EntityRendererRegistry.register(GCEntityTypes.STATIC_JELLY, context -> new dev.galacticraft.mod.client.render.entity.JupiterCreatureRenderer<>(context, "static_jelly", "idle", 1.0F, 0.45F, 0.4F));
        EntityRendererRegistry.register(GCEntityTypes.SALVAGE_DRONE, context -> new dev.galacticraft.mod.client.render.entity.JupiterCreatureRenderer<>(context, "salvage_drone", "idle", 1.0F, 0.0F, 0.4F));
        EntityRendererRegistry.register(GCEntityTypes.CURIOSITY_ROVER, dev.galacticraft.mod.client.render.entity.CuriosityRoverRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.SLIMELING, SlimelingRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.SLUDGELING, SludgelingRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.STORMHEART_LEVIATHAN, context -> new dev.galacticraft.mod.client.render.entity.JupiterCreatureRenderer<>(context, "stormheart_leviathan", "swim", 2.0F, 0.0F, 2.5F));
        EntityRendererRegistry.register(GCEntityTypes.ASTRO_MINER, AstroMinerRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.CARGO_ROCKET, CargoRocketRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.PARACHEST, ParachestRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.THROWABLE_METEOR_CHUNK, ThrownItemRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.SKELETON_BOSS, EvolvedSkeletonBossRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.CREEPER_BOSS, CreeperBossRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.SPIDER_BOSS, SpiderBossRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.SPIDER_VENOM, SpiderVenomRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.SPIDER_EGG, SpiderEggRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.SPIDERLING, SpiderlingRenderer::new);

        GCBlockEntityRenderer.register();
        GCEntityModelLayer.register();
        registerFeatureRenderers();
        if (net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("geckolib")) {
            // Before any renderer is built: GeckoLib collects layers as each one is constructed.
            dev.galacticraft.mod.compat.geckolib.GeckoLibFabricCompat.register();
        }
        GalacticraftRocketPartRenderers.register();
        GCKeyBinds.register();



        BlockRenderLayerMap.INSTANCE.putBlock(GCBlocks.TIN_LADDER, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.translucent(), GCBlocks.RED_SLIMELING_EGG, GCBlocks.BLUE_SLIMELING_EGG, GCBlocks.YELLOW_SLIMELING_EGG);
        BlockRenderLayerMap.INSTANCE.putBlock(GCBlocks.WALKWAY, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(GCBlocks.WIRE_WALKWAY, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(GCBlocks.HEAVY_WIRE_WALKWAY, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(GCBlocks.FLUID_PIPE_WALKWAY, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(GCBlocks.IRON_GRATING, RenderType.cutout());
        for (var block : java.util.List.of(dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.PRESSURE_GLASS, dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.AEROSTAT_GRATING, dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.HYDROSULFIDE_CRYSTAL_CLUSTER, dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.CHARGED_CONDENSATE_CLUSTER)) BlockRenderLayerMap.INSTANCE.putBlock(block, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(GCBlocks.GLOWSTONE_TORCH, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(GCBlocks.GLOWSTONE_WALL_TORCH, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(GCBlocks.UNLIT_TORCH, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(GCBlocks.UNLIT_WALL_TORCH, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(GCBlocks.UNLIT_SOUL_TORCH, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(GCBlocks.UNLIT_SOUL_WALL_TORCH, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(GCBlocks.GLOWSTONE_LANTERN, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(GCBlocks.UNLIT_LANTERN, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(GCBlocks.UNLIT_SOUL_LANTERN, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(GCBlocks.CAVERNOUS_VINES, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(GCBlocks.CAVERNOUS_VINES_PLANT, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(GCBlocks.OLIVINE_CLUSTER, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(GCBlocks.MERCURY_CRYSTAL_CLUSTER, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(GCBlocks.MOON_CHEESE_LEAVES, RenderType.cutoutMipped());
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.translucent(), GCBlocks.VACUUM_GLASS, GCBlocks.CLEAR_VACUUM_GLASS, GCBlocks.STRONG_VACUUM_GLASS);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.translucent(), GCBlocks.CRYOGENIC_CHAMBER, GCBlocks.CRYOGENIC_CHAMBER_PART, GCBlocks.PLAYER_TRANSPORT_TUBE);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.translucent(), GCBlocks.OLIVINE_GLASS, GCBlocks.OLIVINE_GLASS_PANE, GCBlocks.MOON_GLASS, GCBlocks.MOON_GLASS_PANE);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), GCBlocks.MOON_WEED, GCBlocks.MOON_SHRUBS, GCBlocks.MOON_TANGLE);

        for (Block pipe : GCBlocks.GLASS_FLUID_PIPES.values()) {
            BlockRenderLayerMap.INSTANCE.putBlock(pipe, RenderType.translucent());
        }
        BlockRenderLayerMap.INSTANCE.putBlock(GCBlocks.GLASS_FLUID_PIPE, RenderType.cutout());

        ParticleFactoryRegistry.getInstance().register(GCParticleTypes.DRIPPING_CRUDE_OIL, DrippingCrudeOilProvider::new);
        ParticleFactoryRegistry.getInstance().register(GCParticleTypes.FALLING_CRUDE_OIL, FallingCrudeOilProvider::new);
        ParticleFactoryRegistry.getInstance().register(GCParticleTypes.DRIPPING_FUEL, DrippingFuelProvider::new);
        ParticleFactoryRegistry.getInstance().register(GCParticleTypes.FALLING_FUEL, FallingFuelProvider::new);
        ParticleFactoryRegistry.getInstance().register(GCParticleTypes.DRIPPING_SULFURIC_ACID, DrippingSulfuricAcidProvider::new);
        ParticleFactoryRegistry.getInstance().register(GCParticleTypes.FALLING_SULFURIC_ACID, FallingSulfuricAcidProvider::new);
        ParticleFactoryRegistry.getInstance().register(GCParticleTypes.CRYOGENIC_PARTICLE, CryoFreezeParticle.Provider::new);
        ParticleFactoryRegistry.getInstance().register(GCParticleTypes.OXYGEN, OxygenParticle.Provider::new);
        ParticleFactoryRegistry.getInstance().register(GCParticleTypes.LANDER_FLAME_PARTICLE, LanderParticle.Provider::new);
        ParticleFactoryRegistry.getInstance().register(GCParticleTypes.SPARK_PARTICLE, SparksParticle.Provider::new);
        ParticleFactoryRegistry.getInstance().register(GCParticleTypes.LAUNCH_SMOKE_PARTICLE, LaunchSmokeParticle.Provider::new);
        ParticleFactoryRegistry.getInstance().register(GCParticleTypes.LAUNCH_FLAME, LaunchFlameParticle.Provider::new);
        ParticleFactoryRegistry.getInstance().register(GCParticleTypes.LAUNCH_FLAME_LAUNCHED, LaunchFlameParticle.LaunchedProvider::new);
        ParticleFactoryRegistry.getInstance().register(GCParticleTypes.ACID_VAPOR_PARTICLE, AcidVaporParticle.Provider::new);
        ParticleFactoryRegistry.getInstance().register(GCParticleTypes.ACID_EXHAUST, AcidExhaustParticle.Provider::new);
        ParticleFactoryRegistry.getInstance().register(GCParticleTypes.SPLASH_VENUS, SplashParticle.Provider::new);
        ParticleFactoryRegistry.getInstance().register(GCParticleTypes.VOLCANIC_PLUME, dev.galacticraft.mod.client.particle.VolcanicPlumeParticle.Provider::new);
        ParticleFactoryRegistry.getInstance().register(GCParticleTypes.VOLCANIC_EMBER, dev.galacticraft.mod.client.particle.VolcanicEmberParticle.Provider::new);

        FluidRenderHandlerRegistry.INSTANCE.get(Fluids.WATER); // Workaround for classloading order bug

        FluidRenderHandler oil = new SimpleFluidRenderHandler(
                Constant.Fluid.fluidId(Constant.Fluid.CRUDE_OIL_STILL),
                Constant.Fluid.fluidId(Constant.Fluid.CRUDE_OIL_FLOWING)
        );
        FluidRenderHandler fuel = new SimpleFluidRenderHandler(
                Constant.Fluid.fluidId(Constant.Fluid.FUEL_STILL),
                Constant.Fluid.fluidId(Constant.Fluid.FUEL_FLOWING)
        );
        FluidRenderHandler sulfuricAcid = new SimpleFluidRenderHandler(
                Constant.Fluid.fluidId(Constant.Fluid.SULFURIC_ACID_STILL),
                Constant.Fluid.fluidId(Constant.Fluid.SULFURIC_ACID_FLOWING)
        );

        FluidRenderHandlerRegistry.INSTANCE.register(GCFluids.HELIUM_3, GCFluids.FLOWING_HELIUM_3, new SimpleFluidRenderHandler(Constant.Fluid.fluidId(Constant.Fluid.HELIUM_3_STILL), Constant.Fluid.fluidId(Constant.Fluid.HELIUM_3_FLOWING)));
        BlockRenderLayerMap.INSTANCE.putFluids(RenderType.translucent(), GCFluids.HELIUM_3, GCFluids.FLOWING_HELIUM_3);
        FluidRenderHandlerRegistry.INSTANCE.register(GCFluids.CRUDE_OIL, GCFluids.FLOWING_CRUDE_OIL, oil);
        FluidRenderHandlerRegistry.INSTANCE.register(GCFluids.FUEL, GCFluids.FLOWING_FUEL, fuel);
        FluidRenderHandlerRegistry.INSTANCE.register(GCFluids.SULFURIC_ACID, GCFluids.FLOWING_SULFURIC_ACID, sulfuricAcid);
        FluidRenderHandlerRegistry.INSTANCE.register(GCFluids.BACTERIAL_SLUDGE, GCFluids.FLOWING_BACTERIAL_SLUDGE, new SimpleFluidRenderHandler(
                Constant.Fluid.fluidId(Constant.Fluid.BACTERIAL_SLUDGE_STILL), Constant.Fluid.fluidId(Constant.Fluid.BACTERIAL_SLUDGE_FLOWING)));

        BlockRenderLayerMap.INSTANCE.putFluids(RenderType.translucent(), GCFluids.FUEL, GCFluids.FLOWING_FUEL);
        BlockRenderLayerMap.INSTANCE.putFluids(RenderType.translucent(), GCFluids.SULFURIC_ACID, GCFluids.FLOWING_SULFURIC_ACID);
        BlockRenderLayerMap.INSTANCE.putFluids(RenderType.translucent(), GCFluids.BACTERIAL_SLUDGE, GCFluids.FLOWING_BACTERIAL_SLUDGE);

        registerColorProviders();

        registerItemRenderers();

        InventoryTabRegistry.INSTANCE.register(GCItems.OXYGEN_MASK.getDefaultInstance(), () -> NetworkManager.sendToServer(new OpenGcInventoryPayload()), GCPlayerInventoryMenu.class);
        InventoryTabRegistry.INSTANCE.register(GCItems.ROCKET.getDefaultInstance(), () -> NetworkManager.sendToServer(new OpenRocketPayload()), player -> player.getVehicle() instanceof RocketEntity, RocketMenu.class);

        GCRenderTypes.init();
        ModelLoadingPlugin.register(GCModelLoader.INSTANCE);

        TooltipComponentCallback.EVENT.register(data -> {
            if (data instanceof CannedFoodTooltip canned) {
                return new ClientCannedFoodTooltip(canned);
            }
            return null;
        });

        Constant.LOGGER.info("Client initialization complete. (Took {}ms.)", System.currentTimeMillis() - startInitTime);
    }

    private static void registerColorProviders() {
        ColorProviderRegistry.BLOCK.register((state, world, pos, tintIndex) -> FallenMeteorBlock.colorMultiplier(state, world, pos), GCBlocks.FALLEN_METEOR);
        ColorProviderRegistry.ITEM.register((stack, layer) -> layer != 1 ? -1 : ColorUtil.getRainbowOpaque(), GCItems.INFINITE_BATTERY, GCItems.INFINITE_OXYGEN_TANK);
        ColorProviderRegistry.ITEM.register((stack, layer) -> layer != 1 ? -1 : FastColor.ARGB32.opaque(stack.getOrDefault(GCDataComponents.COLOR, 0xFFFFFF)), GCItems.CANNED_FOOD);

        // Fluids can be added to the list below to give them a color for the Fluid Canister
        // Fluids that use a tint are handled automatically
        ColorProviderRegistry.ITEM.register((stack, layer) -> {
            if (layer != 1) return -1;

            FluidData data = stack.get(FLUID_DATA);
            if (data == null || data.variant().fluid() == Fluids.EMPTY) return -1;

            FluidVariant fabricVariant = FluidVariant.of(data.variant().fluid(), data.variant().components());
            return FLUID_CANISTER_COLOR_CACHE.computeIfAbsent(fabricVariant, variant -> {
                // Try the tint
                int color = FluidVariantRendering.getColor(variant);
                if (color != -1) return color;

                // Manual colors
                if (data.variant().fluid().isSame(Gases.METHANE)) return 0xFF80FFFF;
                if (data.variant().fluid().isSame(GCFluids.LIQUID_OXYGEN)) return 0xFFD76453;

                // Try to average the texture color
                TextureAtlasSprite sprite = FluidVariantRendering.getSprite(variant);
                if (sprite != null) {
                    return FastColor.ARGB32.opaque(TextureUtils.calculateAverageColor(sprite));
                }
                return -1;
            });
        }, GCItems.FLUID_CANISTER);
        InvalidateRenderStateCallback.EVENT.register(FLUID_CANISTER_COLOR_CACHE::clear);
    }

    private static void registerItemRenderers() {
        ItemProperties.register(GCItems.FLUID_CANISTER, FluidCanisterItem.FILL_LEVEL, (stack, world, entity, seed) -> {
            FluidData data = stack.get(FLUID_DATA);
            if (data == null || data.amount() <= 0) return 0.0f;
            if (FluidCanisterItem.isInfinite(stack)) return 1.0f;

            double percentage = (double) data.amount() / (double) ((FluidCanisterItem) stack.getItem()).capacity;
            return (float) (Math.ceil(percentage * 6.0) / 6.0);
        });

        BuiltinItemRendererRegistry.INSTANCE.register(GCItems.ROCKET, new RocketItemRenderer()::render);
        for (var module : RocketModuleItem.all()) {
            BuiltinItemRendererRegistry.INSTANCE.register(module, new RocketItemRenderer()::render);
        }
        BuiltinItemRendererRegistry.INSTANCE.register(GCItems.ASTRO_MINER, new AstroMinerItemRenderer()::render);
        BuiltinItemRendererRegistry.INSTANCE.register(GCBlocks.SHORT_RANGE_TELEPAD.asItem(), new dev.galacticraft.mod.client.render.item.ShortRangeTelepadItemRenderer()::render);
        BuiltinItemRendererRegistry.INSTANCE.register(GCItems.CARGO_ROCKET, new CargoRocketItemRenderer()::render);
        BuiltinItemRendererRegistry.INSTANCE.register(GCItems.BUGGY, new BuggyItemRenderer()::render);
        for (var machine : dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.MODELED) {
            BuiltinItemRendererRegistry.INSTANCE.register(machine.asItem(), dev.galacticraft.mod.client.render.block.entity.JupiterMachineRenderer::renderItem);
        }
        for (Item flag : GCItems.FLAGS.colorMap().values()) {
            BuiltinItemRendererRegistry.INSTANCE.register(flag, new FlagItemRenderer()::render);
        }
    }

    /**
     * Called after GL render context has been created
     * should be safe to do general initialization here.
     */
    public static void init() {
        var helper = ResourceManagerHelper.get(PackType.CLIENT_RESOURCES);
        helper.registerReloadListener(RocketTextureManager.INSTANCE);
        helper.registerReloadListener(GCModelLoader.INSTANCE);
        helper.registerReloadListener(GCResourceReloadListener.INSTANCE);

        GCModelLoader.registerModelType(UnbakedObjModel.TYPE);

        GCDimensionEffects.register();
    }

    @SuppressWarnings("unchecked")
    private static void registerFeatureRenderers() {
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
            if (entityType == EntityType.PLAYER) {
                var playerRenderer = (RenderLayerParent<Player, EntityModel<Player>>) entityRenderer;
                registrationHelper.register(new OxygenMaskRenderLayer<>(playerRenderer));
                registrationHelper.register(new OxygenTanksRenderLayer<>(playerRenderer));
                registrationHelper.register(new ParrotOxygenGearRenderLayer<>(playerRenderer));
                registrationHelper.register(new ParachuteRenderLayer<>(playerRenderer));
            } else if (entityType == EntityType.WOLF) {
                var wolfRenderer = (RenderLayerParent<Wolf, EntityModel<Wolf>>) entityRenderer;
                registrationHelper.register(new PetOxygenMaskRenderLayer<>(wolfRenderer));
                registrationHelper.register(new PetOxygenTanksRenderLayer<>(wolfRenderer));
            } else if (entityType == EntityType.CAT) {
                var catRenderer = (RenderLayerParent<Cat, EntityModel<Cat>>) entityRenderer;
                registrationHelper.register(new PetOxygenMaskRenderLayer<>(catRenderer));
                registrationHelper.register(new PetOxygenTanksRenderLayer<>(catRenderer));
            } else if (entityType == EntityType.PARROT) {
                var parrotRenderer = (RenderLayerParent<Parrot, EntityModel<Parrot>>) entityRenderer;
                registrationHelper.register(new ParrotOxygenGearRenderLayer<>(parrotRenderer));
            } else if (!SpaceGearRenderState.hasHandTunedGear(entityRenderer)) {
                // Fit gear for space-evolved mobs without dedicated gear layers.
                registrationHelper.register(new FittedSpaceGearLayer<>((LivingEntityRenderer) entityRenderer));
            }
        });
    }
}
