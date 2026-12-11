package dev.eternalblade.registry;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.fold.FoldGateMenu;
import dev.eternalblade.forge.EternalForgeMenu;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, EternalBlade.MODID);

    public static final Supplier<MenuType<EternalForgeMenu>> ETERNAL_FORGE = MENUS.register("eternal_forge",
            () -> new MenuType<>(EternalForgeMenu::new, FeatureFlags.VANILLA_SET));

    public static final Supplier<MenuType<FoldGateMenu>> FOLD_GATE = MENUS.register("fold_gate",
            () -> new MenuType<>(FoldGateMenu::new, FeatureFlags.VANILLA_SET));

    private ModMenus() {}
}
