package org.matvey.vaadintesttask.dto

import org.matvey.vaadintesttask.entity.AppUser

data class UserDto(
    val name: String,
    val email: String,
    val password: String = "",
    val role: AppUser.Role = AppUser.Role.USER,
)