package nl.dartsmasters.domain

import nl.dartsmasters.repository.HasId

/**
 * Represents a darts player
 * Data class demonstrating immutability and nullable types
 */
data class Player(
    override val id: Int,
    val name: String,
    val nickname: String? = null,  // Nullable with default value
    val averageScore: Double = 0.0
) : HasId {
    // Companion object for factory methods
    companion object {
        private var nextId = 1

        fun create(name: String, nickname: String? = null): Player {
            return Player(nextId++, name, nickname)
        }
    }

    // Extension-like method showing custom logic
    fun getDisplayName(): String = nickname?.let { "\"$it\" $name" } ?: name

    // Override toString for better output
    override fun toString(): String = "Player(id=$id, name='$name', nickname=$nickname, avg=$averageScore)"
}
