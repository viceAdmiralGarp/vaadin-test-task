package org.matvey.vaadintesttask.repository

import org.matvey.vaadintesttask.entity.AppUser
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.stereotype.Repository

@Repository
interface AppUserRepository :
    JpaRepository<AppUser, Long>,
    JpaSpecificationExecutor<AppUser> {

    fun findByEmail(email: String): AppUser?

    fun existsByEmail(email: String): Boolean

    fun existsByEmailAndIdNot(email: String, id: Long): Boolean
}