package hu.pte.mik.vaddinlibraryproject.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import hu.pte.mik.vaddinlibraryproject.dto.BookDTO;
import hu.pte.mik.vaddinlibraryproject.dto.BorrowingDTO;
import hu.pte.mik.vaddinlibraryproject.dto.MemberDTO;
import hu.pte.mik.vaddinlibraryproject.entity.BorrowStatus;
import hu.pte.mik.vaddinlibraryproject.service.BookService;
import hu.pte.mik.vaddinlibraryproject.service.BorrowingService;
import hu.pte.mik.vaddinlibraryproject.service.MemberService;
import jakarta.annotation.security.PermitAll;

@Route(value = "borrowings", layout = MainLayout.class)
@PageTitle("borrowings.title")
@PermitAll
public class BorrowingView extends VerticalLayout {

    private final BorrowingService borrowingService;
    private final BookService bookService;
    private final MemberService memberService;
    private final Grid<BorrowingDTO> grid = new Grid<>(BorrowingDTO.class, false);

    private final ComboBox<BookDTO> bookComboBox = new ComboBox<>(getTranslation("borrowings.book"));
    private final ComboBox<MemberDTO> memberComboBox = new ComboBox<>(getTranslation("borrowings.member"));
    private final DatePicker borrowDateField = new DatePicker(getTranslation("borrowings.borrowDate"));
    private final DatePicker dueDateField = new DatePicker(getTranslation("borrowings.dueDate"));
    private final DatePicker returnDateField = new DatePicker(getTranslation("borrowings.returnDate"));
    private final ComboBox<BorrowStatus> statusComboBox = new ComboBox<>(getTranslation("borrowings.status"));
    private final Button saveButton = new Button(getTranslation("common.save"));
    private final Button returnButton = new Button(getTranslation("borrowings.return"));
    private final Button cancelButton = new Button(getTranslation("common.cancel"));

    private BorrowingDTO currentBorrowing;

    public BorrowingView(BorrowingService borrowingService, BookService bookService, MemberService memberService) {
        this.borrowingService = borrowingService;
        this.bookService = bookService;
        this.memberService = memberService;

        setSizeFull();
        configureGrid();
        configureForm();

        add(getToolbar(), grid, getFormLayout());
        updateList();
    }

    private void configureGrid() {
        grid.addColumn(BorrowingDTO::id).setHeader(getTranslation("borrowings.id")).setAutoWidth(true);
        grid.addColumn(b -> b.book() != null ? b.book().title() : "").setHeader(getTranslation("borrowings.book")).setAutoWidth(true);
        grid.addColumn(b -> b.member() != null ? b.member().name() : "").setHeader(getTranslation("borrowings.member")).setAutoWidth(true);
        grid.addColumn(BorrowingDTO::borrowDate).setHeader(getTranslation("borrowings.borrowDate")).setAutoWidth(true);
        grid.addColumn(BorrowingDTO::dueDate).setHeader(getTranslation("borrowings.dueDate")).setAutoWidth(true);
        grid.addColumn(BorrowingDTO::returnDate).setHeader(getTranslation("borrowings.returnDate")).setAutoWidth(true);
        grid.addColumn(BorrowingDTO::status).setHeader(getTranslation("borrowings.status")).setAutoWidth(true);
        grid.addColumn(b -> b.overdue() ? getTranslation("status.yes") : getTranslation("status.no")).setHeader(getTranslation("borrowings.overdue")).setAutoWidth(true);

        grid.asSingleSelect().addValueChangeListener(event -> editBorrowing(event.getValue()));
    }

    private void configureForm() {
        bookComboBox.setItems(bookService.listAllBooks());
        bookComboBox.setItemLabelGenerator(BookDTO::title);
        bookComboBox.setRequired(true);

        memberComboBox.setItems(memberService.listAllMembers());
        memberComboBox.setItemLabelGenerator(MemberDTO::name);
        memberComboBox.setRequired(true);

        borrowDateField.setRequired(true);
        dueDateField.setRequired(true);

        statusComboBox.setItems(BorrowStatus.values());
        statusComboBox.setValue(BorrowStatus.ACTIVE);

        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        saveButton.addClickListener(e -> save());

        returnButton.addThemeVariants(ButtonVariant.LUMO_SUCCESS);
        returnButton.addClickListener(e -> returnBook());
        returnButton.setVisible(false);

        cancelButton.addClickListener(e -> cancel());
    }

    private HorizontalLayout getToolbar() {
        Button addButton = new Button(getTranslation("borrowings.new"));
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addButton.addClickListener(e -> addBorrowing());

        Button showActiveButton = new Button(getTranslation("borrowings.showActive"));
        showActiveButton.addClickListener(e -> showActive());

        Button showOverdueButton = new Button(getTranslation("borrowings.showOverdue"));
        showOverdueButton.addThemeVariants(ButtonVariant.LUMO_ERROR);
        showOverdueButton.addClickListener(e -> showOverdue());

        Button showAllButton = new Button(getTranslation("borrowings.showAll"));
        showAllButton.addClickListener(e -> updateList());

        return new HorizontalLayout(addButton, showActiveButton, showOverdueButton, showAllButton);
    }

    private VerticalLayout getFormLayout() {
        HorizontalLayout row1 = new HorizontalLayout(bookComboBox, memberComboBox);
        HorizontalLayout row2 = new HorizontalLayout(borrowDateField, dueDateField, returnDateField);
        HorizontalLayout buttons = new HorizontalLayout(saveButton, returnButton, cancelButton);
        VerticalLayout form = new VerticalLayout(row1, row2, statusComboBox, buttons);
        form.setVisible(false);
        return form;
    }

    private void addBorrowing() {
        grid.asSingleSelect().clear();
        currentBorrowing = null;
        clearForm();
        returnButton.setVisible(false);
        getFormLayout().setVisible(true);
    }

    private void editBorrowing(BorrowingDTO borrowing) {
        if (borrowing == null) {
            getFormLayout().setVisible(false);
        } else {
            currentBorrowing = borrowing;
            bookComboBox.setValue(borrowing.book());
            memberComboBox.setValue(borrowing.member());
            borrowDateField.setValue(borrowing.borrowDate());
            dueDateField.setValue(borrowing.dueDate());
            returnDateField.setValue(borrowing.returnDate());
            statusComboBox.setValue(borrowing.status());
            returnButton.setVisible(borrowing.status() == BorrowStatus.ACTIVE);
            getFormLayout().setVisible(true);
        }
    }

    private void save() {
        try {
            BorrowingDTO borrowingDTO = new BorrowingDTO(
                    currentBorrowing != null ? currentBorrowing.id() : null,
                    bookComboBox.getValue(),
                    memberComboBox.getValue(),
                    borrowDateField.getValue(),
                    dueDateField.getValue(),
                    returnDateField.getValue(),
                    statusComboBox.getValue(),
                    false
            );

            if (currentBorrowing == null) {
                borrowingService.create(borrowingDTO);
            } else {
                borrowingService.edit(currentBorrowing.id(), borrowingDTO);
            }
            updateList();
            cancel();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void returnBook() {
        if (currentBorrowing != null) {
            borrowingService.returnBook(currentBorrowing.id());
            updateList();
            cancel();
        }
    }

    private void cancel() {
        grid.asSingleSelect().clear();
        currentBorrowing = null;
        clearForm();
        getFormLayout().setVisible(false);
    }

    private void clearForm() {
        bookComboBox.clear();
        memberComboBox.clear();
        borrowDateField.clear();
        dueDateField.clear();
        returnDateField.clear();
        statusComboBox.setValue(BorrowStatus.ACTIVE);
    }

    private void showActive() {
        grid.setItems(borrowingService.listActiveBorrowings());
    }

    private void showOverdue() {
        grid.setItems(borrowingService.listOverdueBorrowings());
    }

    private void updateList() {
        grid.setItems(borrowingService.listAllBorrowings());
    }
}
