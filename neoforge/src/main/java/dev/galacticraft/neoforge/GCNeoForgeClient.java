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

package dev.galacticraft.neoforge;

import dev.galacticraft.mod.client.gui.screen.ingame.*;
import dev.galacticraft.api.client.tabs.InventoryTabRegistry;
import dev.galacticraft.api.component.GCDataComponents;
import dev.galacticraft.api.fluid.FluidData;
import dev.galacticraft.api.gas.Gases;
import dev.galacticraft.impl.network.GCApiClientPacketReceivers;
import dev.galacticraft.mod.client.GCKeyBinds;
import dev.galacticraft.mod.client.OldJarWarning;
import dev.galacticraft.mod.client.network.GCClientPacketReceiver;
import dev.galacticraft.mod.client.network.CapeClientNet;
import dev.galacticraft.mod.client.gui.overlay.*;
import dev.galacticraft.mod.client.render.dimension.duststorm.ClientDustStorms;
import dev.galacticraft.mod.client.render.dimension.solarflare.ClientSolarFlares;
import dev.galacticraft.mod.client.render.dimension.AsteroidDimensionEffects;
import dev.galacticraft.mod.client.render.dimension.MarsDimensionEffects;
import dev.galacticraft.mod.client.render.dimension.MercuryDimensionEffects;
import dev.galacticraft.mod.client.render.dimension.MoonDimensionEffects;
import dev.galacticraft.mod.client.render.dimension.VenusDimensionEffects;
import dev.galacticraft.mod.client.render.dimension.AsteroidSkyRenderer;
import dev.galacticraft.mod.client.render.dimension.MarsSkyRenderer;
import dev.galacticraft.mod.client.render.dimension.MercurySkyRenderer;
import dev.galacticraft.mod.client.render.dimension.MoonSkyRenderer;
import dev.galacticraft.mod.client.render.dimension.SatelliteSkyRenderer;
import dev.galacticraft.mod.client.render.dimension.VenusSkyRenderer;
import dev.galacticraft.mod.client.render.dimension.VenusWeatherRenderer;
import dev.galacticraft.mod.client.sounds.GCSoundManager;
import dev.galacticraft.mod.client.sounds.RocketSound;
import dev.galacticraft.mod.content.entity.vehicle.RocketEntity;
import dev.galacticraft.api.event.RocketEvents;
import dev.galacticraft.api.rocket.LaunchStage;
import dev.galacticraft.machinelib.client.api.event.MachineStatusEvents;
import dev.galacticraft.mod.client.model.GCModelLoader;
import dev.galacticraft.mod.client.model.GCRenderTypes;
import dev.galacticraft.mod.client.model.types.UnbakedObjModel;
import dev.galacticraft.mod.client.particle.*;
import dev.galacticraft.mod.client.render.block.entity.*;
import dev.galacticraft.mod.client.render.entity.*;
import dev.galacticraft.mod.client.render.MeteorSkyRenderer;
import dev.galacticraft.mod.client.render.dimension.meteor.ClientMeteorShowers;
import dev.galacticraft.mod.client.render.FootprintRenderer;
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
import dev.galacticraft.mod.client.render.rocket.GalacticraftRocketPartRenderers;
import dev.galacticraft.mod.content.GCBlockEntityTypes;
import dev.galacticraft.mod.content.GCBlocks;
import dev.galacticraft.mod.content.GCEntityTypes;
import dev.galacticraft.mod.content.GCFluids;
import dev.galacticraft.mod.content.ClientCannedFoodTooltip;
import dev.galacticraft.mod.content.CannedFoodTooltip;
import dev.galacticraft.mod.content.block.environment.FallenMeteorBlock;
import dev.galacticraft.mod.content.item.FluidCanisterItem;
import dev.galacticraft.mod.content.item.GCItems;
import dev.galacticraft.mod.misc.cape.CapeMode;
import dev.galacticraft.mod.misc.cape.CapeRegistry;
import dev.galacticraft.mod.misc.cape.CapesClientRole;
import dev.galacticraft.mod.misc.cape.CapesLoader;
import dev.galacticraft.mod.misc.cape.ClientCapePrefs;
import dev.galacticraft.mod.network.c2s.OpenGcInventoryPayload;
import dev.galacticraft.mod.network.c2s.OpenRocketPayload;
import dev.galacticraft.mod.particle.GCParticleTypes;
import dev.galacticraft.mod.screen.GCMenuTypes;
import dev.galacticraft.mod.screen.GasProcessingMenu;
import dev.galacticraft.mod.content.block.entity.machine.GasLiquefierBlockEntity;
import dev.galacticraft.mod.content.block.entity.machine.MethaneSynthesizerBlockEntity;
import dev.galacticraft.mod.screen.GCPlayerInventoryMenu;
import dev.galacticraft.mod.screen.RocketMenu;
import dev.galacticraft.mod.client.util.ColorUtil;
import dev.architectury.networking.NetworkManager;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.util.FastColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.entity.EntityType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.minecraft.client.particle.SplashParticle;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.client.Minecraft;
import dev.galacticraft.neoforge.fluid.GCNeoForgeFluidTypes;
import dev.galacticraft.neoforge.client.GCNeoBubbleDistributorRenderer;
import dev.galacticraft.neoforge.client.GCNeoTerraformerRenderer;
import dev.galacticraft.neoforge.client.GCNeoModelReloadListener;
import dev.galacticraft.neoforge.client.GCNeoItemRenderer;
import dev.galacticraft.neoforge.client.GCNeoBlockOutlineRenderer;
import dev.galacticraft.neoforge.client.GCNeoDimensionEffects;
import dev.galacticraft.neoforge.client.model.GCNeoDynamicModels;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import dev.galacticraft.mod.config.ConfigImpl;

/** Native NeoForge client registrations replacing Fabric client entrypoints. */
public final class GCNeoForgeClient {
    public static void init(IEventBus modBus, ModContainer container) {
        // NeoForge counterpart of ModMenuApiImpl: the "Config" button in the Mods list.
        if (ModList.get().isLoaded("cloth_config")) {
            container.registerExtensionPoint(IConfigScreenFactory.class,
                    (mod, parent) -> ConfigImpl.ConfigScreen.INSTANCE.create(parent));
        }
        GCApiClientPacketReceivers.register();
        GCClientPacketReceiver.register();
        GCModelLoader.registerModelType(UnbakedObjModel.TYPE);
        GalacticraftRocketPartRenderers.register();
        modBus.addListener(GCNeoForgeClient::registerScreens);
        modBus.addListener(GCNeoForgeClient::registerRenderers);
        modBus.addListener(GCNeoForgeClient::addRenderLayers);
        if (ModList.get().isLoaded("create")) {
            dev.galacticraft.neoforge.compat.create.CreateCompatClient.register(modBus);
        }
        if (ModList.get().isLoaded("geckolib")) {
            // Before any renderer is built: GeckoLib collects layers as each one is constructed.
            dev.galacticraft.neoforge.compat.GeckoLibNeoForgeCompat.register();
        }
        modBus.addListener(GCNeoForgeClient::registerLayers);
        modBus.addListener(GCNeoForgeClient::registerParticles);
        modBus.addListener(GCNeoForgeFluidTypes::registerClientExtensions);
        modBus.addListener(GCNeoForgeClient::registerReloadListeners);
        modBus.addListener(GCNeoForgeClient::registerKeyMappings);
        modBus.addListener(GCNeoForgeClient::clientSetup);
        modBus.addListener(GCNeoForgeClient::registerBlockColors);
        modBus.addListener(GCNeoForgeClient::registerItemColors);
        modBus.addListener(GCNeoForgeClient::registerTooltipComponents);
        modBus.addListener(GCNeoForgeClient::registerShaders);
        modBus.addListener(GCNeoForgeClient::registerDimensionEffects);
        modBus.addListener(GCNeoDynamicModels::modifyBakingResult);
        modBus.addListener(GCNeoForgeClient::registerClientExtensions);
        NeoForge.EVENT_BUS.addListener(GCNeoForgeClient::onClientTick);
        NeoForge.EVENT_BUS.addListener(GCNeoForgeClient::onRenderGui);
        NeoForge.EVENT_BUS.addListener(GCNeoForgeClient::onLogin);
        NeoForge.EVENT_BUS.addListener(GCNeoForgeClient::onLogout);
        NeoForge.EVENT_BUS.addListener(FootprintRenderer::renderFootprints);
        NeoForge.EVENT_BUS.addListener(MeteorSkyRenderer::renderStreaks);
        NeoForge.EVENT_BUS.addListener(GCNeoBlockOutlineRenderer::render);
        CapesClientRole.ensureLoadedAsync();
        CapeRegistry.bootstrap();
        CapesLoader.loadAsync();
        InventoryTabRegistry.INSTANCE.register(GCItems.OXYGEN_MASK.getDefaultInstance(), () -> NetworkManager.sendToServer(new OpenGcInventoryPayload()), GCPlayerInventoryMenu.class);
        InventoryTabRegistry.INSTANCE.register(GCItems.ROCKET.getDefaultInstance(), () -> NetworkManager.sendToServer(new OpenRocketPayload()), player -> player.getVehicle() instanceof RocketEntity, RocketMenu.class);
        RocketEvents.STAGE_CHANGED.register(GCNeoForgeClient::onRocketStageChanged);
        MachineStatusEvents.MACHINE_STATUS_CHANGED.register(GCSoundManager::onStatusChanged);
    }

    private static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        IClientItemExtensions extension = new IClientItemExtensions() {
            @Override public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return GCNeoItemRenderer.INSTANCE;
            }
        };
        event.registerItem(extension, GCItems.ROCKET, GCItems.ASTRO_MINER, GCItems.CARGO_ROCKET, GCItems.BUGGY, GCBlocks.PARACHEST.asItem());
        event.registerItem(extension, GCBlocks.SHORT_RANGE_TELEPAD.asItem());
        event.registerItem(extension, dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.MODELED.stream().map(net.minecraft.world.level.block.Block::asItem).toArray(net.minecraft.world.item.Item[]::new));
        event.registerItem(extension, dev.galacticraft.mod.content.item.RocketModuleItem.all().toArray(net.minecraft.world.item.Item[]::new));
        event.registerItem(extension, GCItems.FLAGS.colorMap().values().toArray(net.minecraft.world.item.Item[]::new));
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void addRenderLayers(EntityRenderersEvent.AddLayers event) {
        for (var skin : event.getSkins()) {
            LivingEntityRenderer renderer = event.getSkin(skin);
            renderer.addLayer(new OxygenMaskRenderLayer(renderer));
            renderer.addLayer(new OxygenTanksRenderLayer(renderer));
            renderer.addLayer(new ParrotOxygenGearRenderLayer(renderer));
            renderer.addLayer(new ParachuteRenderLayer(renderer));
        }
        LivingEntityRenderer wolf = (LivingEntityRenderer) event.getRenderer(EntityType.WOLF);
        wolf.addLayer(new PetOxygenMaskRenderLayer(wolf));
        wolf.addLayer(new PetOxygenTanksRenderLayer(wolf));
        LivingEntityRenderer cat = (LivingEntityRenderer) event.getRenderer(EntityType.CAT);
        cat.addLayer(new PetOxygenMaskRenderLayer(cat));
        cat.addLayer(new PetOxygenTanksRenderLayer(cat));
        LivingEntityRenderer parrot = (LivingEntityRenderer) event.getRenderer(EntityType.PARROT);
        parrot.addLayer(new ParrotOxygenGearRenderLayer(parrot));

        // Fit gear for space-evolved mobs without dedicated gear layers.
        // Register after pet layers so those renderers already count as equipped.
        for (EntityType<?> type : event.getEntityTypes()) {
            if (event.getRenderer(type) instanceof LivingEntityRenderer living && !SpaceGearRenderState.hasHandTunedGear(living)) {
                living.addLayer(new FittedSpaceGearLayer(living));
            }
        }
    }

    private static void registerDimensionEffects(RegisterDimensionSpecialEffectsEvent event) {
        event.register(dev.galacticraft.mod.Constant.id("solar_system"), new GCNeoDimensionEffects(MoonDimensionEffects.INSTANCE,
                dev.galacticraft.mod.client.render.dimension.SolarSystemSkyRenderer.INSTANCE::render, null));
        event.register(dev.galacticraft.mod.Constant.id("moon"), new GCNeoDimensionEffects(MoonDimensionEffects.INSTANCE, MoonSkyRenderer.INSTANCE::render, null));
        event.register(dev.galacticraft.mod.Constant.id("venus"), new GCNeoDimensionEffects(VenusDimensionEffects.INSTANCE, VenusSkyRenderer.INSTANCE::render, VenusWeatherRenderer.INSTANCE::render));
        event.register(dev.galacticraft.mod.Constant.id("mars"), new GCNeoDimensionEffects(MarsDimensionEffects.INSTANCE, MarsSkyRenderer.INSTANCE::render, null));
        event.register(dev.galacticraft.mod.Constant.id("mercury"), new GCNeoDimensionEffects(MercuryDimensionEffects.INSTANCE, MercurySkyRenderer.INSTANCE::render, null));
        event.register(dev.galacticraft.mod.Constant.id("jupiter"), new GCNeoDimensionEffects(
                dev.galacticraft.mod.client.render.dimension.JupiterDimensionEffects.INSTANCE,
                dev.galacticraft.mod.client.render.dimension.ConfigurableSkyRenderer.INSTANCE::render, null));
        event.register(dev.galacticraft.mod.Constant.id("asteroid"), new GCNeoDimensionEffects(AsteroidDimensionEffects.INSTANCE, AsteroidSkyRenderer.INSTANCE::render, null));
        event.register(dev.galacticraft.mod.Constant.id("satellite"), new GCNeoDimensionEffects(AsteroidDimensionEffects.INSTANCE, SatelliteSkyRenderer.INSTANCE::render, null));
        // Addon dimensions opt into a configurable space sky with "effects": "galacticraft:space".
        event.register(dev.galacticraft.mod.client.render.dimension.SpaceDimensionEffects.ID, new GCNeoDimensionEffects(
                dev.galacticraft.mod.client.render.dimension.SpaceDimensionEffects.INSTANCE,
                dev.galacticraft.mod.client.render.dimension.ConfigurableSkyRenderer.INSTANCE::render, null));
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemBlockRenderTypes.setRenderLayer(GCBlocks.TIN_LADDER, RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(GCBlocks.RED_SLIMELING_EGG, RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(GCBlocks.BLUE_SLIMELING_EGG, RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(GCBlocks.YELLOW_SLIMELING_EGG, RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(GCBlocks.WALKWAY, RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(GCBlocks.WIRE_WALKWAY, RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(GCBlocks.HEAVY_WIRE_WALKWAY, RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(GCBlocks.FLUID_PIPE_WALKWAY, RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(GCBlocks.IRON_GRATING, RenderType.cutout());
        for (var block : java.util.List.of(dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.PRESSURE_GLASS, dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.AEROSTAT_GRATING, dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.HYDROSULFIDE_CRYSTAL_CLUSTER, dev.galacticraft.mod.content.block.jupiter.JupiterBlocks.CHARGED_CONDENSATE_CLUSTER)) ItemBlockRenderTypes.setRenderLayer(block, RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(GCBlocks.GLOWSTONE_TORCH, RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(GCBlocks.GLOWSTONE_WALL_TORCH, RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(GCBlocks.UNLIT_TORCH, RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(GCBlocks.UNLIT_WALL_TORCH, RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(GCBlocks.UNLIT_SOUL_TORCH, RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(GCBlocks.UNLIT_SOUL_WALL_TORCH, RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(GCBlocks.GLOWSTONE_LANTERN, RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(GCBlocks.UNLIT_LANTERN, RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(GCBlocks.UNLIT_SOUL_LANTERN, RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(GCBlocks.CAVERNOUS_VINES, RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(GCBlocks.CAVERNOUS_VINES_PLANT, RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(GCBlocks.OLIVINE_CLUSTER, RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(GCBlocks.MERCURY_CRYSTAL_CLUSTER, RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(GCBlocks.MOON_CHEESE_LEAVES, RenderType.cutoutMipped());
            ItemBlockRenderTypes.setRenderLayer(GCBlocks.VACUUM_GLASS, RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(GCBlocks.CLEAR_VACUUM_GLASS, RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(GCBlocks.STRONG_VACUUM_GLASS, RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(GCBlocks.CRYOGENIC_CHAMBER, RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(GCBlocks.CRYOGENIC_CHAMBER_PART, RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(GCBlocks.PLAYER_TRANSPORT_TUBE, RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(GCBlocks.OLIVINE_GLASS, RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(GCBlocks.OLIVINE_GLASS_PANE, RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(GCBlocks.MOON_GLASS, RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(GCBlocks.MOON_GLASS_PANE, RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(GCBlocks.MOON_WEED, RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(GCBlocks.MOON_SHRUBS, RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(GCBlocks.MOON_TANGLE, RenderType.cutout());
            for (Block pipe : GCBlocks.GLASS_FLUID_PIPES.values()) ItemBlockRenderTypes.setRenderLayer(pipe, RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(GCBlocks.GLASS_FLUID_PIPE, RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(GCFluids.HELIUM_3, RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(GCFluids.FLOWING_HELIUM_3, RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(GCFluids.FUEL, RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(GCFluids.FLOWING_FUEL, RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(GCFluids.SULFURIC_ACID, RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(GCFluids.FLOWING_SULFURIC_ACID, RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(GCFluids.BACTERIAL_SLUDGE, RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(GCFluids.FLOWING_BACTERIAL_SLUDGE, RenderType.translucent());
            ItemProperties.register(GCItems.FLUID_CANISTER, FluidCanisterItem.FILL_LEVEL, (stack, world, entity, seed) -> {
                FluidData data = stack.get(GCDataComponents.FLUID_DATA);
                if (data == null || data.amount() <= 0) return 0.0F;
                if (FluidCanisterItem.isInfinite(stack)) return 1.0F;
                double percentage = (double) data.amount() / ((FluidCanisterItem) stack.getItem()).capacity;
                return (float) (Math.ceil(percentage * 6.0) / 6.0);
            });
        });
    }

    private static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, world, pos, tintIndex) -> FallenMeteorBlock.colorMultiplier(state, world, pos), GCBlocks.FALLEN_METEOR);
    }

    private static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, layer) -> layer != 1 ? -1 : ColorUtil.getRainbowOpaque(), GCItems.INFINITE_BATTERY, GCItems.INFINITE_OXYGEN_TANK);
        event.register((stack, layer) -> layer != 1 ? -1 : FastColor.ARGB32.opaque(stack.getOrDefault(GCDataComponents.COLOR, 0xFFFFFF)), GCItems.CANNED_FOOD);
        event.register((stack, layer) -> {
            if (layer != 1) return -1;
            FluidData data = stack.get(GCDataComponents.FLUID_DATA);
            if (data == null || data.variant().fluid() == Fluids.EMPTY) return -1;
            int tint = IClientFluidTypeExtensions.of(data.variant().fluid()).getTintColor();
            if (tint != -1) return tint;
            if (data.variant().fluid().isSame(Gases.METHANE)) return 0xFF80FFFF;
            if (data.variant().fluid().isSame(GCFluids.LIQUID_OXYGEN)) return 0xFFD76453;
            return tint;
        }, GCItems.FLUID_CANISTER);
    }

    private static void registerTooltipComponents(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(CannedFoodTooltip.class, ClientCannedFoodTooltip::new);
    }

    private static void registerShaders(RegisterShadersEvent event) {
        try {
            event.registerShader(new ShaderInstance(event.getResourceProvider(), dev.galacticraft.mod.Constant.id("rendertype_bubble"), com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY), GCRenderTypes::setBubbleShader);
            event.registerShader(new ShaderInstance(event.getResourceProvider(), dev.galacticraft.mod.Constant.id("space_star"), com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR), GCRenderTypes::setSpaceStarShader);
            event.registerShader(new ShaderInstance(event.getResourceProvider(), dev.galacticraft.mod.Constant.id("space_galaxy"), com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION), GCRenderTypes::setSpaceGalaxyShader);
            event.registerShader(new ShaderInstance(event.getResourceProvider(), dev.galacticraft.mod.Constant.id("space_planet"), com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR), GCRenderTypes::setSpacePlanetShader);
            event.registerShader(new ShaderInstance(event.getResourceProvider(), dev.galacticraft.mod.Constant.id("sky_layer"), com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION), GCRenderTypes::setSkyLayerShader);
        } catch (java.io.IOException exception) {
            throw new IllegalStateException("Failed to load Galacticraft core shaders", exception);
        }
    }

    private static void onLogin(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingIn event) {
        ClientCapePrefs prefs = ClientCapePrefs.load();
        CapeClientNet.sendSelectionIfOnline(prefs.mode, prefs.mode == CapeMode.GC ? prefs.gcCapeId : null);
        dev.galacticraft.mod.client.spacerace.TeamFlagClient.onJoin();
    }

    private static void onLogout(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut event) {
        dev.galacticraft.mod.client.spacerace.TeamFlagClient.onLeave();
    }

    private static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(GCKeyBinds.OPEN_CELESTIAL_SCREEN);
        event.register(GCKeyBinds.OPEN_ROCKET_INVENTORY);
        event.register(GCKeyBinds.TOGGLE_SENSOR_GLASSES_MODE);
        event.register(GCKeyBinds.TOGGLE_BURROWER_TUNNEL);
        event.register(GCKeyBinds.TOGGLE_ROCKET_LANDING);
        event.register(GCKeyBinds.MOVE_OXYGEN_HUD);
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        GCKeyBinds.handleKeybinds(Minecraft.getInstance());
        OldJarWarning.clientTick(Minecraft.getInstance());
        OxygenOverlay.clientTick();
        LanderOverlay.clientTick();
        ClientDustStorms.clientTick();
        ClientSolarFlares.clientTick();
        dev.galacticraft.mod.client.render.dimension.volcano.ClientVolcanoes.clientTick();
        dev.galacticraft.mod.client.telescope.TelescopeView.clientTick();
        ClientMeteorShowers.clientTick();
        SensorGlassesOverlay.clientTick(Minecraft.getInstance());
        var level = Minecraft.getInstance().level;
        if (level != null) {
            var manager = level.galacticraft$getFootprintManager();
            manager.getFootprints().forEach((packedPos, footprints) -> manager.tick(level, packedPos));
        }
    }

    private static void onRenderGui(RenderGuiEvent.Post event) {
        OxygenOverlay.onHudRender(event.getGuiGraphics(), event.getPartialTick());
        dev.galacticraft.mod.client.gui.overlay.JupiterPressureOverlay.onHudRender(event.getGuiGraphics(), event.getPartialTick());
        DustStormOverlay.onHudRender(event.getGuiGraphics(), event.getPartialTick());
        SolarFlareOverlay.onHudRender(event.getGuiGraphics(), event.getPartialTick());
        dev.galacticraft.mod.client.gui.overlay.TelescopeOverlay.onHudRender(event.getGuiGraphics(), event.getPartialTick());
        SensorGlassesOverlay.onHudRender(event.getGuiGraphics(), event.getPartialTick());
        RocketOverlay.onHudRender(event.getGuiGraphics(), event.getPartialTick());
        GCKeyBinds.renderBurrowerMode(event.getGuiGraphics(), event.getPartialTick());
        LanderOverlay.onRenderHud(event.getGuiGraphics(), event.getPartialTick());
        CountdownOverlay.renderCountdown(event.getGuiGraphics(), event.getPartialTick());
    }

    private static void onRocketStageChanged(dev.galacticraft.api.rocket.entity.Rocket rocket, LaunchStage oldStage) {
        if (!(rocket instanceof RocketEntity entity)) return;
        LaunchStage stage = entity.getLaunchStage();
        if (stage == LaunchStage.IGNITED || (stage == LaunchStage.LAUNCHED && oldStage == LaunchStage.IDLE)) {
            RocketSound.play(entity);
        }
    }

    private static void registerReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(GCNeoModelReloadListener.INSTANCE);
    }

    private static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(GCMenuTypes.BASIC_SOLAR_PANEL, BasicSolarPanelScreen::new);
        event.register(GCMenuTypes.ADVANCED_SOLAR_PANEL, AdvancedSolarPanelScreen::new);
        event.register(GCMenuTypes.COAL_GENERATOR, CoalGeneratorScreen::new);
        event.register(GCMenuTypes.SHORT_RANGE_TELEPAD, ShortRangeTelepadScreen::new);
        event.register(GCMenuTypes.GEOTHERMAL_GENERATOR, GeothermalGeneratorScreen::new);
        event.register(GCMenuTypes.CIRCUIT_FABRICATOR, CircuitFabricatorScreen::new);
        event.register(GCMenuTypes.REFINERY, RefineryScreen::new);
        event.<GasProcessingMenu<GasLiquefierBlockEntity>, GasProcessingScreen<GasLiquefierBlockEntity>>register(GCMenuTypes.GAS_LIQUEFIER, (menu, inventory, title) -> new GasProcessingScreen<>(menu, inventory, title));
        event.<GasProcessingMenu<MethaneSynthesizerBlockEntity>, GasProcessingScreen<MethaneSynthesizerBlockEntity>>register(GCMenuTypes.METHANE_SYNTHESIZER, (menu, inventory, title) -> new GasProcessingScreen<>(menu, inventory, title));
        event.<GasProcessingMenu<dev.galacticraft.mod.content.block.entity.machine.WaterElectrolyzerBlockEntity>, GasProcessingScreen<dev.galacticraft.mod.content.block.entity.machine.WaterElectrolyzerBlockEntity>>register(GCMenuTypes.WATER_ELECTROLYZER, (menu, inventory, title) -> new GasProcessingScreen<>(menu, inventory, title));
        event.register(GCMenuTypes.WATER_PUMP, dev.galacticraft.mod.client.gui.screen.ingame.WaterPumpScreen::new);
        event.register(GCMenuTypes.MOISTURE_CONDENSER, dev.galacticraft.mod.client.gui.screen.ingame.MoistureCondenserScreen::new);
        event.register(GCMenuTypes.ELECTRIC_FURNACE, ElectricFurnaceScreen::new);
        event.register(GCMenuTypes.ELECTRIC_ARC_FURNACE, ElectricArcFurnaceScreen::new);
        event.register(GCMenuTypes.COMPRESSOR, CompressorScreen::new);
        event.register(GCMenuTypes.ELECTRIC_COMPRESSOR, ElectricCompressorScreen::new);
        event.register(GCMenuTypes.ENERGY_STORAGE_MODULE, EnergyStorageModuleScreen::new);
        event.register(GCMenuTypes.ENERGY_STORAGE_CLUSTER, EnergyStorageClusterScreen::new);
        event.register(GCMenuTypes.OXYGEN_COLLECTOR, OxygenCollectorScreen::new);
        event.register(GCMenuTypes.ATMOSPHERIC_COLLECTOR, dev.galacticraft.mod.client.gui.screen.ingame.jupiter.AtmosphericCollectorScreen::new);
        event.register(GCMenuTypes.CONDENSATE_SEPARATOR, dev.galacticraft.mod.client.gui.screen.ingame.jupiter.CondensateSeparatorScreen::new);
        event.register(GCMenuTypes.VEHICLE_DOCK, dev.galacticraft.mod.client.gui.screen.ingame.jupiter.VehicleDockScreen::new);
        event.register(GCMenuTypes.SURVEY_BEACON, dev.galacticraft.mod.client.gui.screen.ingame.jupiter.SurveyBeaconScreen::new);
        event.register(GCMenuTypes.STORM_CAPACITOR, dev.galacticraft.mod.client.gui.screen.ingame.jupiter.StormCapacitorScreen::new);
        event.register(GCMenuTypes.LIGHTNING_GROUNDER, dev.galacticraft.mod.client.gui.screen.ingame.jupiter.LightningGrounderScreen::new);
        event.register(GCMenuTypes.PRESSURE_STABILIZER, dev.galacticraft.mod.client.gui.screen.ingame.jupiter.PressureStabilizerScreen::new);
        event.register(GCMenuTypes.STORMHEART_PEDESTAL, dev.galacticraft.mod.client.gui.screen.ingame.jupiter.StormheartPedestalScreen::new);
        event.register(GCMenuTypes.OXYGEN_COMPRESSOR, OxygenCompressorScreen::new);
        event.register(GCMenuTypes.FOOD_CANNER, FoodCannerScreen::new);
        event.register(GCMenuTypes.PLAYER_INV_GC, GCPlayerInventoryScreen::new);
        event.register(GCMenuTypes.PET_INV_GC, GCPetInventoryScreen::new);
        event.register(GCMenuTypes.SLIMELING, SlimelingInventoryScreen::new);
        event.register(GCMenuTypes.OXYGEN_BUBBLE_DISTRIBUTOR, OxygenBubbleDistributorScreen::new);
        event.register(GCMenuTypes.TERRAFORMER, TerraformerScreen::new);
        event.register(GCMenuTypes.OXYGEN_STORAGE_MODULE, OxygenStorageModuleScreen::new);
        event.register(GCMenuTypes.OXYGEN_SEALER, OxygenSealerScreen::new);
        event.register(GCMenuTypes.FUEL_LOADER, FuelLoaderScreen::new);
        event.register(GCMenuTypes.CARGO_LOADER, CargoLoaderScreen::new);
        event.register(GCMenuTypes.LAUNCH_CONTROLLER, LaunchControllerScreen::new);
        event.register(GCMenuTypes.CARGO_UNLOADER, CargoUnloaderScreen::new);
        event.register(GCMenuTypes.FLUID_TANK, FluidTankScreen::new);
        event.register(GCMenuTypes.PAINTER, PainterScreen::new);
        event.register(GCMenuTypes.DECONSTRUCTOR, DeconstructorScreen::new);
        event.register(GCMenuTypes.AIRLOCK_CONTROLLER_MENU, AirlockControllerScreen::new);
        event.register(GCMenuTypes.ROCKET_WORKBENCH, RocketWorkbenchScreen::new);
        event.register(GCMenuTypes.ROCKET_PAINT, RocketPaintScreen::new);
        event.register(GCMenuTypes.ROCKET, RocketInventoryScreen::new);
        event.register(GCMenuTypes.BUGGY, BuggyScreen::new);
        event.register(GCMenuTypes.LAUNCH_PAD, LaunchPadScreen::new);
        event.register(GCMenuTypes.PARACHEST, ParachestScreen::new);
        event.register(GCMenuTypes.VEHICLE_INVENTORY, VehicleInventoryScreen::new);
        event.register(GCMenuTypes.ASTRO_MINER_BASE, AstroMinerBaseScreen::new);
        event.register(GCMenuTypes.RADAR, RadarScreen::new);
        event.register(GCMenuTypes.CANNON, CannonScreen::new);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(GCEntityTypes.MOON_VILLAGER, MoonVillagerRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.EVOLVED_ZOMBIE, EvolvedZombieEntityRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.EVOLVED_CREEPER, EvolvedCreeperEntityRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.EVOLVED_SKELETON, EvolvedSkeletonEntityRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.EVOLVED_SPIDER, EvolvedSpiderEntityRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.EVOLVED_ENDERMAN, EvolvedEndermanEntityRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.EVOLVED_WITCH, EvolvedWitchEntityRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.EVOLVED_EVOKER, EvolvedEvokerEntityRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.EVOLVED_PILLAGER, EvolvedPillagerEntityRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.EVOLVED_VINDICATOR, EvolvedVindicatorEntityRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.LUNAR_BURROWER, LunarBurrowerRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.BURROWER_BODY, BurrowerBodyRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.GAZER, GazerEntityRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.RUMBLER, RumblerEntityRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.COMET_CUBE, CometCubeEntityRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.OLI_GRUB, OliGrubEntityRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.GREY, GreyEntityRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.ARCH_GREY, GreyEntityRenderer::arch);
        event.registerEntityRenderer(GCEntityTypes.FALLING_METEOR, FallingMeteorRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.LAVA_BOMB, dev.galacticraft.mod.client.render.entity.LavaBombRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.BUBBLE, BubbleEntityRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.ROCKET, RocketEntityRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.LANDER, LanderEntityRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.LANDING_BALLOONS, dev.galacticraft.mod.client.render.entity.AutomaticLanderRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.ENTRY_POD, dev.galacticraft.mod.client.render.entity.AutomaticLanderRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.VENUS_ENTRY_POD, dev.galacticraft.mod.client.render.entity.AutomaticLanderRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.BUGGY, BuggyRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.CLOUD_DIVER, dev.galacticraft.mod.client.render.entity.CloudDiverRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.DUSK_SKITTER, context -> new dev.galacticraft.mod.client.render.entity.MercuryCreatureRenderer<>(context, "dusk_skitter", 1.0F, 0.5F));
        event.registerEntityRenderer(GCEntityTypes.MAGMA_EEL, context -> new dev.galacticraft.mod.client.render.entity.MercuryCreatureRenderer<>(context, "magma_eel", 1.0F, 0.0F));
        event.registerEntityRenderer(GCEntityTypes.CALORIS_SENTINEL, context -> new dev.galacticraft.mod.client.render.entity.MercuryCreatureRenderer<>(context, "caloris_sentinel", 1.0F, 1.4F));
        event.registerEntityRenderer(GCEntityTypes.CLOUD_RAY, context -> new dev.galacticraft.mod.client.render.entity.JupiterCreatureRenderer<>(context, "cloud_ray", "idle", 1.0F, 0.0F, 0.8F));
        event.registerEntityRenderer(GCEntityTypes.STATIC_JELLY, context -> new dev.galacticraft.mod.client.render.entity.JupiterCreatureRenderer<>(context, "static_jelly", "idle", 1.0F, 0.45F, 0.4F));
        event.registerEntityRenderer(GCEntityTypes.SALVAGE_DRONE, context -> new dev.galacticraft.mod.client.render.entity.JupiterCreatureRenderer<>(context, "salvage_drone", "idle", 1.0F, 0.0F, 0.4F));
        event.registerEntityRenderer(GCEntityTypes.CURIOSITY_ROVER, dev.galacticraft.mod.client.render.entity.CuriosityRoverRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.SLIMELING, SlimelingRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.SLUDGELING, SludgelingRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.STORMHEART_LEVIATHAN, context -> new dev.galacticraft.mod.client.render.entity.JupiterCreatureRenderer<>(context, "stormheart_leviathan", "swim", 2.0F, 0.0F, 2.5F));
        event.registerEntityRenderer(GCEntityTypes.ASTRO_MINER, AstroMinerRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.CARGO_ROCKET, CargoRocketRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.PARACHEST, ParachestRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.THROWABLE_METEOR_CHUNK, ThrownItemRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.SKELETON_BOSS, EvolvedSkeletonBossRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.CREEPER_BOSS, CreeperBossRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.SPIDER_BOSS, SpiderBossRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.SPIDER_VENOM, SpiderVenomRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.SPIDER_EGG, SpiderEggRenderer::new);
        event.registerEntityRenderer(GCEntityTypes.SPIDERLING, SpiderlingRenderer::new);
        event.registerBlockEntityRenderer(GCBlockEntityTypes.BASIC_SOLAR_PANEL, SolarPanelBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(GCBlockEntityTypes.ADVANCED_SOLAR_PANEL, SolarPanelBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(GCBlockEntityTypes.GLASS_FLUID_PIPE, FluidPipeBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(GCBlockEntityTypes.OXYGEN_BUBBLE_DISTRIBUTOR, GCNeoBubbleDistributorRenderer::new);
        event.registerBlockEntityRenderer(GCBlockEntityTypes.SHORT_RANGE_TELEPAD, dev.galacticraft.mod.client.render.block.entity.ShortRangeTelepadRenderer::new);
        BlockEntityRenderers.register(GCBlockEntityTypes.ENERGY_STORAGE_MODULE, ResourceStorageBlockRenderer::new);
        BlockEntityRenderers.register(GCBlockEntityTypes.OXYGEN_STORAGE_MODULE, ResourceStorageBlockRenderer::new);
        BlockEntityRenderers.register(GCBlockEntityTypes.ENERGY_STORAGE_CLUSTER, ResourceStorageBlockRenderer::new);
        event.registerBlockEntityRenderer(GCBlockEntityTypes.TERRAFORMER, GCNeoTerraformerRenderer::new);
        event.registerBlockEntityRenderer(GCBlockEntityTypes.ROCKET_WORKBENCH, RocketWorkbenchBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(GCBlockEntityTypes.ASTRO_MINER_BASE, AstroMinerBaseBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(GCBlockEntityTypes.RADAR, RadarBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(GCBlockEntityTypes.STORM_RELAY, dev.galacticraft.mod.client.render.block.entity.JupiterMachineRenderer::new);
        event.registerBlockEntityRenderer(GCBlockEntityTypes.STORMHEART_PEDESTAL, dev.galacticraft.mod.client.render.block.entity.JupiterMachineRenderer::new);
        event.registerBlockEntityRenderer(GCBlockEntityTypes.VEHICLE_DOCK, dev.galacticraft.mod.client.render.block.entity.VehicleDockRenderer::new);
        event.registerBlockEntityRenderer(GCBlockEntityTypes.CANNON, CannonBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(GCBlockEntityTypes.FLAG, FlagBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(GCBlockEntityTypes.TREASURE_CHEST, TreasureChestBlockEntityRenderer::new);
    }

    private static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(GCEntityModelLayer.GAZER, dev.galacticraft.mod.client.model.entity.GazerEntityModel::createBodyLayer);
        event.registerLayerDefinition(GCEntityModelLayer.RUMBLER, dev.galacticraft.mod.client.model.entity.RumblerEntityModel::createBodyLayer);
        event.registerLayerDefinition(GCEntityModelLayer.COMET_CUBE, dev.galacticraft.mod.client.model.entity.CometCubeEntityModel::createBodyLayer);
        event.registerLayerDefinition(GCEntityModelLayer.OLI_GRUB, dev.galacticraft.mod.client.model.entity.OliGrubEntityModel::createBodyLayer);
        event.registerLayerDefinition(GCEntityModelLayer.GREY, dev.galacticraft.mod.client.model.entity.GreyEntityModel::createBodyLayer);
        event.registerLayerDefinition(GCEntityModelLayer.ARCH_GREY, dev.galacticraft.mod.client.model.entity.ArchGreyEntityModel::createBodyLayer);
        event.registerLayerDefinition(GCEntityModelLayer.PARACHEST, dev.galacticraft.mod.client.render.entity.model.ParachestModel::createParachuteLayer);
        event.registerLayerDefinition(GCEntityModelLayer.MOON_VILLAGER, dev.galacticraft.mod.client.render.entity.model.MoonVillagerModel::createBodyLayer);
        event.registerLayerDefinition(GCEntityModelLayer.SKELETON_BOSS, dev.galacticraft.mod.client.model.entity.EvolvedSkeletonBossModel::createBodyLayer);
        event.registerLayerDefinition(GCEntityModelLayer.SPIDER_QUEEN, dev.galacticraft.mod.client.model.entity.SpiderQueenModel::createBodyLayer);
        event.registerLayerDefinition(GCEntityModelLayer.SPIDER_VENOM, dev.galacticraft.mod.client.model.entity.SpiderVenomModel::createBodyLayer);
        event.registerLayerDefinition(GCEntityModelLayer.SPIDER_EGG, dev.galacticraft.mod.client.model.entity.SpiderEggModel::createBodyLayer);
        event.registerLayerDefinition(GCEntityModelLayer.SPIDERLING, dev.galacticraft.mod.client.model.entity.SpiderlingModel::createBodyLayer);
        event.registerLayerDefinition(GCEntityModelLayer.FLAG, FlagBlockEntityRenderer::createBodyLayer);
        event.registerLayerDefinition(GCEntityModelLayer.SOLAR_PANEL, SolarPanelBlockEntityRenderer::getTexturedModelData);
        event.registerLayerDefinition(GCEntityModelLayer.ROCKET_WORKBENCH, RocketWorkbenchBlockEntityRenderer::getTexturedModelData);
    }

    private static void registerParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(GCParticleTypes.DRIPPING_CRUDE_OIL, DrippingCrudeOilProvider::new);
        event.registerSpriteSet(GCParticleTypes.FALLING_CRUDE_OIL, FallingCrudeOilProvider::new);
        event.registerSpriteSet(GCParticleTypes.DRIPPING_FUEL, DrippingFuelProvider::new);
        event.registerSpriteSet(GCParticleTypes.FALLING_FUEL, FallingFuelProvider::new);
        event.registerSpriteSet(GCParticleTypes.DRIPPING_SULFURIC_ACID, DrippingSulfuricAcidProvider::new);
        event.registerSpriteSet(GCParticleTypes.FALLING_SULFURIC_ACID, FallingSulfuricAcidProvider::new);
        event.registerSpriteSet(GCParticleTypes.CRYOGENIC_PARTICLE, CryoFreezeParticle.Provider::new);
        event.registerSpriteSet(GCParticleTypes.OXYGEN, OxygenParticle.Provider::new);
        event.registerSpriteSet(GCParticleTypes.LANDER_FLAME_PARTICLE, LanderParticle.Provider::new);
        event.registerSpriteSet(GCParticleTypes.SPARK_PARTICLE, SparksParticle.Provider::new);
        event.registerSpriteSet(GCParticleTypes.LAUNCH_SMOKE_PARTICLE, LaunchSmokeParticle.Provider::new);
        event.registerSpriteSet(GCParticleTypes.LAUNCH_FLAME, LaunchFlameParticle.Provider::new);
        event.registerSpriteSet(GCParticleTypes.LAUNCH_FLAME_LAUNCHED, LaunchFlameParticle.LaunchedProvider::new);
        event.registerSpriteSet(GCParticleTypes.ACID_VAPOR_PARTICLE, AcidVaporParticle.Provider::new);
        event.registerSpriteSet(GCParticleTypes.ACID_EXHAUST, AcidExhaustParticle.Provider::new);
        event.registerSpriteSet(GCParticleTypes.SPLASH_VENUS, SplashParticle.Provider::new);
        event.registerSpriteSet(GCParticleTypes.VOLCANIC_PLUME, dev.galacticraft.mod.client.particle.VolcanicPlumeParticle.Provider::new);
        event.registerSpriteSet(GCParticleTypes.VOLCANIC_EMBER, dev.galacticraft.mod.client.particle.VolcanicEmberParticle.Provider::new);
    }

    private GCNeoForgeClient() {}
}
