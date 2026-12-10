package app.krishna.anime.data

data class Anime(
    val id: String,
    val title: String,
    val subtitle: String,
    val synopsis: String,
    val genre: List<String>,
    val year: Int,
    val episodes: Int,
    val rating: String,
    val poster: String,
    val backdrop: String = poster
)

object DemoCatalogue {
    val anime = listOf(
        Anime("blue-lock", "BLUE LOCK", "The world's most ruthless striker project",
            "A group of young forwards compete to become Japan's ultimate striker. A high-stakes sports story about ambition, rivalry and self-belief.",
            listOf("Sports", "Drama"), 2024, 24, "8.2",
            "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=900"),
        Anime("solo-leveling", "SOLO LEVELING", "Arise, hunter",
            "In a world where hunters face deadly dungeons, one hunter discovers a path to extraordinary power.",
            listOf("Action", "Fantasy"), 2025, 12, "8.9",
            "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=900"),
        Anime("frieren", "FRIEREN: BEYOND JOURNEY'S END", "The journey after the adventure",
            "An elven mage begins to understand the meaning of time, memory and human connection after the hero's journey ends.",
            listOf("Fantasy", "Adventure"), 2024, 28, "9.3",
            "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=900"),
        Anime("spy-family", "SPY x FAMILY", "A family built on secrets",
            "A spy, an assassin and a telepath form an unusual family while hiding their true identities.",
            listOf("Comedy", "Action"), 2023, 25, "8.5",
            "https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?w=900"),
        Anime("jujutsu", "JUJUTSU KAISEN", "Curses are born from people",
            "A student enters the dangerous world of cursed spirits and sorcerers.",
            listOf("Action", "Supernatural"), 2024, 23, "8.7",
            "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=900")
    )
}
