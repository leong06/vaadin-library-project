package hu.pte.mik.vaddinlibraryproject.view;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.spring.security.AuthenticationContext;
import hu.pte.mik.vaddinlibraryproject.component.LanguageSelector;

import static hu.pte.mik.vaddinlibraryproject.i18n.TranslationUtil.getTranslation;

public class MainLayout extends AppLayout {

    private final AuthenticationContext authenticationContext;

    public MainLayout(AuthenticationContext authenticationContext) {
        this.authenticationContext = authenticationContext;
        createHeader();
        createDrawer();
    }

    private void createHeader() {
        H1 logo = new H1(getTranslation("app.title"));
        logo.getStyle().set("font-size", "var(--lumo-font-size-l)")
                .set("margin", "0");

        LanguageSelector languageSelector = new LanguageSelector();

        Button logout = new Button(getTranslation("nav.logout"), click ->
                authenticationContext.logout());

        HorizontalLayout header = new HorizontalLayout(new DrawerToggle(), logo, languageSelector, logout);
        header.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        header.expand(logo);
        header.setWidthFull();
        header.addClassNames("py-0", "px-m");

        addToNavbar(header);
    }

    private void createDrawer() {
        RouterLink booksLink = new RouterLink(getTranslation("nav.books"), BookView.class);
        RouterLink authorsLink = new RouterLink(getTranslation("nav.authors"), AuthorView.class);
        RouterLink categoriesLink = new RouterLink(getTranslation("nav.categories"), CategoryView.class);
        RouterLink membersLink = new RouterLink(getTranslation("nav.members"), MemberView.class);
        RouterLink borrowingsLink = new RouterLink(getTranslation("nav.borrowings"), BorrowingView.class);

        VerticalLayout drawerLayout = new VerticalLayout(
                booksLink,
                authorsLink,
                categoriesLink,
                membersLink,
                borrowingsLink
        );
        drawerLayout.setPadding(true);

        addToDrawer(drawerLayout);
    }
}
