package org.matvey.vaadintesttask.ui.view

import com.github.mvysny.kaributools.i18n
import com.vaadin.flow.component.UI
import com.vaadin.flow.component.html.H1
import com.vaadin.flow.component.html.Paragraph
import com.vaadin.flow.component.login.LoginForm
import com.vaadin.flow.component.login.LoginI18n
import com.vaadin.flow.component.orderedlayout.FlexComponent
import com.vaadin.flow.component.orderedlayout.VerticalLayout
import com.vaadin.flow.router.BeforeEnterEvent
import com.vaadin.flow.router.BeforeEnterObserver
import com.vaadin.flow.router.PageTitle
import com.vaadin.flow.router.Route
import com.vaadin.flow.server.auth.AnonymousAllowed

@Route("login")
@PageTitle("Login — User Manager")
@AnonymousAllowed
open class LoginView : VerticalLayout(), BeforeEnterObserver {

    private val loginForm = LoginForm()

    init {
        setSizeFull()
        alignItems = FlexComponent.Alignment.CENTER
        justifyContentMode = FlexComponent.JustifyContentMode.CENTER
        classNames.add("login-view")

        loginForm.apply {
            action = "login"
            i18n = buildI18n()
            addLoginListener { /* handled by Spring Security via POST /login */ }
        }

        val title = H1("User Manager")
        title.style.set("color", "var(--lumo-primary-color)")
        title.style.set("margin-bottom", "0")

        val subtitle = Paragraph("Sign in to continue")
        subtitle.style.set("color", "var(--lumo-secondary-text-color)")
        subtitle.style.set("margin-top", "0")
        subtitle.style.set("margin-bottom", "var(--lumo-space-l)")

        add(title, subtitle, loginForm)
    }

    override fun beforeEnter(event: BeforeEnterEvent) {
        if (event.location.queryParameters.parameters.containsKey("error")) {
            loginForm.isError = true
        }
        // If already authenticated, redirect to dashboard
        val ui: UI = event.ui
        ui.access {
            if (ui.session?.getAttribute("authenticated") != null) {
                event.forwardTo("")
            }
        }
    }

    private fun buildI18n(): LoginI18n =
        LoginI18n.createDefault().apply {
            header = LoginI18n.Header().apply {
                title = ""
                description = ""
            }
            form = LoginI18n.Form().apply {
                username = "Email"
                password = "Password"
                submit = "Sign in"
                forgotPassword = ""
            }
            errorMessage = LoginI18n.ErrorMessage().apply {
                title = "Invalid credentials"
                message = "Check your email and password and try again."
            }
        }
}