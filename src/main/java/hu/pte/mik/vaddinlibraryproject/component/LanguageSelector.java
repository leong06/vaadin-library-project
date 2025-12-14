package hu.pte.mik.vaddinlibraryproject.component;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.server.VaadinSession;

import java.util.Locale;

public class LanguageSelector extends ComboBox<Locale> {

    private static final String LOCALE_SESSION_ATTRIBUTE = "locale";

    public LanguageSelector() {
        setItems(new Locale("en"), new Locale("hu"));

        // Get locale from session or use default
        Locale currentLocale = (Locale) VaadinSession.getCurrent().getAttribute(LOCALE_SESSION_ATTRIBUTE);
        if (currentLocale == null) {
            currentLocale = new Locale("en");
            VaadinSession.getCurrent().setAttribute(LOCALE_SESSION_ATTRIBUTE, currentLocale);
        }
        UI.getCurrent().setLocale(currentLocale);
        setValue(currentLocale);

        setItemLabelGenerator(locale -> {
            if (locale.getLanguage().equals("en")) {
                return "English";
            } else if (locale.getLanguage().equals("hu")) {
                return "Magyar";
            }
            return locale.getDisplayLanguage();
        });

        addValueChangeListener(event -> {
            if (event.getValue() != null && !event.getValue().equals(event.getOldValue())) {
                Locale newLocale = event.getValue();
                VaadinSession.getCurrent().setAttribute(LOCALE_SESSION_ATTRIBUTE, newLocale);
                UI.getCurrent().setLocale(newLocale);
                UI.getCurrent().getPage().reload();
            }
        });

        setWidth("120px");
    }
}
