package dev.eriksonn.aeronautics.content.items;

import com.zurrtum.create.content.equipment.goggles.GogglesItem;
import dev.eriksonn.aeronautics.Aeronautics;
import dev.eriksonn.aeronautics.index.AeroItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;

import java.util.Map;

public class AviatorsGogglesItem extends Item {

	private static final ArmorMaterial MATERIAL = new ArmorMaterial(
			0,
			Map.of(ArmorType.HELMET, 1),
			15,
			SoundEvents.ARMOR_EQUIP_LEATHER,
			0.0f,
			0.0f,
			ItemTags.REPAIRS_LEATHER_ARMOR,
			ResourceKey.create(EquipmentAssets.ROOT_ID, Aeronautics.path("aviators_goggles")));

	public AviatorsGogglesItem(final Properties properties) {
		// Properties#humanoidArmor would also make them wear out
		super(properties
				.attributes(MATERIAL.createAttributes(ArmorType.HELMET))
				.enchantable(MATERIAL.enchantmentValue())
				.component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.HEAD)
						.setEquipSound(MATERIAL.equipSound())
						.setAsset(MATERIAL.assetId())
						.build()));

		GogglesItem.addIsWearingPredicate(player -> AeroItems.AVIATORS_GOGGLES.isIn(player.getItemBySlot(EquipmentSlot.HEAD)));
	}
}
