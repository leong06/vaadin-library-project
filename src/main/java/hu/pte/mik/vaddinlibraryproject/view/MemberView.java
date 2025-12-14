package hu.pte.mik.vaddinlibraryproject.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import hu.pte.mik.vaddinlibraryproject.dto.MemberDTO;
import hu.pte.mik.vaddinlibraryproject.service.MemberService;
import jakarta.annotation.security.PermitAll;

@Route(value = "members", layout = MainLayout.class)
@PageTitle("members.title")
@PermitAll
public class MemberView extends VerticalLayout {

    private final MemberService memberService;
    private final Grid<MemberDTO> grid = new Grid<>(MemberDTO.class, false);

    private final TextField nameField = new TextField(getTranslation("members.name"));
    private final EmailField emailField = new EmailField(getTranslation("members.email"));
    private final DatePicker membershipDateField = new DatePicker(getTranslation("members.membershipDate"));
    private final Button saveButton = new Button(getTranslation("common.save"));
    private final Button cancelButton = new Button(getTranslation("common.cancel"));

    private MemberDTO currentMember;

    public MemberView(MemberService memberService) {
        this.memberService = memberService;

        setSizeFull();
        configureGrid();
        configureForm();

        add(getToolbar(), grid, getFormLayout());
        updateList();
    }

    private void configureGrid() {
        grid.addColumn(MemberDTO::id).setHeader(getTranslation("members.id")).setAutoWidth(true);
        grid.addColumn(MemberDTO::name).setHeader(getTranslation("members.name")).setAutoWidth(true);
        grid.addColumn(MemberDTO::email).setHeader(getTranslation("members.email")).setAutoWidth(true);
        grid.addColumn(MemberDTO::membershipDate).setHeader(getTranslation("members.membershipDate")).setAutoWidth(true);

        grid.asSingleSelect().addValueChangeListener(event -> editMember(event.getValue()));
    }

    private void configureForm() {
        nameField.setRequired(true);
        emailField.setRequired(true);
        membershipDateField.setRequired(true);

        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        saveButton.addClickListener(e -> save());

        cancelButton.addClickListener(e -> cancel());
    }

    private HorizontalLayout getToolbar() {
        Button addButton = new Button(getTranslation("members.add"));
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addButton.addClickListener(e -> addMember());

        return new HorizontalLayout(addButton);
    }

    private VerticalLayout getFormLayout() {
        HorizontalLayout buttons = new HorizontalLayout(saveButton, cancelButton);
        VerticalLayout form = new VerticalLayout(nameField, emailField, membershipDateField, buttons);
        form.setVisible(false);
        return form;
    }

    private void addMember() {
        grid.asSingleSelect().clear();
        currentMember = null;
        nameField.clear();
        emailField.clear();
        membershipDateField.clear();
        getFormLayout().setVisible(true);
    }

    private void editMember(MemberDTO member) {
        if (member == null) {
            getFormLayout().setVisible(false);
        } else {
            currentMember = member;
            nameField.setValue(member.name());
            emailField.setValue(member.email());
            membershipDateField.setValue(member.membershipDate());
            getFormLayout().setVisible(true);
        }
    }

    private void save() {
        try {
            if (currentMember == null) {
                MemberDTO newMember = new MemberDTO(null, nameField.getValue(), emailField.getValue(), membershipDateField.getValue());
                memberService.create(newMember);
            } else {
                MemberDTO updatedMember = new MemberDTO(currentMember.id(), nameField.getValue(), emailField.getValue(), membershipDateField.getValue());
                memberService.edit(currentMember.id(), updatedMember);
            }
            updateList();
            cancel();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void cancel() {
        grid.asSingleSelect().clear();
        currentMember = null;
        nameField.clear();
        emailField.clear();
        membershipDateField.clear();
        getFormLayout().setVisible(false);
    }

    private void updateList() {
        grid.setItems(memberService.listAllMembers());
    }
}
