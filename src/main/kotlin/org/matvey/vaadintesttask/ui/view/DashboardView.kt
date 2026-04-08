package org.matvey.vaadintesttask.ui.view

import com.vaadin.flow.component.button.Button
import com.vaadin.flow.component.button.ButtonVariant
import com.vaadin.flow.component.confirmdialog.ConfirmDialog
import com.vaadin.flow.component.grid.Grid
import com.vaadin.flow.component.grid.GridSortOrder
import com.vaadin.flow.component.html.H2
import com.vaadin.flow.component.icon.VaadinIcon
import com.vaadin.flow.component.notification.Notification
import com.vaadin.flow.component.notification.NotificationVariant
import com.vaadin.flow.component.orderedlayout.FlexComponent
import com.vaadin.flow.component.orderedlayout.HorizontalLayout
import com.vaadin.flow.component.orderedlayout.VerticalLayout
import com.vaadin.flow.component.textfield.TextField
import com.vaadin.flow.data.provider.ConfigurableFilterDataProvider
import com.vaadin.flow.data.provider.DataProvider
import com.vaadin.flow.data.provider.QuerySortOrder
import com.vaadin.flow.data.provider.SortDirection
import com.vaadin.flow.data.value.ValueChangeMode
import com.vaadin.flow.router.PageTitle
import com.vaadin.flow.router.Route
import jakarta.annotation.security.PermitAll
import org.matvey.vaadintesttask.dto.UserFilter
import org.matvey.vaadintesttask.entity.AppUser
import org.matvey.vaadintesttask.ui.MainLayout
import org.matvey.vaadintesttask.service.AppUserService
import org.matvey.vaadintesttask.ui.components.UserFormDialog
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.security.core.context.SecurityContextHolder
import java.time.format.DateTimeFormatter

@Route("", layout = MainLayout::class)
@PageTitle("Dashboard — User Manager")
@PermitAll
open class DashboardView(
    private val userService: AppUserService,
) : VerticalLayout() {

    private val isAdmin: Boolean by lazy { checkAdminRole() }

    private val formatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

    private var currentFilter = UserFilter()

    private val dataProvider: ConfigurableFilterDataProvider<AppUser, Void, UserFilter> =
        DataProvider.fromFilteringCallbacks<AppUser, UserFilter>(
            { query ->
                val filter = query.filter.orElse(UserFilter())
                val sort = buildSort(query.sortOrders)
                val pageSize = query.limit.coerceAtLeast(1)
                val pageIndex = query.offset / pageSize
                val pageable = PageRequest.of(pageIndex, pageSize, sort)
                userService.findAll(filter, pageable).content.stream()
            },
            { query ->
                userService.count(query.filter.orElse(UserFilter())).toInt()
            },
        ).withConfigurableFilter()

    private val grid = Grid<AppUser>().apply {
        setWidthFull()
        isMultiSort = false
    }

    private val nameFilter = TextField().apply {
        placeholder = "Search by name…"
        isClearButtonVisible = true
        prefixComponent = VaadinIcon.SEARCH.create()
        valueChangeMode = ValueChangeMode.LAZY
        valueChangeTimeout = 400
        addValueChangeListener { applyFilter() }
    }

    private val emailFilter = TextField().apply {
        placeholder = "Search by email…"
        isClearButtonVisible = true
        prefixComponent = VaadinIcon.ENVELOPE.create()
        valueChangeMode = ValueChangeMode.LAZY
        valueChangeTimeout = 400
        addValueChangeListener { applyFilter() }
    }

    init {
        setSizeFull()
        isPadding = true
        isSpacing = true

        add(buildHeader())
        add(buildFilterBar())
        add(buildGrid())

        dataProvider.setFilter(currentFilter)
        grid.dataProvider = dataProvider
    }

    private fun buildHeader(): HorizontalLayout {
        val title = H2("Users")
        title.style.set("margin", "0")

        return if (isAdmin) {
            val addButton = Button("Add User", VaadinIcon.PLUS.create()) { openCreateDialog() }.apply {
                addThemeVariants(ButtonVariant.LUMO_PRIMARY)
            }
            HorizontalLayout(title, addButton).apply {
                setWidthFull()
                alignItems = FlexComponent.Alignment.CENTER
                justifyContentMode = FlexComponent.JustifyContentMode.BETWEEN
            }
        } else {
            HorizontalLayout(title).apply { setWidthFull() }
        }
    }

    private fun buildFilterBar(): HorizontalLayout =
        HorizontalLayout(nameFilter, emailFilter).apply {
            setWidthFull()
            alignItems = FlexComponent.Alignment.BASELINE
            nameFilter.width = "280px"
            emailFilter.width = "280px"
        }

    private fun buildGrid(): Grid<AppUser> {
        grid.apply {
            val nameCol = addColumn { it.name }.apply {
                setHeader("Name")
                setSortProperty("name")
                isSortable = true
                width = "220px"
                isResizable = true
            }

            addColumn { it.email }.apply {
                setHeader("Email")
                setSortProperty("email")
                isSortable = true
                width = "260px"
                isResizable = true
            }

            addColumn { it.role.displayName() }.apply {
                setHeader("Role")
                isSortable = false
                width = "100px"
            }

            addColumn { it.createdAt.format(formatter) }.apply {
                setHeader("Created At")
                setSortProperty("createdAt")
                isSortable = true
                width = "170px"
            }

            addColumn { it.updatedAt.format(formatter) }.apply {
                setHeader("Updated At")
                setSortProperty("updatedAt")
                isSortable = true
                width = "170px"
            }

            if (isAdmin) {
                addComponentColumn { user -> buildActionButtons(user) }.apply {
                    setHeader("Actions")
                    width = "130px"
                    isResizable = false
                    isSortable = false
                }
            }

            sort(GridSortOrder.desc(nameCol).build())
        }
        return grid
    }

    private fun buildActionButtons(user: AppUser): HorizontalLayout {
        val editBtn = Button(VaadinIcon.EDIT.create()) { openEditDialog(user) }.apply {
            addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY)
            element.setAttribute("title", "Edit user")
        }
        val deleteBtn = Button(VaadinIcon.TRASH.create()) { confirmDelete(user) }.apply {
            addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR)
            element.setAttribute("title", "Delete user")
        }
        return HorizontalLayout(editBtn, deleteBtn).apply {
            isSpacing = false
            isPadding = false
        }
    }

    private fun applyFilter() {
        currentFilter = UserFilter(
            name = nameFilter.value.trim(),
            email = emailFilter.value.trim(),
        )
        dataProvider.setFilter(currentFilter)
    }

    private fun openCreateDialog() {
        UserFormDialog(onSave = { dto ->
            try {
                userService.create(dto)
                dataProvider.refreshAll()
                showSuccess("User '${dto.name}' created successfully.")
            } catch (e: Exception) {
                showError(e.message ?: "Failed to create user.")
                throw e
            }
        }).open()
    }

    private fun openEditDialog(user: AppUser) {
        UserFormDialog(editTarget = user, onSave = { dto ->
            try {
                userService.update(user.id, dto)
                dataProvider.refreshAll()
                showSuccess("User '${dto.name}' updated successfully.")
            } catch (e: Exception) {
                showError(e.message ?: "Failed to update user.")
                throw e
            }
        }).open()
    }

    private fun confirmDelete(user: AppUser) {
        ConfirmDialog().apply {
            setHeader("Delete User")
            setText("Are you sure you want to delete '${user.name}' (${user.email})? This action cannot be undone.")
            setCancelable(true)
            setCancelText("Cancel")
            setConfirmText("Delete")
            setConfirmButtonTheme("error primary")
            addConfirmListener {
                try {
                    userService.delete(user.id)
                    dataProvider.refreshAll()
                    showSuccess("User '${user.name}' deleted.")
                } catch (e: Exception) {
                    showError(e.message ?: "Failed to delete user.")
                }
            }
            open()
        }
    }

    private fun checkAdminRole(): Boolean =
        SecurityContextHolder.getContext().authentication
            ?.authorities
            ?.any { it.authority == "ROLE_ADMIN" }
            ?: false

    private fun buildSort(sortOrders: List<QuerySortOrder>): Sort {
        if (sortOrders.isEmpty()) {
            return Sort.by(Sort.Direction.DESC, "createdAt")
        }
        val orders = sortOrders.map { order ->
            val direction = if (order.direction == SortDirection.ASCENDING) Sort.Direction.ASC else Sort.Direction.DESC
            Sort.Order(direction, order.sorted)
        }
        return Sort.by(orders)
    }

    private fun showSuccess(message: String) {
        Notification.show(message, 3000, Notification.Position.BOTTOM_START)
            .addThemeVariants(NotificationVariant.LUMO_SUCCESS)
    }

    private fun showError(message: String) {
        Notification.show(message, 5000, Notification.Position.MIDDLE)
            .addThemeVariants(NotificationVariant.LUMO_ERROR)
    }
}