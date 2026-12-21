package dev.eternalblade.mixin.compat.sfm;

import java.util.stream.Stream;
import mekanism.api.chemical.ChemicalStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Super Factory Manager 4.34.0 was built against a Mekanism whose {@code ChemicalStack} has {@code amount()} and
 * {@code tags()}; the pack's Modern Mekanism 10.8.6 calls them {@code getAmount()} and has the tags on the chemical's
 * holder. Every other Mekanism call SFM makes is there. So the first time a Factory Manager's program moved a chemical
 * it threw {@code NoSuchMethodError} and crashed the server (John's family's fuel line, chapter 6). These two redirects,
 * in the only class that calls them, put the calls where Modern Mekanism has them.
 */
@Pseudo
@Mixin(targets = "ca.teamdman.sfm.common.resourcetype.ChemicalResourceType")
public abstract class ChemicalResourceTypeMixin {
    @Redirect(method = "getAmount(Lmekanism/api/chemical/ChemicalStack;)J",
            at = @At(value = "INVOKE", target = "Lmekanism/api/chemical/ChemicalStack;amount()J"))
    private long eternalblade$amount(ChemicalStack stack) {
        return stack.getAmount();
    }

    @Redirect(method = "getTagsForStack(Lmekanism/api/chemical/ChemicalStack;)Ljava/util/stream/Stream;",
            at = @At(value = "INVOKE", target = "Lmekanism/api/chemical/ChemicalStack;tags()Ljava/util/stream/Stream;"))
    private Stream<?> eternalblade$tags(ChemicalStack stack) {
        return stack.getChemicalHolder().tags();
    }
}
