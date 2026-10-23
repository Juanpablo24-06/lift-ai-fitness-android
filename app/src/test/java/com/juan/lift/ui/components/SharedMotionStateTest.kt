package com.juan.lift.ui.components

import org.junit.Assert.*
import org.junit.Test

class SharedMotionStateTest {
    @Test fun visibleSourceAndDestinationShareAnIdentityAcrossDifferentOwners() {
        assertEquals(sharedMotionParticipantKey("routine:name", true, Any()),
            sharedMotionParticipantKey("routine:name", true, Any()))
    }

    @Test fun hiddenPagerAndSceneParticipantsCannotStealAMatchingIdentity() {
        val first = Any()
        val second = Any()
        val visible = sharedMotionParticipantKey("routine:name", true, first)
        val hidden = sharedMotionParticipantKey("routine:name", false, first)
        assertNotEquals(visible, hidden)
        assertNotEquals(hidden, sharedMotionParticipantKey("routine:name", false, second))
        assertEquals(hidden, sharedMotionParticipantKey("routine:name", false, first))
        assertEquals(visible, sharedMotionParticipantKey("routine:name", true, second))
    }

    @Test fun completingTheFadeCannotRemoveAStillMovingSharedSource() {
        assertFalse(motionRetentionReady(0f, false, true))
        assertFalse(motionRetentionReady(.001f, false, false))
        assertFalse(motionRetentionReady(0f, true, false))
        assertTrue(motionRetentionReady(0f, false, false))
    }
}
