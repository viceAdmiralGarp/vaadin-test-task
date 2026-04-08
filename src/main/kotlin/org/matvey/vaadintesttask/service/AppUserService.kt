package org.matvey.vaadintesttask.service

import org.matvey.vaadintesttask.dto.UserDto
import org.matvey.vaadintesttask.dto.UserFilter
import org.matvey.vaadintesttask.entity.AppUser
import org.matvey.vaadintesttask.repository.AppUserRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class AppUserService(
    private val repository: AppUserRepository,
    private val passwordEncoder: PasswordEncoder,
) {

    fun findAll(filter: UserFilter, pageable: Pageable): Page<AppUser> {
        val spec = filter.toSpecification()
        return if (spec != null) repository.findAll(spec, pageable) else repository.findAll(pageable)
    }

    fun count(filter: UserFilter): Long {
        val spec = filter.toSpecification()
        return if (spec != null) repository.count(spec) else repository.count()
    }

    fun findById(id: Long): AppUser =
        repository.findById(id).orElseThrow { NoSuchElementException("User $id not found") }

    fun findByEmail(email: String): AppUser? = repository.findByEmail(email)

    fun totalCount(): Long = repository.count()

    @Transactional
    fun create(dto: UserDto): AppUser {
        require(!repository.existsByEmail(dto.email)) {
            "A user with email '${dto.email}' already exists"
        }
        require(dto.password.isNotBlank()) { "Password must not be blank" }

        val user = AppUser(
            name = dto.name.trim(),
            email = dto.email.trim().lowercase(),
            passwordHash = passwordEncoder.encode(dto.password)
                ?: error("PasswordEncoder returned null — check encoder configuration"),
            role = dto.role,
        )
        return repository.save(user)
    }

    @Transactional
    fun update(id: Long, dto: UserDto): AppUser {
        val user = findById(id)
        require(!repository.existsByEmailAndIdNot(dto.email.trim().lowercase(), id)) {
            "A user with email '${dto.email}' already exists"
        }

        user.name = dto.name.trim()
        user.email = dto.email.trim().lowercase()
        user.role = dto.role
        if (dto.password.isNotBlank()) {
            user.passwordHash = passwordEncoder.encode(dto.password)
                ?: error("PasswordEncoder returned null — check encoder configuration")
        }
        return repository.save(user)
    }

    @Transactional
    fun delete(id: Long) {
        if (!repository.existsById(id)) throw NoSuchElementException("User $id not found")
        repository.deleteById(id)
    }

    @Transactional
    fun saveAll(users: List<AppUser>): List<AppUser> = repository.saveAll(users)
}