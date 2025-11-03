package nl.dartsmasters.repository

/**
 * Generic repository for storing and retrieving entities
 * Demonstrates generics, type constraints, and functional operations
 *
 * @param T The type of entity stored, must have an id property
 */
class Repository<T : HasId> {
    private val items = mutableListOf<T>()

    /**
     * Add an item to the repository
     * Demonstrates generic type parameter usage
     */
    fun add(item: T) {
        if (items.any { it.id == item.id }) {
            throw IllegalArgumentException("Item with id ${item.id} already exists")
        }
        items.add(item)
    }

    /**
     * Add multiple items
     * Demonstrates vararg with generics
     */
    fun addAll(vararg newItems: T) {
        newItems.forEach { add(it) }
    }

    /**
     * Get item by ID
     * Demonstrates nullable return type
     */
    fun findById(id: Int): T? = items.find { it.id == id }

    /**
     * Get all items
     * Returns immutable list
     */
    fun findAll(): List<T> = items.toList()

    /**
     * Find items matching a predicate
     * Higher-order function with generic type
     */
    fun findWhere(predicate: (T) -> Boolean): List<T> {
        return items.filter(predicate)
    }

    /**
     * Find first item matching predicate
     */
    fun findFirst(predicate: (T) -> Boolean): T? {
        return items.firstOrNull(predicate)
    }

    /**
     * Update an item
     * Demonstrates working with mutable collections
     */
    fun update(id: Int, updater: (T) -> T) {
        val index = items.indexOfFirst { it.id == id }
        if (index == -1) {
            throw NoSuchElementException("Item with id $id not found")
        }
        items[index] = updater(items[index])
    }

    /**
     * Remove item by ID
     * Returns true if item was removed
     */
    fun remove(id: Int): Boolean {
        return items.removeIf { it.id == id }
    }

    /**
     * Remove all items matching predicate
     */
    fun removeWhere(predicate: (T) -> Boolean): Int {
        val sizeBefore = items.size
        items.removeIf(predicate)
        return sizeBefore - items.size
    }

    /**
     * Count items
     */
    fun count(): Int = items.size

    /**
     * Count items matching predicate
     */
    fun count(predicate: (T) -> Boolean): Int = items.count(predicate)

    /**
     * Check if repository contains item with ID
     */
    fun contains(id: Int): Boolean = items.any { it.id == id }

    /**
     * Check if repository is empty
     */
    fun isEmpty(): Boolean = items.isEmpty()

    /**
     * Clear all items
     */
    fun clear() {
        items.clear()
    }

    /**
     * Get items sorted by a selector
     * Demonstrates function type with return value
     */
    fun <R : Comparable<R>> sortedBy(selector: (T) -> R): List<T> {
        return items.sortedBy(selector)
    }

    /**
     * Get items sorted descending
     */
    fun <R : Comparable<R>> sortedByDescending(selector: (T) -> R): List<T> {
        return items.sortedByDescending(selector)
    }

    /**
     * Map items to another type
     * Demonstrates generic return type
     */
    fun <R> map(transform: (T) -> R): List<R> {
        return items.map(transform)
    }

    /**
     * Group items by a key
     * Demonstrates complex generic return type
     */
    fun <K> groupBy(keySelector: (T) -> K): Map<K, List<T>> {
        return items.groupBy(keySelector)
    }

    /**
     * Check if any item matches predicate
     */
    fun any(predicate: (T) -> Boolean): Boolean = items.any(predicate)

    /**
     * Check if all items match predicate
     */
    fun all(predicate: (T) -> Boolean): Boolean = items.all(predicate)

    /**
     * Get paginated results
     * Demonstrates practical application of drop/take
     */
    fun paginate(page: Int, pageSize: Int): List<T> {
        require(page > 0) { "Page must be positive" }
        require(pageSize > 0) { "Page size must be positive" }

        return items
            .drop((page - 1) * pageSize)
            .take(pageSize)
    }

    /**
     * Execute action on each item
     * Demonstrates scope function
     */
    fun forEach(action: (T) -> Unit) {
        items.forEach(action)
    }

    /**
     * Execute action with index
     */
    fun forEachIndexed(action: (Int, T) -> Unit) {
        items.forEachIndexed(action)
    }

    /**
     * Find items with complex filtering using builder pattern
     * Demonstrates DSL-style API
     */
    class QueryBuilder<T : HasId>(private val repository: Repository<T>) {
        private val predicates = mutableListOf<(T) -> Boolean>()

        fun where(predicate: (T) -> Boolean): QueryBuilder<T> {
            predicates.add(predicate)
            return this
        }

        fun execute(): List<T> {
            return repository.items.filter { item ->
                predicates.all { predicate -> predicate(item) }
            }
        }
    }

    /**
     * Start a query
     * Returns a QueryBuilder for chaining
     */
    fun query(): QueryBuilder<T> = QueryBuilder(this)
}

/**
 * Interface for entities with an ID
 * Demonstrates interface as type constraint
 */
interface HasId {
    val id: Int
}

/**
 * Extension function for Repository
 * Demonstrates extension on generic types
 */
fun <T : HasId> Repository<T>.findByIds(ids: Collection<Int>): List<T> {
    return ids.mapNotNull { findById(it) }
}

/**
 * Infix function for readable queries
 */
infix fun <T : HasId> Repository<T>.having(predicate: (T) -> Boolean): List<T> {
    return findWhere(predicate)
}

/**
 * Higher-order extension demonstrating lazy evaluation concept
 */
fun <T : HasId> Repository<T>.lazyFilter(predicate: (T) -> Boolean): Sequence<T> {
    return findAll().asSequence().filter(predicate)
}
