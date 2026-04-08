package org.matvey.vaadintesttask.entity

import jakarta.persistence.*
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.LocalDateTime

@Entity
@Table(
    name = "app_users",
    indexes = [
        Index(name = "idx_app_users_email", columnList = "email", unique = true),
        Index(name = "idx_app_users_name", columnList = "name"),
        Index(name = "idx_app_users_created_at", columnList = "created_at"),
        Index(name = "idx_app_users_role", columnList = "role"),
    ],
)
class AppUser(
    @Column(nullable = false, length = 255)
    @field:NotBlank(message = "Name is required")
    @field:Size(min = 2, max = 255, message = "Name must be between 2 and 255 characters")
    var name: String,

    @Column(nullable = false, unique = true, length = 255)
    @field:NotBlank(message = "Email is required")
    @field:Email(message = "Email must be valid")
    var email: String,

    @Column(name = "password_hash", nullable = false)
    var passwordHash: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    var role: Role = Role.USER,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    val createdAt: LocalDateTime = LocalDateTime.now()

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    var updatedAt: LocalDateTime = LocalDateTime.now()

    protected constructor() : this("", "", "", Role.USER)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is AppUser) return false
        return id != 0L && id == other.id
    }

    override fun hashCode(): Int = if (id != 0L) id.hashCode() else System.identityHashCode(this)

    override fun toString(): String = "AppUser(id=$id, name=$name, email=$email, role=$role)"

    enum class Role {
        USER, ADMIN;

        fun displayName(): String = name.lowercase().replaceFirstChar { it.uppercase() }
    }
}