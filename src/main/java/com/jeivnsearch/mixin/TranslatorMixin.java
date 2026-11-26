package com.jeivnsearch.mixin;

import com.jeivnsearch.VietnameseNormalizer;
import mezz.jei.common.util.Translator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Strips Vietnamese diacritics from JEI's shared search normalization helper for both indexing and querying.
 */
@Mixin(value = Translator.class, remap = false)
public abstract class TranslatorMixin {
    @Inject(method = "toLowercaseWithLocale", at = @At("RETURN"), cancellable = true)
    private static void jeiVnSearch$normalizeVietnamese(String string, CallbackInfoReturnable<String> cir) {
        String result = cir.getReturnValue();
        String normalized = VietnameseNormalizer.removeAccents(result);
        if (!normalized.equals(result)) {
            cir.setReturnValue(normalized);
        }
    }
}
