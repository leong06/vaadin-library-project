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
import hu.pte.mik.vaddinlibraryproject.dto.CategoryDTO;
import hu.pte.mik.vaddinlibraryproject.service.CategoryService;
import jakarta.annotation.security.PermitAll;

@Route(value = "categories", layout = MainLayout.class)
@PageTitle("categories.title")
@PermitAll
public class CategoryView extends VerticalLayout {

    private final CategoryService categoryService;
    private final Grid<CategoryDTO> grid = new Grid<>(CategoryDTO.class, false);

    private final TextField nameField = new TextField(getTranslation("categories.name"));
    private final TextArea descriptionField = new TextArea(getTranslation("categories.description"));
    private final Button saveButton = new Button(getTranslation("common.save"));
    private final Button cancelButton = new Button(getTranslation("common.cancel"));

    private CategoryDTO currentCategory;

    public CategoryView(CategoryService categoryService) {
        this.categoryService = categoryService;

        setSizeFull();
        configureGrid();
        configureForm();

        add(getToolbar(), grid, getFormLayout());
        updateList();
    }

    private void configureGrid() {
        grid.addColumn(CategoryDTO::id).setHeader(getTranslation("categories.id")).setAutoWidth(true);
        grid.addColumn(CategoryDTO::name).setHeader(getTranslation("categories.name")).setAutoWidth(true);
        grid.addColumn(CategoryDTO::description).setHeader(getTranslation("categories.description"));

        grid.asSingleSelect().addValueChangeListener(event -> editCategory(event.getValue()));
    }

    private void configureForm() {
        nameField.setRequired(true);
        descriptionField.setHeight("100px");

        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        saveButton.addClickListener(e -> save());

        cancelButton.addClickListener(e -> cancel());
    }

    private HorizontalLayout getToolbar() {
        Button addButton = new Button(getTranslation("categories.add"));
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addButton.addClickListener(e -> addCategory());

        return new HorizontalLayout(addButton);
    }

    private VerticalLayout getFormLayout() {
        HorizontalLayout buttons = new HorizontalLayout(saveButton, cancelButton);
        VerticalLayout form = new VerticalLayout(nameField, descriptionField, buttons);
        form.setVisible(false);
        return form;
    }

    private void addCategory() {
        grid.asSingleSelect().clear();
        currentCategory = null;
        nameField.clear();
        descriptionField.clear();
        getFormLayout().setVisible(true);
    }

    private void editCategory(CategoryDTO category) {
        if (category == null) {
            getFormLayout().setVisible(false);
        } else {
            currentCategory = category;
            nameField.setValue(category.name());
            descriptionField.setValue(category.description() != null ? category.description() : "");
            getFormLayout().setVisible(true);
        }
    }

    private void save() {
        try {
            if (currentCategory == null) {
                CategoryDTO newCategory = new CategoryDTO(null, nameField.getValue(), descriptionField.getValue());
                categoryService.create(newCategory);
            } else {
                CategoryDTO updatedCategory = new CategoryDTO(currentCategory.id(), nameField.getValue(), descriptionField.getValue());
                categoryService.edit(currentCategory.id(), updatedCategory);
            }
            updateList();
            cancel();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void cancel() {
        grid.asSingleSelect().clear();
        currentCategory = null;
        nameField.clear();
        descriptionField.clear();
        getFormLayout().setVisible(false);
    }

    private void updateList() {
        grid.setItems(categoryService.listAllCategories());
    }
}
