package org.matvey.vaadintesttask.service

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.matvey.vaadintesttask.dto.UserDto
import org.matvey.vaadintesttask.dto.UserFilter
import org.matvey.vaadintesttask.entity.AppUser
import org.matvey.vaadintesttask.entity.AppUser.Role.USER
import org.matvey.vaadintesttask.repository.AppUserRepository
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.jupiter.MockitoExtension
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder

@ExtendWith(MockitoExtension::class)
class AppUserServiceTest {

    @Mock
    private lateinit var repository: AppUserRepository

    private val passwordEncoder = BCryptPasswordEncoder(4)

    private lateinit var service: AppUserService

    @BeforeEach
    fun setUp() {
        service = AppUserService(repository, passwordEncoder)
    }

    @Test
    fun `create saves a new user when email is unique`() {
        val dto = UserDto(name = "Alice", email = "alice@example.com", password = "secret1", role = USER)
        `when`(repository.existsByEmail("alice@example.com")).thenReturn(false)
        `when`(repository.save(any(AppUser::class.java))).thenAnswer { it.arguments[0] as AppUser }

        val result = service.create(dto)

        assertThat(result.name).isEqualTo("Alice")
        assertThat(result.email).isEqualTo("alice@example.com")
        assertThat(result.role).isEqualTo(USER)
        assertThat(passwordEncoder.matches("secret1", result.passwordHash)).isTrue()
        verify(repository).save(any(AppUser::class.java))
    }

    @Test
    fun `create throws when email already exists`() {
        val dto = UserDto(name = "Alice", email = "alice@example.com", password = "secret1")
        `when`(repository.existsByEmail("alice@example.com")).thenReturn(true)

        assertThatThrownBy { service.create(dto) }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("alice@example.com")

        verify(repository, never()).save(any())
    }

    @Test
    fun `create throws when password is blank`() {
        val dto = UserDto(name = "Alice", email = "alice@example.com", password = "")
        `when`(repository.existsByEmail(anyString())).thenReturn(false)

        assertThatThrownBy { service.create(dto) }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("Password")
    }

    @Test
    fun `update changes name and email without touching password when blank`() {
        val existing = AppUser("Old Name", "old@example.com", passwordEncoder.encode("original"), USER)
        val dto = UserDto(name = "New Name", email = "new@example.com", password = "", role = USER)

        `when`(repository.findById(1L)).thenReturn(java.util.Optional.of(existing))
        `when`(repository.existsByEmailAndIdNot("new@example.com", 1L)).thenReturn(false)
        `when`(repository.save(any(AppUser::class.java))).thenAnswer { it.arguments[0] as AppUser }

        val result = service.update(1L, dto)

        assertThat(result.name).isEqualTo("New Name")
        assertThat(result.email).isEqualTo("new@example.com")
        assertThat(passwordEncoder.matches("original", result.passwordHash)).isTrue()
    }

    @Test
    fun `update re-hashes password when a new one is supplied`() {
        val existing = AppUser("Name", "name@example.com", passwordEncoder.encode("old"), USER)
        val dto = UserDto(name = "Name", email = "name@example.com", password = "newpass", role = USER)

        `when`(repository.findById(1L)).thenReturn(java.util.Optional.of(existing))
        `when`(repository.existsByEmailAndIdNot(anyString(), eq(1L))).thenReturn(false)
        `when`(repository.save(any(AppUser::class.java))).thenAnswer { it.arguments[0] as AppUser }

        val result = service.update(1L, dto)

        assertThat(passwordEncoder.matches("newpass", result.passwordHash)).isTrue()
    }

    @Test
    fun `delete removes existing user`() {
        `when`(repository.existsById(42L)).thenReturn(true)

        service.delete(42L)

        verify(repository).deleteById(42L)
    }

    @Test
    fun `delete throws when user not found`() {
        `when`(repository.existsById(99L)).thenReturn(false)

        assertThatThrownBy { service.delete(99L) }
            .isInstanceOf(NoSuchElementException::class.java)
    }

    @Test
    fun `findAll without filter delegates to repository without spec`() {
        val pageable = PageRequest.of(0, 10, Sort.by("name"))
        val users = listOf(AppUser("A", "a@example.com", "hash"))
        `when`(repository.findAll(pageable)).thenReturn(PageImpl(users))

        val page = service.findAll(UserFilter(), pageable)

        assertThat(page.content).hasSize(1)
        verify(repository).findAll(pageable)
    }

    @Test
    fun `count without filter delegates to count()`() {
        `when`(repository.count()).thenReturn(500L)

        assertThat(service.count(UserFilter())).isEqualTo(500L)
    }
}