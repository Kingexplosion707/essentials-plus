package com.sameerasw.essentials.island

import com.sameerasw.essentials.island.model.CompactCell
import com.sameerasw.essentials.island.model.CompactPlacement
import com.sameerasw.essentials.island.model.IslandItem
import com.sameerasw.essentials.island.state.Cancellable
import com.sameerasw.essentials.island.state.DelayScheduler
import com.sameerasw.essentials.island.state.IslandController
import org.junit.Assert.assertEquals
import org.junit.Test

/** Plus: Spicy Lyrics' island item keeps a side of the camera to itself in the live island. */
class LyricsTakeoverIslandTest {
    private val controller = IslandController(DelayScheduler { _, _ -> Cancellable { } })
    private val lyrics = "com.behnoud.spicylyrics:1"

    private fun item(key: String, priority: Int = 30) = IslandItem(
        key = key,
        priority = priority,
        placement = CompactPlacement.Dynamic,
        compact = listOf(CompactCell("$key.cell") {}),
    )

    private val arrangement get() = controller.state.value.arrangement

    @Test fun lyricsTakeOneSideAndTheClockTheOther() {
        controller.setItems("a", listOf(item("media"), item("time"), item(lyrics)))
        assertEquals(listOf("time.cell"), arrangement.before)
        assertEquals(listOf("$lyrics.cell"), arrangement.after)
        assertEquals(setOf("time", lyrics), arrangement.visibleItems)
    }

    @Test fun theIslandLaysOutAsUsualWhenTheLyricsGo() {
        controller.setItems("a", listOf(item("media"), item(lyrics)))
        assertEquals(setOf(lyrics), arrangement.visibleItems)
        controller.setItems("a", listOf(item("media")))
        assertEquals(setOf("media"), arrangement.visibleItems)
    }
}
