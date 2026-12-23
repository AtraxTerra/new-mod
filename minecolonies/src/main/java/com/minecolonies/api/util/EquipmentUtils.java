package com.minecolonies.api.util;

import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Armor, swords and tools are described by data components and tags, there are no item classes for them.
 */
public final class EquipmentUtils
{
    /**
     * Damage a vanilla sword adds on top of the bonus of its material.
     */
    private static final double SWORD_BASE_DAMAGE = 3;

    private static final List<ToolMaterial> MATERIALS = List.of(ToolMaterial.WOOD,
        ToolMaterial.GOLD,
        ToolMaterial.STONE,
        ToolMaterial.COPPER,
        ToolMaterial.IRON,
        ToolMaterial.DIAMOND,
        ToolMaterial.NETHERITE);

    private EquipmentUtils()
    {
    }

    /**
     * @return slot of a piece of humanoid armor, null for everything else (including skulls, pumpkins and elytra).
     */
    @Nullable
    public static EquipmentSlot getArmorSlot(@NotNull final ItemStack stack)
    {
        final Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable == null || equippable.slot().getType() != EquipmentSlot.Type.HUMANOID_ARMOR)
        {
            return null;
        }

        final ItemAttributeModifiers attributes = stack.getItem().components().getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        return attributes.modifiers().stream().anyMatch(entry -> entry.attribute().is(Attributes.ARMOR)) ? equippable.slot() : null;
    }

    public static boolean isArmor(@NotNull final ItemStack stack)
    {
        return getArmorSlot(stack) != null;
    }

    public static boolean isArmor(@NotNull final ItemStack stack, final EquipmentSlot slot)
    {
        return getArmorSlot(stack) == slot;
    }

    public static boolean isSword(@NotNull final ItemStack stack)
    {
        return stack.is(ItemTags.SWORDS);
    }

    /**
     * @return true for axes, hoes, pickaxes and shovels.
     */
    public static boolean isDigger(@NotNull final ItemStack stack)
    {
        return stack.is(ItemTags.PICKAXES) || stack.is(ItemTags.AXES) || stack.is(ItemTags.SHOVELS) || stack.is(ItemTags.HOES);
    }

    /**
     * Material a sword or digger is equivalent to.
     *
     * @return null if the item is neither.
     */
    @Nullable
    public static ToolMaterial getMaterial(@NotNull final ItemStack stack)
    {
        if (isDigger(stack))
        {
            final Tool tool = stack.get(DataComponents.TOOL);
            if (tool != null)
            {
                for (final Tool.Rule rule : tool.rules())
                {
                    final TagKey<Block> denied = rule.correctForDrops().orElse(true) ? null : getTag(rule.blocks());
                    for (final ToolMaterial material : MATERIALS)
                    {
                        if (material.incorrectBlocksForDrops() == denied)
                        {
                            return material;
                        }
                    }
                }
            }
            return ToolMaterial.WOOD;
        }

        if (isSword(stack))
        {
            double damage = 0;
            for (final ItemAttributeModifiers.Entry entry : stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY).modifiers())
            {
                if (entry.attribute().is(Attributes.ATTACK_DAMAGE) && entry.modifier().is(Item.BASE_ATTACK_DAMAGE_ID))
                {
                    damage = entry.modifier().amount() - SWORD_BASE_DAMAGE;
                }
            }

            ToolMaterial best = ToolMaterial.WOOD;
            for (final ToolMaterial material : MATERIALS)
            {
                if (material.attackDamageBonus() <= damage && material.attackDamageBonus() > best.attackDamageBonus())
                {
                    best = material;
                }
            }
            return best;
        }

        return null;
    }

    @Nullable
    private static TagKey<Block> getTag(final HolderSet<Block> blocks)
    {
        return blocks.unwrapKey().orElse(null);
    }

    /**
     * Tags of blocks which can't be harvested, by tier.
     */
    public static final List<TagKey<Block>> INCORRECT_BLOCKS_BY_TIER = List.of(BlockTags.INCORRECT_FOR_WOODEN_TOOL,
        BlockTags.INCORRECT_FOR_STONE_TOOL,
        BlockTags.INCORRECT_FOR_IRON_TOOL,
        BlockTags.INCORRECT_FOR_DIAMOND_TOOL,
        BlockTags.INCORRECT_FOR_GOLD_TOOL,
        BlockTags.INCORRECT_FOR_NETHERITE_TOOL);
}
