package hu.pte.mik.vaddinlibraryproject.i18n;

import com.vaadin.flow.component.UI;

public class TranslationUtil {

    public static String getTranslation(String key) {
        return UI.getCurrent().getTranslation(key);
    }

    public static String getTranslation(String key, Object... params) {
        return UI.getCurrent().getTranslation(key, params);
    }
}
