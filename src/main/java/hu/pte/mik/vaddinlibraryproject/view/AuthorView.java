package hu.pte.mik.vaddinlibraryproject.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import hu.pte.mik.vaddinlibraryproject.dto.AuthorDTO;
import hu.pte.mik.vaddinlibraryproject.service.AuthorService;
import jakarta.annotation.security.PermitAll;

@Route(value = "authors", layout = MainLayout.class)
@PageTitle("authors.title")
@PermitAll
public class AuthorView extends VerticalLayout {

    private final AuthorService authorService;
    private final Grid<AuthorDTO> grid = new Grid<>(AuthorDTO.class, false);

    private final TextField nameField = new TextField(getTranslation("authors.name"));
    private final TextArea biographyField = new TextArea(getTranslation("authors.biography"));
    private final Button saveButton = new Button(getTranslation("common.save"));
    private final Button cancelButton = new Button(getTranslation("common.cancel"));

    private AuthorDTO currentAuthor;

    public AuthorView(AuthorService authorService) {
        this.authorService = authorService;

        setSizeFull();
        configureGrid();
        configureForm();

        add(getToolbar(), grid, getFormLayout());
        updateList();
    }

    private void configureGrid() {
        grid.addColumn(AuthorDTO::id).setHeader(getTranslation("authors.id")).setAutoWidth(true);
        grid.addColumn(AuthorDTO::name).setHeader(getTranslation("authors.name")).setAutoWidth(true);
        grid.addColumn(AuthorDTO::biography).setHeader(getTranslation("authors.biography"));

        grid.asSingleSelect().addValueChangeListener(event -> editAuthor(event.getValue()));
    }

    private void configureForm() {
        nameField.setRequired(true);
        biographyField.setHeight("150px");

        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        saveButton.addClickListener(e -> save());

        cancelButton.addClickListener(e -> cancel());

        setFormVisible(false);
    }

    private HorizontalLayout getToolbar() {
        Button addButton = new Button(getTranslation("authors.add"));
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addButton.addClickListener(e -> addAuthor());

        HorizontalLayout toolbar = new HorizontalLayout(addButton);
        return toolbar;
    }

    private VerticalLayout getFormLayout() {
        HorizontalLayout buttons = new HorizontalLayout(saveButton, cancelButton);
        VerticalLayout form = new VerticalLayout(nameField, biographyField, buttons);
        form.setVisible(false);
        return form;
    }

    private void addAuthor() {
        grid.asSingleSelect().clear();
        currentAuthor = null;
        nameField.clear();
        biographyField.clear();
        setFormVisible(true);
    }

    private void editAuthor(AuthorDTO author) {
        if (author == null) {
            setFormVisible(false);
        } else {
            currentAuthor = author;
            nameField.setValue(author.name());
            biographyField.setValue(author.biography() != null ? author.biography() : "");
            setFormVisible(true);
        }
    }

    private void save() {
        try {
            if (currentAuthor == null) {
                AuthorDTO newAuthor = new AuthorDTO(null, nameField.getValue(), biographyField.getValue());
                authorService.create(newAuthor);
            } else {
                AuthorDTO updatedAuthor = new AuthorDTO(currentAuthor.id(), nameField.getValue(), biographyField.getValue());
                authorService.edit(currentAuthor.id(), updatedAuthor);
            }
            updateList();
            cancel();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void cancel() {
        grid.asSingleSelect().clear();
        currentAuthor = null;
        nameField.clear();
        biographyField.clear();
        setFormVisible(false);
    }

    private void setFormVisible(boolean visible) {
        getFormLayout().setVisible(visible);
    }

    private void updateList() {
        grid.setItems(authorService.listAllAuthors());
    }
}
