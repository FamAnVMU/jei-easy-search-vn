package com.jeivnsearch;

import mezz.jei.common.search.LuceneSearchStorage;
import mezz.jei.common.util.Translator;
import mezz.jei.gui.search.SearchTokenizer;
import mezz.jei.gui.search.Token;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VietnameseNormalizerTest {

    @Test
    void handlesNullEmptyAndAsciiFastPath() {
        assertEquals("", VietnameseNormalizer.removeAccents(null));
        assertEquals("", VietnameseNormalizer.removeAccents(""));

        String ascii = "diamond sword 123 !@#";
        assertSame(ascii, VietnameseNormalizer.removeAccents(ascii));
    }

    @Test
    void normalizesVietnameseAccentsAndDWithStroke() {
        assertEquals("Kiem Sat", VietnameseNormalizer.removeAccents("Kiếm Sắt"));
        assertEquals("Da Cuoi", VietnameseNormalizer.removeAccents("Đá Cuội"));
        assertEquals("Duoc", VietnameseNormalizer.removeAccents("Đuốc"));
        assertEquals("Tao Vang", VietnameseNormalizer.removeAccents("Táo Vàng"));
        assertEquals("kiem sat", VietnameseNormalizer.removeAccents("kiếm sắt"));
        assertEquals("da cuoi", VietnameseNormalizer.removeAccents("đá cuội"));
    }

    @Test
    void preservesNumbersPunctuationJeiPrefixesAndOtherUnicode() {
        assertEquals("@minecraft #planks $sat thuong -da kiem|riu",
                VietnameseNormalizer.removeAccents("@minecraft #planks $sát thương -đá kiếm|rìu"));
        assertEquals("123_abc-456!", VietnameseNormalizer.removeAccents("123_abc-456!"));
        assertEquals("鉄の剣 ⚔", VietnameseNormalizer.removeAccents("鉄の剣 ⚔"));
    }

    @Test
    void luceneSearchStorageAndTokenizerMatchAccentedAndUnaccentedQueries() {
        Translator.setLocaleSupplier(() -> Locale.forLanguageTag("vi-VN"));
        try {
            List<String> displayNames = List.of(
                    "Kiếm Sắt",
                    "Đá Cuội",
                    "Đuốc",
                    "Táo Vàng",
                    "Diamond Sword",
                    "Cúp Thép Nóng"
            );

            LuceneSearchStorage<String> storage = new LuceneSearchStorage<>();
            for (String originalName : displayNames) {
                storage.put(normalizeLikeMixin(originalName), originalName);
            }

            assertTrue(search(storage, "kiem sat").contains("Kiếm Sắt"));
            assertTrue(search(storage, "kiếm sắt").contains("Kiếm Sắt"));
            assertTrue(search(storage, "KIEM SAT").contains("Kiếm Sắt"));
            assertTrue(search(storage, "kiem").contains("Kiếm Sắt"));
            assertTrue(search(storage, "kiem   sat").contains("Kiếm Sắt"));

            assertTrue(search(storage, "da cuoi").contains("Đá Cuội"));
            assertTrue(search(storage, "duoc").contains("Đuốc"));
            assertTrue(search(storage, "tao vang").contains("Táo Vàng"));
            assertTrue(search(storage, "diamond sword").contains("Diamond Sword"));
            assertTrue(search(storage, "cup thep").contains("Cúp Thép Nóng"));

            assertFalse(search(storage, "kiem sat").contains("Đuốc"));
            assertTrue(search(storage, "").isEmpty());
        } finally {
            Translator.setLocaleSupplier(() -> Locale.ROOT);
        }
    }

    private static String normalizeLikeMixin(String input) {
        return VietnameseNormalizer.removeAccents(Translator.toLowercaseWithLocale(input));
    }

    private static Set<String> search(LuceneSearchStorage<String> storage, String query) {
        String normalizedQuery = normalizeLikeMixin(query);
        List<Token> tokens = SearchTokenizer.tokenize(normalizedQuery);
        if (tokens.isEmpty()) {
            return Set.of();
        }
        Set<String> intersection = null;
        for (Token token : tokens) {
            if (token.operator() || token.isEmpty()) {
                continue;
            }
            Set<String> matches = new HashSet<>();
            storage.getSearchResults(token.text(), matches::addAll);
            if (intersection == null) {
                intersection = matches;
            } else {
                intersection.retainAll(matches);
            }
        }
        return intersection == null ? Set.of() : intersection;
    }
}
