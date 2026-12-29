package lk.senevilabs.subztrack.data.model

/** A service the app recognises by name. */
class KnownService(
    val name: String,
    val category: Category,
    /** 0xFFRRGGBB */
    val color: Long,
    /** SVG path on a 24 x 24 canvas, or null when the owner does not allow free use of the logo. */
    val logoPath: String?,
    vararg val aliases: String,
) {
    internal val keys: List<String> = (listOf(name) + aliases).map(::searchKey)
}

/** "Disney +" and "disney+" are the same; so are "Hbo-Max" and "hbo max". */
private fun searchKey(text: String): String =
    text.lowercase().filter { it.isLetterOrDigit() || it == '+' }

object ServiceCatalog {
    private val byKey: Map<String, KnownService> by lazy {
        buildMap { KnownServices.forEach { service -> service.keys.forEach { putIfAbsent(it, service) } } }
    }

    /** Shown before anything is typed. */
    val popular: List<KnownService> by lazy {
        listOf(
            "Netflix", "Spotify", "YouTube Premium", "Disney+", "Prime Video", "iCloud+",
            "Google One", "ChatGPT", "Microsoft 365", "Internet", "Mobile plan", "Gym",
        ).mapNotNull(::find)
    }

    /** The service with exactly this name or alias. */
    fun find(name: String): KnownService? = byKey[searchKey(name)]

    /** Names that start with [query] first, then names with a later word that does. */
    fun suggest(query: String, limit: Int = 4): List<KnownService> {
        val key = searchKey(query)
        if (key.isEmpty()) return emptyList()
        fun rank(service: KnownService): Int = when {
            service.keys.first().startsWith(key) -> 0
            service.keys.any { it.startsWith(key) } -> 1
            service.name.split(' ').any { searchKey(it).startsWith(key) } -> 2
            key.length >= 3 && service.keys.any { key in it } -> 3
            else -> 4
        }
        return KnownServices.map { it to rank(it) }
            .filter { (_, rank) -> rank < 4 }
            .sortedBy { (_, rank) -> rank }
            .take(limit)
            .map { (service, _) -> service }
    }
}

const val MaxBadgeCharacters = 2

/** Counts whole characters, so that an emoji is not cut in half. */
fun String.takeBadge(): String =
    if (codePointCount(0, length) <= MaxBadgeCharacters) this else substring(0, offsetByCodePoints(0, MaxBadgeCharacters))

/** What a tile shows when nothing else is chosen. */
fun initialOf(name: String): String =
    name.trim().let { if (it.isEmpty()) "" else it.substring(0, it.offsetByCodePoints(0, 1)).uppercase() }
