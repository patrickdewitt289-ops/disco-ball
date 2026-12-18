package dev.discoball;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class ModBlocks {
    public static Block DISCO_BALL;
    public static Item DISCO_BALL_ITEM;

    private ModBlocks() {}

    public static void init() {
        Identifier id = Identifier.fromNamespaceAndPath(DiscoBallMod.MOD_ID, "disco_ball");

        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id);
        DISCO_BALL = Registry.register(
                BuiltInRegistries.BLOCK,
                blockKey,
                new DiscoBallBlock(BlockBehaviour.Properties.of()
                        .setId(blockKey)
                        .strength(1.0F)
                        .sound(SoundType.AMETHYST)
                        .noOcclusion()
                        .lightLevel(state -> state.getValue(DiscoBallBlock.POWERED) ? 15 : 0)));

        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id);
        DISCO_BALL_ITEM = Registry.register(
                BuiltInRegistries.ITEM,
                itemKey,
                new BlockItem(DISCO_BALL, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix()));
    }
}
