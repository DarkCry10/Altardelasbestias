package com.example.game.audio

import androidx.annotation.RawRes
import kotlin.random.Random

data class MusicTrack(
    @RawRes val resId: Int,
    val title: String,
)

/**
 * Shuffle-bag queue that interleaves all tracks before repeating any track,
 * and avoids playing the same track twice in a row when starting a new cycle.
 */
class MusicRotationQueue<T>(
    private val items: List<T>,
    private val random: Random = Random.Default,
) {
    private val bag: MutableList<T> = mutableListOf()
    private val history: ArrayDeque<T> = ArrayDeque()
    private var lastPlayed: T? = null

    var shuffleEnabled: Boolean = true
        set(value) {
            if (field != value) {
                field = value
                bag.clear()
            }
        }

    fun current(): T? = lastPlayed

    fun next(): T? {
        if (items.isEmpty()) return null
        if (bag.isEmpty()) {
            refillBag()
        }
        val nextItem = bag.removeAt(0)
        lastPlayed?.let { prev ->
            history.addLast(prev)
            while (history.size > 30) {
                history.removeFirst()
            }
        }
        lastPlayed = nextItem
        return nextItem
    }

    fun previous(): T? {
        if (items.isEmpty()) return null
        val prevItem = if (history.isNotEmpty()) history.removeLast() else return lastPlayed
        lastPlayed?.let { cur ->
            bag.add(0, cur)
        }
        lastPlayed = prevItem
        return prevItem
    }

    fun select(item: T): T? {
        if (item !in items) return null
        lastPlayed?.let { prev ->
            if (prev != item) {
                history.addLast(prev)
                while (history.size > 30) {
                    history.removeFirst()
                }
            }
        }
        bag.remove(item)
        if (!shuffleEnabled) {
            val idx = items.indexOf(item)
            bag.clear()
            for (offset in 1 until items.size) {
                bag.add(items[(idx + offset) % items.size])
            }
        }
        lastPlayed = item
        return item
    }

    fun peekUpcoming(count: Int): List<T> {
        if (items.isEmpty() || count <= 0) return emptyList()
        return bag.take(count)
    }

    private fun refillBag() {
        bag.clear()
        if (shuffleEnabled) {
            val shuffled = items.toMutableList()
            shuffled.shuffle(random)
            if (shuffled.size > 1 && lastPlayed != null && shuffled.first() == lastPlayed) {
                val swapIdx = 1 + random.nextInt(shuffled.size - 1)
                val tmp = shuffled[0]
                shuffled[0] = shuffled[swapIdx]
                shuffled[swapIdx] = tmp
            }
            bag.addAll(shuffled)
        } else {
            val startIdx = lastPlayed?.let { prev ->
                val idx = items.indexOf(prev)
                if (idx >= 0) (idx + 1) % items.size else 0
            } ?: 0
            for (offset in items.indices) {
                bag.add(items[(startIdx + offset) % items.size])
            }
        }
    }
}
