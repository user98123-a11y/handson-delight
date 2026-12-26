package com.pockyl.handson_delight.neoforge;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforgespi.language.IModInfo;
import vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity;
import vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity;
import vectorwing.farmersdelight.common.block.entity.AbstractStoveBlockEntity;
import vectorwing.farmersdelight.common.block.entity.SkilletBlockEntity;
import vectorwing.farmersdelight.common.block.entity.inventory.RecipeWrapper;
import vectorwing.farmersdelight.common.crafting.CookingPotRecipe;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;

import com.pockyl.handson_delight.FarmersDelightContent;
import com.pockyl.handson_delight.KitchenRecipes;
import com.pockyl.handson_delight.platform.Platform;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/**
 * Farmer's Delight Neoforged 1.3.4 for Minecraft 26.4.1 uses NeoForge's transfer API,
 * rather than the legacy IItemHandler API used by older releases.
 */
public final class NeoForgePlatform implements Platform {
    @Override
    public ItemStack getItem(CookingPotBlockEntity pot, int slot) {
        return stack(pot.getInventory(), slot);
    }

    @Override
    public void setItem(CookingPotBlockEntity pot, int slot, ItemStack stack) {
        set(pot.getInventory(), slot, stack);
    }

    @Override
    public Optional<RecipeHolder<CookingPotRecipe>> findRecipe(Level level, List<ItemStack> items) {
        return KitchenRecipes.find(level, ModRecipeTypes.COOKING.get(), new RecipeWrapper(slots(items)));
    }

    @Override
    public boolean makes(Level level, CookingPotRecipe recipe, List<ItemStack> items) {
        return recipe.matches(new RecipeWrapper(slots(items)), level);
    }

    @Override
    public ItemStack cooked(Level level, CookingPotRecipe recipe, List<ItemStack> items) {
        return recipe.assemble(new RecipeWrapper(slots(items)));
    }

    /** A copy of the pot's six input slots, with no meal or container slots included. */
    private static ItemStacksResourceHandler slots(List<ItemStack> items) {
        ItemStacksResourceHandler slots = new ItemStacksResourceHandler(CookingPotBlockEntity.INVENTORY_SIZE);
        for (int i = 0; i < Math.min(items.size(), CookingPotBlockEntity.MEAL_DISPLAY_SLOT); i++) {
            set(slots, i, items.get(i).copy());
        }
        return slots;
    }

    private static ItemStack stack(ItemStacksResourceHandler handler, int slot) {
        return handler.getResource(slot).toStack(handler.getAmountAsInt(slot));
    }

    private static void set(ItemStacksResourceHandler handler, int slot, ItemStack stack) {
        handler.set(slot, stack.isEmpty() ? ItemResource.EMPTY : ItemResource.of(stack), stack.getCount());
    }

    @Override
    public List<RecipeHolder<CookingPotRecipe>> cookingRecipes(Level level) {
        return KitchenRecipes.all(level, ModRecipeTypes.COOKING.get());
    }

    @Override
    public ItemStack getItem(CuttingBoardBlockEntity board) {
        return stack(board.getInventory(), 0);
    }

    @Override
    public void setItem(CuttingBoardBlockEntity board, ItemStack stack) {
        set(board.getInventory(), 0, stack);
    }

    @Override
    public void setItem(SkilletBlockEntity skillet, ItemStack stack) {
        set(skillet.getInventory(), 0, stack);
    }

    @Override
    public ItemStack handlerItem(Object handler, int slot) {
        return stack((ItemStacksResourceHandler) handler, slot);
    }

    @Override
    public void setHandlerItem(Object handler, int slot, ItemStack stack) {
        set((ItemStacksResourceHandler) handler, slot, stack);
    }

    @Override
    public ItemStack getItem(AbstractStoveBlockEntity stove, int slot) {
        return stack(stove.getItems(), slot);
    }

    @Override
    public void setItem(AbstractStoveBlockEntity stove, int slot, ItemStack stack) {
        set(stove.getItems(), slot, stack);
    }

    @Override
    public boolean isLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public boolean isFarmersDelightAddon(String modId) {
        return ModList.get().getModContainerById(modId)
                .map(mod -> mod.getModInfo().getDependencies().stream()
                        .anyMatch(dependency -> dependency.getType() == IModInfo.DependencyType.REQUIRED
                                && dependency.getModId().equals(FarmersDelightContent.MOD_ID)))
                .orElse(false);
    }

    @Override
    public void sendBoardDishes(ServerPlayer player) {
        NeoForgeNetwork.send(player);
    }

    @Override
    public boolean hasThisMod(ServerPlayer player) {
        return player instanceof FakePlayer || player.connection == null || NeoForgeNetwork.present(player);
    }

    @Override
    public boolean hasBoard(ServerPlayer player) {
        return player instanceof FakePlayer || player.connection == null || NeoForgeNetwork.hasBoard(player);
    }

    @Override
    public Path configDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    /** NeoForge's ingredients, Farmer's Delight's item ability among them, test themselves. */
    @Override
    public Ingredient unwrap(Ingredient ingredient) {
        return ingredient;
    }

    /** Extra Delight's classes are touched only once it is known to be there. */
    @Override
    public com.pockyl.handson_delight.station.KitchenEdVat.Access edVats() {
        return isLoaded(com.pockyl.handson_delight.station.KitchenEdVat.MOD_ID) ? EdVats.INSTANCE : null;
    }
}
