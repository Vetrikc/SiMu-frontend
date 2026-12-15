package org.simu.client.api;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

/**
 * Turns machine error codes from the backend into a localized human sentence.
 * The text lives in {@code messages_ru.properties} / {@code messages_en.properties}.
 */
@Component
public class Messages {

    private final MessageSource messageSource;

    public Messages(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    /**
     * Localized UI text for a message key, used for flash notifications.
     */
    public String text(String key, Object... args) {
        return messageSource.getMessage(key, args, key, LocaleContextHolder.getLocale());
    }

    public String humanize(String code, String fallback) {
        if (code != null) {
            String key = "error." + code;
            String localized = messageSource.getMessage(key, null, null, LocaleContextHolder.getLocale());
            if (localized != null && !localized.isBlank()) {
                return localized;
            }
        }
        if (fallback != null && !fallback.isBlank()) {
            return fallback;
        }
        return messageSource.getMessage("error.generic", null, "Something went wrong",
                LocaleContextHolder.getLocale());
    }
}
