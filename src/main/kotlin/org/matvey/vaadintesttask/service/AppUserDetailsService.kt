package org.matvey.vaadintesttask.service


import org.matvey.vaadintesttask.repository.AppUserRepository
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class AppUserDetailsService(
    private val repository: AppUserRepository,
) : UserDetailsService {

    override fun loadUserByUsername(username: String): UserDetails {
        val appUser = repository.findByEmail(username.trim().lowercase())
            ?: throw UsernameNotFoundException("No user found with email: $username")

        val authority = SimpleGrantedAuthority("ROLE_${appUser.role.name}")
        return User(appUser.email, appUser.passwordHash, listOf(authority))
    }
}