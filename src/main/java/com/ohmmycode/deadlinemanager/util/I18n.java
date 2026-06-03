package com.ohmmycode.deadlinemanager.util;

import com.ohmmycode.deadlinemanager.model.DeadlineCategory;
import com.ohmmycode.deadlinemanager.model.DeadlineComputedState;
import com.ohmmycode.deadlinemanager.model.DeadlinePriority;
import com.ohmmycode.deadlinemanager.model.DeadlineStatus;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

/**
 * Tiny localization helper backed by {@code i18n/messages*.properties}.
 *
 * <p>Loaded with a no-fallback {@link ResourceBundle.Control} so that an "en" request
 * resolves to the base bundle and never silently falls back to the JVM default locale
 * (which on this machine is tr_TR) for missing keys.
 */
public final class I18n {

    public static final String EN = "en";
    public static final String TR = "tr";

    private static final String BUNDLE = "i18n.messages";
    private static final ResourceBundle.Control NO_FALLBACK =
            ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES);

    private static volatile Locale locale = Locale.ENGLISH;
    private static volatile ResourceBundle bundle = ResourceBundle.getBundle(BUNDLE, locale, NO_FALLBACK);

    private I18n() {
    }

    /** Switch the active language. Accepts "tr" or "en" (anything else falls back to English). */
    public static synchronized void setLanguage(String code) {
        locale = TR.equalsIgnoreCase(code) ? Locale.forLanguageTag(TR) : Locale.ENGLISH;
        bundle = ResourceBundle.getBundle(BUNDLE, locale, NO_FALLBACK);
    }

    public static Locale locale() {
        return locale;
    }

    public static String languageCode() {
        return TR.equals(locale.getLanguage()) ? TR : EN;
    }

    public static String t(String key) {
        try {
            return bundle.getString(key);
        } catch (MissingResourceException e) {
            return key;
        }
    }

    public static String t(String key, Object... args) {
        String pattern = t(key);
        if (args == null || args.length == 0) {
            return pattern;
        }
        return new MessageFormat(pattern, locale).format(args);
    }

    /** Picks the {@code .one}/{@code .other} variant of a plural key based on count. */
    public static String plural(String baseKey, long count) {
        return t(baseKey + (count == 1 ? ".one" : ".other"), count);
    }

    public static String category(DeadlineCategory category) {
        return category == null ? "" : t("category." + category.name());
    }

    public static String priority(DeadlinePriority priority) {
        return priority == null ? "" : t("priority." + priority.name());
    }

    public static String status(DeadlineStatus status) {
        return status == null ? "" : t("status." + status.name());
    }

    public static String state(DeadlineComputedState state) {
        return state == null ? "" : t("state." + state.name());
    }
}
