package com.pimluno.app.domain.parents

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ResetScopeTest {
    @Test fun all_clearsEveryChildDataArea() {
        assertEquals(DataArea.entries.toSet(), ResetScope.ALL.clears)
    }

    @Test fun singleScopes_clearExactlyOneArea() {
        assertEquals(setOf(DataArea.LEARNING), ResetScope.LEARNING.clears)
        assertEquals(setOf(DataArea.REWARDS), ResetScope.REWARDS.clears)
        assertEquals(setOf(DataArea.USAGE), ResetScope.USAGE.clears)
    }

    @Test fun languageAndSettings_areNeverPartOfAReset() {
        assertTrue(DataArea.entries.none { it.name.contains("LANG") || it.name.contains("SETTING") })
    }
}
