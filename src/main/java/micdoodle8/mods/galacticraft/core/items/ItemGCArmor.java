/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import java.util.Map;

import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.neoforged.neoforge.event.AnvilUpdateEvent;

public abstract class ItemGCArmor extends Item implements ISortableItem, GCRarity
{
    protected ItemGCArmor(Properties properties)
    {
        super(properties);
    }

    protected static ArmorMaterial material(String namespace, String asset, int durability, int enchantability,
        float toughness, int boots, int leggings, int chestplate, int helmet)
    {
        return new ArmorMaterial(durability, Map.of(ArmorType.BOOTS, boots, ArmorType.LEGGINGS, leggings,
            ArmorType.CHESTPLATE, chestplate, ArmorType.HELMET, helmet), enchantability, SoundEvents.ARMOR_EQUIP_IRON,
            toughness, 0.0F, GCToolMaterials.NO_REPAIR_INGREDIENTS, equipmentAsset(namespace, asset));
    }

    protected static ResourceKey<EquipmentAsset> equipmentAsset(String namespace, String name)
    {
        return ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(namespace, name));
    }

    protected abstract boolean isRepairIngredient(ItemStack ingredient);

    @Override
    public Component getName(ItemStack stack)
    {
        return Component.translatable(GCItemData.legacyItemKey(this) + ".name");
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta)
    {
        return EnumSortCategoryItem.ARMOR;
    }

    public static void onAnvilUpdate(AnvilUpdateEvent event)
    {
        ItemStack armor = event.getLeft();
        ItemStack ingredient = event.getRight();
        if (!(armor.getItem() instanceof ItemGCArmor item) || ingredient.isEmpty()
            || !armor.isDamaged() || !item.isRepairIngredient(ingredient))
        {
            return;
        }

        int durabilityPerIngredient = armor.getMaxDamage() / 4;
        if (durabilityPerIngredient == 0)
        {
            return;
        }
        int damage = armor.getDamageValue();
        int materialCost = Math.min(ingredient.getCount(), Math.ceilDiv(damage, durabilityPerIngredient));
        ItemStack repaired = armor.copy();
        repaired.setDamageValue((int) Math.max(0L, damage - (long) materialCost * durabilityPerIngredient));

        long cost = (long) event.getXpCost() + materialCost;
        String name = event.getName();
        if (name != null && !name.isBlank() && !name.equals(armor.getHoverName().getString()))
        {
            repaired.set(DataComponents.CUSTOM_NAME, Component.literal(name));
            cost++;
        }
        else if ((name == null || name.isBlank()) && armor.has(DataComponents.CUSTOM_NAME))
        {
            repaired.remove(DataComponents.CUSTOM_NAME);
            cost++;
        }

        if (cost >= 40 && !event.getPlayer().getAbilities().instabuild)
        {
            return;
        }
        int priorWork = Math.max(armor.getOrDefault(DataComponents.REPAIR_COST, 0),
            ingredient.getOrDefault(DataComponents.REPAIR_COST, 0));
        repaired.set(DataComponents.REPAIR_COST, AnvilMenu.calculateIncreasedRepairCost(priorWork));
        event.setOutput(repaired);
        event.setXpCost((int) Math.min(cost, Integer.MAX_VALUE));
        event.setMaterialCost(materialCost);
    }
}
