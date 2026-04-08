package org.matvey.vaadintesttask.util

import org.matvey.vaadintesttask.entity.AppUser
import org.matvey.vaadintesttask.entity.AppUser.Role.ADMIN
import org.matvey.vaadintesttask.entity.AppUser.Role.USER
import org.matvey.vaadintesttask.repository.AppUserRepository
import org.matvey.vaadintesttask.service.AppUserService
import org.slf4j.LoggerFactory
import org.springframework.boot.CommandLineRunner
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
class DataInitializer(
    private val repository: AppUserRepository,
    private val userService: AppUserService,
    private val passwordEncoder: PasswordEncoder,
) : CommandLineRunner {

    private val log = LoggerFactory.getLogger(DataInitializer::class.java)

    @Transactional
    override fun run(vararg args: String?) {
        if (repository.count() > 0) {
            log.info("Database already seeded — skipping initialization.")
            return
        }

        log.info("Seeding database with initial users…")

        val defaultPassword = passwordEncoder.encode("password")
        val adminPassword = passwordEncoder.encode("admin123")
        val userPassword = passwordEncoder.encode("user123")

        val privilegedUsers = listOf(
            AppUser(
                name = "Administrator",
                email = "admin@example.com",
                passwordHash = adminPassword,
                role = ADMIN,
            ),
            AppUser(
                name = "Regular User",
                email = "user@example.com",
                passwordHash = userPassword,
                role = USER,
            ),
        )

        val testUsers = (1..498).map { i ->
            val paddedIndex = i.toString().padStart(4, '0')
            AppUser(
                name = generateName(i),
                email = "testuser$paddedIndex@example.com",
                passwordHash = defaultPassword,
                role = if (i % 20 == 0) ADMIN else USER,
            )
        }

        userService.saveAll(privilegedUsers + testUsers)
        log.info("Seeded ${privilegedUsers.size + testUsers.size} users successfully.")
    }

    /** Generates somewhat realistic full names based on the index. */
    private fun generateName(index: Int): String {
        val firstNames = listOf(
            "Alice", "Bob", "Carol", "David", "Eva", "Frank", "Grace", "Henry",
            "Iris", "James", "Karen", "Leo", "Maria", "Nathan", "Olivia", "Paul",
            "Quinn", "Rachel", "Sam", "Tina", "Uma", "Victor", "Wendy", "Xander",
            "Yara", "Zoe", "Aaron", "Bella", "Chris", "Diana",
        )
        val lastNames = listOf(
            "Smith", "Johnson", "Williams", "Brown", "Jones", "Garcia", "Miller",
            "Davis", "Wilson", "Moore", "Taylor", "Anderson", "Thomas", "Jackson",
            "White", "Harris", "Martin", "Thompson", "Young", "Robinson",
        )
        val first = firstNames[index % firstNames.size]
        val last = lastNames[(index / firstNames.size) % lastNames.size]
        return "$first $last"
    }
}