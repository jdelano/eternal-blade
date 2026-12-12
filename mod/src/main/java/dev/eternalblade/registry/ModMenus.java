package dev.eternalblade.registry;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.fold.FoldGateMenu;
import dev.eternalblade.forge.EternalForgeMenu;
import dev.eternalblade.furnace.EterniumFurnaceMenu;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, EternalBlade.MODID);

    public static final Supplier<MenuType<EternalForgeMenu>> ETERNAL_FORGE = MENUS.register("eternal_forge",
            () -> new MenuType<>(EternalForgeMenu::new, FeatureFlags.VANILLA_SET));

    public static final Supplier<MenuType<FoldGateMenu>> FOLD_GATE = MENUS.register("fold_gate",
            () -> new MenuType<>(FoldGateMenu::new, FeatureFlags.VANILLA_SET));

    public static final Supplier<MenuType<EterniumFurnaceMenu>> ETERNIUM_FURNACE = MENUS.register("eternium_furnace",
            () -> IMenuTypeExtension.create((id, inventory, data) -> new EterniumFurnaceMenu(id, inventory.player.level(), data.readBlockPos(),
                    inventory, inventory.player)));

    private ModMenus() {}
}
