package dev.nihad.wonderburger;

import net.fabricmc.api.ModInitializer;
import net.minecraft.item.FoodComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;

public class WonderBurgerMod implements ModInitializer {
    public static Item WONDER_BURGER;

    @Override
    public void onInitialize() {
        FoodComponent food = new FoodComponent.Builder().hunger(10).saturationModifier(1.2F).alwaysEdible().build();
        WONDER_BURGER = Registry.register(Registry.ITEM, new Identifier("wonder_burger", "wonder_burger"),
                new WonderBurgerItem(new Item.Settings().group(ItemGroup.FOOD).food(food).maxCount(16)));
    }
}
