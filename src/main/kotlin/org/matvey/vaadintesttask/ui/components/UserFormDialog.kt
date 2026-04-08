package org.matvey.vaadintesttask.ui.components

import com.vaadin.flow.component.button.Button
import com.vaadin.flow.component.button.ButtonVariant
import com.vaadin.flow.component.combobox.ComboBox
import com.vaadin.flow.component.dialog.Dialog
import com.vaadin.flow.component.formlayout.FormLayout
import com.vaadin.flow.component.notification.Notification
import com.vaadin.flow.component.notification.NotificationVariant
import com.vaadin.flow.component.orderedlayout.FlexComponent
import com.vaadin.flow.component.orderedlayout.HorizontalLayout
import com.vaadin.flow.component.textfield.EmailField
import com.vaadin.flow.component.textfield.PasswordField
import com.vaadin.flow.component.textfield.TextField
import com.vaadin.flow.data.binder.Binder
import com.vaadin.flow.data.binder.ValidationResult
import com.vaadin.flow.data.validator.EmailValidator
import com.vaadin.flow.data.validator.StringLengthValidator
import org.matvey.vaadintesttask.dto.UserDto
import org.matvey.vaadintesttask.entity.AppUser
import org.matvey.vaadintesttask.entity.AppUser.Role
import org.matvey.vaadintesttask.entity.AppUser.Role.USER

class UserFormDialog(
    private val editTarget: AppUser? = null,
    private val onSave: (UserDto) -> Unit,
) : Dialog() {

    private val nameField = TextField("Name").apply {
        isRequired = true
        placeholder = "Full name"
        setWidthFull()
    }

    private val emailField = EmailField("Email").apply {
        isRequired = true
        placeholder = "user@example.com"
        setWidthFull()
    }

    private val passwordField = PasswordField(if (editTarget == null) "Password" else "New Password").apply {
        placeholder = if (editTarget == null) "Enter password" else "Leave blank to keep current"
        isRequired = (editTarget == null)
        setWidthFull()
    }

    private val roleField = ComboBox<Role>("Role").apply {
        setItems(Role.entries)
        setItemLabelGenerator { it.displayName() }
        value = USER
        isRequired = true
        setWidthFull()
    }

    private val binder = Binder<UserFormBean>()

    init {
        isModal = true
        isDraggable = true
        width = "440px"

        headerTitle = if (editTarget == null) "Add User" else "Edit User"

        configureBindings()
        editTarget?.let { populateForm(it) }

        add(buildForm())
        footer.add(buildFooter())
    }

    private fun buildForm(): FormLayout =
        FormLayout(nameField, emailField, passwordField, roleField).apply {
            setResponsiveSteps(FormLayout.ResponsiveStep("0", 1))
        }

    private fun buildFooter(): HorizontalLayout {
        val cancelBtn = Button("Cancel") { close() }.apply {
            addThemeVariants(ButtonVariant.LUMO_TERTIARY)
        }
        val saveBtn = Button(if (editTarget == null) "Create" else "Save") { handleSave() }.apply {
            addThemeVariants(ButtonVariant.LUMO_PRIMARY)
        }
        return HorizontalLayout(cancelBtn, saveBtn).apply {
            setWidthFull()
            justifyContentMode = FlexComponent.JustifyContentMode.END
            style.set("gap", "var(--lumo-space-s)")
        }
    }

    private fun configureBindings() {
        binder.forField(nameField)
            .withValidator(StringLengthValidator("Name must be 2–255 characters", 2, 255))
            .bind(UserFormBean::name.getter, UserFormBean::name.setter)

        binder.forField(emailField)
            .withValidator(EmailValidator("Enter a valid email address"))
            .bind(UserFormBean::email.getter, UserFormBean::email.setter)

        binder.forField(passwordField)
            .withValidator { pwd, _ ->
                if (editTarget == null && pwd.isBlank()) {
                    ValidationResult.error("Password is required for new users")
                } else if (pwd.isNotBlank() && pwd.length < 6) {
                    ValidationResult.error("Password must be at least 6 characters")
                } else {
                    ValidationResult.ok()
                }
            }
            .bind(UserFormBean::password.getter, UserFormBean::password.setter)

        binder.forField(roleField)
            .asRequired("Role is required")
            .bind(UserFormBean::role.getter, UserFormBean::role.setter)

        binder.bean = UserFormBean()
    }

    private fun populateForm(user: AppUser) {
        binder.bean = UserFormBean(
            name = user.name,
            email = user.email,
            password = "",
            role = user.role,
        )
    }

    private fun handleSave() {
        if (!binder.validate().isOk) return

        val bean = binder.bean
        val dto = UserDto(
            name = bean.name,
            email = bean.email,
            password = bean.password,
            role = bean.role,
        )
        try {
            onSave(dto)
            close()
        } catch (e: IllegalArgumentException) {
            Notification.show(e.message ?: "Validation error", 4000, Notification.Position.MIDDLE)
                .addThemeVariants(NotificationVariant.LUMO_ERROR)
        }
    }
}
data class UserFormBean(
    var name: String = "",
    var email: String = "",
    var password: String = "",
    var role: Role = USER,
)