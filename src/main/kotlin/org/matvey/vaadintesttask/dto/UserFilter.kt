package org.matvey.vaadintesttask.dto

import jakarta.persistence.criteria.Predicate
import org.matvey.vaadintesttask.entity.AppUser
import org.springframework.data.jpa.domain.Specification

data class UserFilter(
    val name: String = "",
    val email: String = "",
) {
    fun toSpecification(): Specification<AppUser>? {
        val nameBlank = name.isBlank()
        val emailBlank = email.isBlank()
        if (nameBlank && emailBlank) return null

        return Specification { root, _, cb ->
            val predicates = mutableListOf<Predicate>()
            if (!nameBlank) {
                predicates += cb.like(cb.lower(root.get("name")), "%${name.lowercase()}%")
            }
            if (!emailBlank) {
                predicates += cb.like(cb.lower(root.get("email")), "%${email.lowercase()}%")
            }
            cb.and(*predicates.toTypedArray())
        }
    }
}