package dev.discoball;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.world.item.CreativeModeTabs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DiscoBallMod implements ModInitializer {
    public static final String MOD_ID = "discoball";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModBlocks.init();

        // Put the disco ball in the Redstone and Functional creative tabs.
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.REDSTONE_BLOCKS)
                .register(entries -> entries.accept(ModBlocks.DISCO_BALL_ITEM));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
                .register(entries -> entries.accept(ModBlocks.DISCO_BALL_ITEM));

        LOGGER.info("Disco Ball loaded. Let's boogie!");
    }
}
