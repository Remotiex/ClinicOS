package com.remotiex.clinicos.service.ex.util;

import java.util.Locale;
import java.util.function.Predicate;

/**
 * URL-slug generation. Falls back to "clinic" for non-latin (e.g. Arabic) names, then de-duplicates
 * against a caller-supplied existence check.
 */
public final class SlugUtilEx {

    private SlugUtilEx() {}

    public static String generateUniqueSlug(String name, Predicate<String> exists) {
        String base = slugify(name);
        if (base.isBlank()) {
            base = "clinic";
        }
        String slug = base;
        int suffix = 1;
        while (exists.test(slug)) {
            suffix++;
            slug = base + "-" + suffix;
        }
        return slug;
    }

    public static String slugify(String value) {
        return value
            .toLowerCase(Locale.ROOT)
            .trim()
            .replaceAll("[^a-z0-9\\s-]", "")
            .replaceAll("\\s+", "-")
            .replaceAll("-{2,}", "-")
            .replaceAll("^-|-$", "");
    }
}
