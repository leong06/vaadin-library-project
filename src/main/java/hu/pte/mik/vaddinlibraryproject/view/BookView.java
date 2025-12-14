package hu.pte.mik.vaddinlibraryproject.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import hu.pte.mik.vaddinlibraryproject.dto.AuthorDTO;
import hu.pte.mik.vaddinlibraryproject.dto.BookDTO;
import hu.pte.mik.vaddinlibraryproject.dto.CategoryDTO;
import hu.pte.mik.vaddinlibraryproject.service.AuthorService;
import hu.pte.mik.vaddinlibraryproject.service.BookService;
import hu.pte.mik.vaddinlibraryproject.service.CategoryService;
import jakarta.annotation.security.PermitAll;

import java.util.stream.Collectors;

import static hu.pte.mik.vaddinlibraryproject.i18n.TranslationUtil.getTranslation;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Books | Library Management")
@PermitAll
public class BookView extends VerticalLayout {

    private final BookService bookService;
    private final CategoryService categoryService;
    private final AuthorService authorService;
    private final Grid<BookDTO> grid = new Grid<>(BookDTO.class, false);

    private final TextField titleField = new TextField(getTranslation("books.title.field"));
    private final TextField isbnField = new TextField(getTranslation("books.isbn"));
    private final IntegerField publishYearField = new IntegerField(getTranslation("books.publishYear"));
    private final IntegerField totalCopiesField = new IntegerField(getTranslation("books.totalCopies"));
    private final ComboBox<CategoryDTO> categoryComboBox = new ComboBox<>(getTranslation("books.category"));
    private final MultiSelectComboBox<AuthorDTO> authorsComboBox = new MultiSelectComboBox<>(getTranslation("books.authors"));
    private final Button saveButton = new Button(getTranslation("common.save"));
    private final Button cancelButton = new Button(getTranslation("common.cancel"));

    private BookDTO currentBook;

    public BookView(BookService bookService, CategoryService categoryService, AuthorService authorService) {
        this.bookService = bookService;
        this.categoryService = categoryService;
        this.authorService = authorService;

        setSizeFull();
        configureGrid();
        configureForm();

        add(getToolbar(), grid, getFormLayout());
        updateList();
    }

    private void configureGrid() {
        grid.addColumn(BookDTO::id).setHeader(getTranslation("books.id")).setAutoWidth(true);
        grid.addColumn(BookDTO::title).setHeader(getTranslation("books.title.field")).setAutoWidth(true);
        grid.addColumn(BookDTO::isbn).setHeader(getTranslation("books.isbn")).setAutoWidth(true);
        grid.addColumn(BookDTO::publishYear).setHeader(getTranslation("books.publishYear")).setAutoWidth(true);
        grid.addColumn(BookDTO::totalCopies).setHeader(getTranslation("books.totalCopies")).setAutoWidth(true);
        grid.addColumn(book -> book.category() != null ? book.category().name() : "").setHeader(getTranslation("books.category")).setAutoWidth(true);
        grid.addColumn(book -> book.authors() != null ?
                book.authors().stream().map(AuthorDTO::name).collect(Collectors.joining(", ")) : "")
                .setHeader(getTranslation("books.authors"));

        grid.asSingleSelect().addValueChangeListener(event -> editBook(event.getValue()));
    }

    private void configureForm() {
        titleField.setRequired(true);
        publishYearField.setMin(1000);
        publishYearField.setMax(2100);
        totalCopiesField.setMin(1);
        totalCopiesField.setValue(1);

        categoryComboBox.setItems(categoryService.listAllCategories());
        categoryComboBox.setItemLabelGenerator(CategoryDTO::name);

        authorsComboBox.setItems(authorService.listAllAuthors());
        authorsComboBox.setItemLabelGenerator(AuthorDTO::name);

        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        saveButton.addClickListener(e -> save());

        cancelButton.addClickListener(e -> cancel());
    }

    private HorizontalLayout getToolbar() {
        Button addButton = new Button(getTranslation("books.add"));
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addButton.addClickListener(e -> addBook());

        return new HorizontalLayout(addButton);
    }

    private VerticalLayout getFormLayout() {
        HorizontalLayout row1 = new HorizontalLayout(titleField, isbnField);
        HorizontalLayout row2 = new HorizontalLayout(publishYearField, totalCopiesField);
        HorizontalLayout buttons = new HorizontalLayout(saveButton, cancelButton);
        VerticalLayout form = new VerticalLayout(row1, row2, categoryComboBox, authorsComboBox, buttons);
        form.setVisible(false);
        return form;
    }

    private void addBook() {
        grid.asSingleSelect().clear();
        currentBook = null;
        clearForm();
        getFormLayout().setVisible(true);
    }

    private void editBook(BookDTO book) {
        if (book == null) {
            getFormLayout().setVisible(false);
        } else {
            currentBook = book;
            titleField.setValue(book.title());
            isbnField.setValue(book.isbn() != null ? book.isbn() : "");
            publishYearField.setValue(book.publishYear());
            totalCopiesField.setValue(book.totalCopies());
            categoryComboBox.setValue(book.category());
            if (book.authors() != null) {
                authorsComboBox.setValue(book.authors().stream().collect(Collectors.toSet()));
            }
            getFormLayout().setVisible(true);
        }
    }

    private void save() {
        try {
            BookDTO bookDTO = new BookDTO(
                    currentBook != null ? currentBook.id() : null,
                    titleField.getValue(),
                    isbnField.getValue(),
                    publishYearField.getValue(),
                    totalCopiesField.getValue(),
                    categoryComboBox.getValue(),
                    authorsComboBox.getValue().stream().toList()
            );

            if (currentBook == null) {
                bookService.create(bookDTO);
            } else {
                bookService.edit(currentBook.id(), bookDTO);
            }
            updateList();
            cancel();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void cancel() {
        grid.asSingleSelect().clear();
        currentBook = null;
        clearForm();
        getFormLayout().setVisible(false);
    }

    private void clearForm() {
        titleField.clear();
        isbnField.clear();
        publishYearField.clear();
        totalCopiesField.setValue(1);
        categoryComboBox.clear();
        authorsComboBox.clear();
    }

    private void updateList() {
        grid.setItems(bookService.listAllBooks());
    }
}
