package org.matvey.vaadintesttask.ui

import com.vaadin.flow.component.Component
import com.vaadin.flow.component.UI
import com.vaadin.flow.component.applayout.AppLayout
import com.vaadin.flow.component.applayout.DrawerToggle
import com.vaadin.flow.component.button.Button
import com.vaadin.flow.component.button.ButtonVariant
import com.vaadin.flow.component.html.H1
import com.vaadin.flow.component.html.Span
import com.vaadin.flow.component.icon.VaadinIcon
import com.vaadin.flow.component.orderedlayout.FlexComponent
import com.vaadin.flow.component.orderedlayout.HorizontalLayout
import com.vaadin.flow.component.orderedlayout.Scroller
import com.vaadin.flow.component.orderedlayout.VerticalLayout
import com.vaadin.flow.component.sidenav.SideNav
import com.vaadin.flow.component.sidenav.SideNavItem
import com.vaadin.flow.router.RouterLayout
import com.vaadin.flow.server.VaadinServletRequest
import com.vaadin.flow.server.VaadinServletResponse
import org.matvey.vaadintesttask.ui.view.DashboardView
import org.matvey.vaadintesttask.ui.view.LoginView
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler

open class MainLayout : AppLayout(), RouterLayout {

    init {
        isDrawerOpened = false
        primarySection = Section.DRAWER

        addToNavbar(buildNavbar())
        addToDrawer(buildDrawer())
    }

    private fun buildNavbar(): Component {
        val toggle = DrawerToggle()

        val appTitle = H1("User Manager").apply {
            style.apply {
                set("font-size", "var(--lumo-font-size-l)")
                set("margin", "0 var(--lumo-space-m)")
                set("color", "var(--lumo-primary-color)")
            }
        }

        val userSection = buildUserSection()

        return HorizontalLayout(toggle, appTitle, userSection).apply {
            setWidthFull()
            alignItems = FlexComponent.Alignment.CENTER
            expand(appTitle)
            style.set("padding", "0 var(--lumo-space-m)")
        }
    }

    private fun buildUserSection(): Component {
        val authentication = SecurityContextHolder.getContext().authentication
        val principalName = authentication?.name ?: "Unknown"

        val authorities = authentication?.authorities?.joinToString { it.authority
            .removePrefix("ROLE_").lowercase().replaceFirstChar { c -> c.uppercase() } } ?: ""

        val userLabel = Span("$principalName ($authorities)").apply {
            style.set("color", "var(--lumo-secondary-text-color)")
            style.set("font-size", "var(--lumo-font-size-s)")
        }

        val logoutButton = Button("Logout", VaadinIcon.SIGN_OUT.create()) { _ ->
            performLogout()
        }.apply {
            addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL)
        }

        return HorizontalLayout(userLabel, logoutButton).apply {
            alignItems = FlexComponent.Alignment.CENTER
            style.set("gap", "var(--lumo-space-s)")
        }
    }

    private fun buildDrawer(): Component {
        val nav = SideNav().apply {
            addItem(
                SideNavItem("Dashboard", DashboardView::class.java, VaadinIcon.DASHBOARD.create()),
            )
        }

        val layout = VerticalLayout(nav).apply {
            isPadding = false
            isSpacing = false
            setWidthFull()
        }

        return Scroller(layout).apply {
            className = "drawer-scroller"
        }
    }


    private fun performLogout() {
        val request = VaadinServletRequest.getCurrent().httpServletRequest
        val response = VaadinServletResponse.getCurrent().httpServletResponse
        val auth = SecurityContextHolder.getContext().authentication
        SecurityContextLogoutHandler().logout(request, response, auth)
        UI.getCurrent().navigate(LoginView::class.java)
    }
}