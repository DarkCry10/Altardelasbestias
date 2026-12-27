package com.example

import com.example.game.audio.MusicRotationQueue
import com.example.game.audio.MusicTrack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MusicRotationTest {
    private val sampleTracks = (1..11).map { MusicTrack(it, "Track $it") }

    @Test
    fun shuffleQueuePlaysAllTracksPerCycleWithoutImmediateRepeats() {
        val queue = MusicRotationQueue(sampleTracks, Random(42))
        var prev: MusicTrack? = null
        repeat(5) {
            val cycle = mutableSetOf<MusicTrack>()
            repeat(sampleTracks.size) {
                val track = queue.next()!!
                if (prev != null) {
                    assertNotEquals("Track repeated back-to-back", prev, track)
                }
                assertTrue("Duplicate track inside single cycle", cycle.add(track))
                prev = track
            }
            assertEquals(sampleTracks.size, cycle.size)
        }
    }

    @Test
    fun sequentialModeRotatesInOrder() {
        val queue = MusicRotationQueue(sampleTracks, Random(7))
        queue.shuffleEnabled = false
        val firstPass = (1..sampleTracks.size).map { queue.next() }
        assertEquals(sampleTracks, firstPass)
        assertEquals(sampleTracks.first(), queue.next())
    }

    @Test
    fun previousReturnsLastPlayedTrack() {
        val queue = MusicRotationQueue(sampleTracks, Random(99))
        val first = queue.next()
        val second = queue.next()
        assertNotEquals(first, second)
        assertEquals(first, queue.previous())
        assertEquals(second, queue.next())
    }
}
