package com.example

import com.example.data.local.RolloProgress
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TutorialPlayFlowTest {
    @Test
    fun firstPlayOpensTutorial() {
        assertFalse(RolloProgress.shouldStartRun(false))
    }

    @Test
    fun laterPlayStartsRunDirectly() {
        assertTrue(RolloProgress.shouldStartRun(true))
    }
}
