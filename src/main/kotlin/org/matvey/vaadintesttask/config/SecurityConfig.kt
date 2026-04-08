package org.matvey.vaadintesttask.config

import org.matvey.vaadintesttask.service.AppUserDetailsService

import com.vaadin.flow.spring.security.VaadinWebSecurity
import org.matvey.vaadintesttask.ui.view.LoginView
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(jsr250Enabled = true)
class SecurityConfig(
    private val userDetailsService: AppUserDetailsService,
) : VaadinWebSecurity() {

    @Bean
    fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder(12)

    override fun configure(http: HttpSecurity) {
        super.configure(http)

        setLoginView(http, LoginView::class.java)

        http
            .userDetailsService(userDetailsService)
            .logout { logout ->
                logout
                    .logoutUrl("/logout")
                    .logoutSuccessUrl("/login?logout")
                    .invalidateHttpSession(true)
                    .clearAuthentication(true)
                    .deleteCookies("JSESSIONID")
            }
    }
}