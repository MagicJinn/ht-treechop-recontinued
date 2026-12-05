package ht.treechop.compat.polymer;

import ht.treechop.TreeChop;
import ht.treechop.common.network.ServerUpdateChopsPacket;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Constructor;

/**
 * Detects Polymer presence and TreeChop clients.
 * Safe to load when Polymer is absent. Never hard-references Polymer API classes
 * or PolymerFabricChoppedLogBlock (LibJF / Knot would otherwise resolve them).
 */
public final class TreeChopPolymerClients {
    private static final String POLYMER_BLOCK_CLASS = "ht.treechop.common.block.PolymerFabricChoppedLogBlock";
    private static final String POLYMER_INIT_CLASS = "ht.treechop.compat.polymer.TreeChopPolymer";
    private static final String POLYMER_API_CLASS = "eu.pb4.polymer.blocks.api.PolymerTexturedBlock";

    private TreeChopPolymerClients() {
    }

    public static boolean isPolymerLoaded() {
        if (!(FabricLoader.getInstance().isModLoaded("polymer-bundled")
                || FabricLoader.getInstance().isModLoaded("polymer-core")))
            return false;

        try {
            Class.forName(POLYMER_API_CLASS, false, TreeChopPolymerClients.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException | NoClassDefFoundError e) {
            return false;
        }
    }

    /** Reflectively create the Polymer chopped-log block. Null if creation fails. */
    public static @Nullable Block createChoppedLogBlock(BlockBehaviour.Properties properties) {
        try {
            Class<?> clazz = Class.forName(POLYMER_BLOCK_CLASS);
            Constructor<?> ctor = clazz.getConstructor(BlockBehaviour.Properties.class);
            return (Block) ctor.newInstance(properties);
        } catch (ReflectiveOperationException | LinkageError e) {
            TreeChop.LOGGER.error("Failed to create Polymer chopped log block, falling back", e);
            return null;
        }
    }

    /** Reflectively init Polymer compat. No-op-safe if classes are missing. */
    public static void initPolymer() {
        try {
            Class.forName(POLYMER_INIT_CLASS).getMethod("init").invoke(null);
        } catch (ReflectiveOperationException | LinkageError e) {
            TreeChop.LOGGER.error("Failed to initialize Polymer compatibility", e);
        }
    }

    /** Checks if the player has the TreeChop mod installed. */
    public static boolean hasMod(@Nullable ServerPlayer player) {
        return player != null && ServerPlayNetworking.canSend(player, ServerUpdateChopsPacket.TYPE);
    }

    public static boolean shouldSendPacket(ServerPlayer player, CustomPacketPayload payload) {
        return player == null || ServerPlayNetworking.canSend(player, payload.type());
    }
}
