package com.anchor.app.content

import org.junit.Assert.assertEquals
import org.junit.Test

class BibleReferenceLabelsTest {
    @Test fun translatesBookNamesWithoutChangingNumbers() {
        assertEquals("Efésios 3:17–19", BibleReferenceLabels.localized("Ephesians 3:17–19", true))
        assertEquals("1 João 4:19", BibleReferenceLabels.localized("1 John 4:19", true))
        assertEquals("João 3:16", BibleReferenceLabels.localized("John 3:16", true))
        assertEquals("Ephesians 3:17–19", BibleReferenceLabels.localized("Ephesians 3:17–19", false))
        assertEquals("Unknown 1:2", BibleReferenceLabels.localized("Unknown 1:2", true))
    }
}
