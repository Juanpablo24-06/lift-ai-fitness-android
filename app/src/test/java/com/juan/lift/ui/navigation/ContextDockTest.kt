package com.juan.lift.ui.navigation

import androidx.compose.ui.graphics.Color
import org.junit.Assert.*
import org.junit.Test

class ContextDockTest {
    @Test fun keyboardInsetsDoNotDoubleCountNavigationOrLeaveANegativeFooterInset() {
        for (navigation in listOf(0, 24, 48)) {
            for (keyboard in listOf(0, 12, 24, 300)) {
                val inset = dockNavigationInset(navigation, keyboard)
                assertTrue(inset >= 0)
                assertEquals(maxOf(navigation, keyboard), keyboard + inset)
            }
        }
        assertEquals(24, dockNavigationInset(24, 0))
        assertEquals(12, dockNavigationInset(24, 12))
        assertEquals(0, dockNavigationInset(24, 300))
    }

    @Test fun floatingCreateAnchorIsRelativeToTheSameMeasuredDockOnEveryTab() {
        for (width in listOf(240f, 328f, 392f)) {
            for (player in listOf(false, true)) {
                val g = dockGeometry(width, 0f, false, player, null)
                val dock = androidx.compose.ui.geometry.Rect(16f, 700f - g.height, 16f + width, 700f)
                val anchor = quickCreateAnchor(dock, 58f, 18f, 6f)
                assertEquals(58f, anchor.width, 0f)
                assertEquals(dock.top - 18f, anchor.bottom, 0f)
                assertEquals(dock.right - 6f, anchor.right, 0f)
                // Edit can be measured at frame zero even with a miniplayer, before any reveal.
                assertTrue(g.rowHeight > 0f)
                assertTrue(g.secondaryWidth > 0f)
            }
        }
    }

    private fun presentation(entry: String = "session", height: Float = 50f, secondary: Boolean = true,
                             owner: Any = Any(), hidden: Boolean = false, click: () -> Unit = {}) =
        ContextDockPresentation(owner, entry, AppRoute.ACTIVE_SESSION,
            DockAction("Finalizar", Color.Green, Color.White, onClick = click),
            if (secondary) DockAction("Enfoque", Color.Magenta, Color.White, onClick = {}) else null,
            height, 112f, hidden)

    @Test fun retainedOutgoingEntryCannotReplaceOrRemoveReopenedControls() {
        val registry = ContextDockRegistry()
        val first = presentation("session-1")
        val incoming = presentation("session-2")
        registry.register(first, "session-1")
        assertNull(registry.forEntry(first.route, "session-2"))
        assertSame(first, registry.forEntry(first.route, "session-1"))
        registry.register(incoming, "session-2")
        registry.register(first, "session-2")
        registry.release(first.route, first.owner)
        assertSame(incoming, registry.entries[incoming.route])
        registry.release(incoming.route, incoming.owner)
        assertTrue(registry.entries.isEmpty())
    }

    @Test fun presentationUpdatesPreserveRealCallbackAndHiddenState() {
        val registry = ContextDockRegistry()
        val owner = Any()
        var clicks = 0
        val before = presentation(owner = owner)
        val after = presentation(owner = owner, secondary = false, height = 56f, hidden = true) { clicks++ }
        registry.register(before, "session")
        registry.register(after, "session")
        val actual = registry.entries[AppRoute.ACTIVE_SESSION]!!
        assertTrue(actual.hidden)
        assertNull(actual.secondary)
        actual.primary.onClick()
        assertEquals(1, clicks)
        registry.release(actual.route, owner)
        assertTrue(registry.entries.isEmpty())
    }

    @Test fun mainMiniplayerRoutineAndSessionHaveExactResponsiveEndpoints() {
        for (width in listOf(240f, 328f, 392f)) {
            assertEquals(68f, dockGeometry(width, 0f, false, false, null).height, 0f)
            assertEquals(138f, dockGeometry(width, 0f, false, true, null).height, 0f)
            val routine = dockGeometry(width, 1f, false, true, null)
            assertEquals(64f, routine.height, 0f)
            assertEquals(0f, routine.playerHeight, 0f)
            assertEquals(1f, routine.split, 0f)
            val manual = dockGeometry(width, 1f, false, true, presentation())
            assertEquals(50f, manual.height, 0f)
            assertEquals(112f, manual.secondaryWidth, 0f)
            assertEquals(0f, manual.playerHeight, 0f)
            for (height in listOf(50f, 56f, 64f)) {
                val single = dockGeometry(width, 1f, false, true, presentation(height = height, secondary = false))
                assertEquals(height, single.height, 0f)
                assertEquals(0f, single.secondaryWidth, 0f)
                assertEquals(0f, single.split, 0f)
                assertEquals(1f, single.contextMix, 0f)
            }
        }
    }

    @Test fun miniplayerContractionFollowsCardClockAndReversesExactly() {
        val forward = (0..100).map { dockGeometry(328f, it / 100f, false, true, null) }
        val reverse = (100 downTo 0).map { dockGeometry(328f, it / 100f, false, true, null) }
        assertEquals(forward, reverse.reversed())
        forward.zipWithNext().forEach { (a,b) -> assertTrue(b.height <= a.height) }
        assertEquals(101f, forward[50].height, .001f)
    }

    @Test fun onlyRoutesWithFixedActionsOptIntoSharedFooter() {
        assertTrue(routeHasContextDock(AppRoute.ACTIVE_SESSION))
        assertTrue(routeHasContextDock(AppRoute.CREAR_RUTINA_1))
        assertTrue(routeHasContextDock(AppRoute.CREAR_EJERCICIO))
        assertTrue(routeHasContextDock(AppRoute.CREAR_RUTINA_ADD_EXERCISE))
        assertTrue(routeHasContextDock(AppRoute.CREAR_EJERCICIO_SECONDARY_MUSCLES))
        assertFalse(routeHasContextDock(AppTab.HOY.route))
        assertFalse(routeHasContextDock("exercise-detail"))
        assertFalse(routeHasContextDock(null))
    }
}
