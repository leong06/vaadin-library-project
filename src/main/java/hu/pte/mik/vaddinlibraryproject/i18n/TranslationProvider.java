package hu.pte.mik.vaddinlibraryproject.i18n;

import com.vaadin.flow.i18n.I18NProvider;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.text.MessageFormat;
import java.util.*;

@Component
public class TranslationProvider implements I18NProvider {

    private static final List<Locale> LOCALES = List.of(
            new Locale("en"),
            new Locale("hu")
    );

    @Override
    public List<Locale> getProvidedLocales() {
        return LOCALES;
    }

    @Override
    public String getTranslation(String key, Locale locale, Object... params) {
        final ResourceBundle resourceBundle = ResourceBundle.getBundle("messages", locale);

        String value;
        try {
            value = resourceBundle.getString(key);
        } catch (MissingResourceException e) {
            LoggerFactory.getLogger(TranslationProvider.class)
                    .warn("Missing translation key: " + key);
            return "!" + key;
        }

        if (params.length > 0) {
            value = MessageFormat.format(value, params);
        }

        return value;
    }
}
