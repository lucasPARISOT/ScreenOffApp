package com.lucas.screenoffapp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AdminFlowTest {
    @Test
    fun applicationIdMatchesTheScreenOffAppNamespace() {
        assertEquals("com.lucas.screenoffapp", BuildConfig.APPLICATION_ID)
    }

    @Test
    fun versionNameIsConfigured() {
        assertTrue(BuildConfig.VERSION_NAME.isNotBlank())
    }

    @Test
    fun intentionalFailureIsReportedIndependently() {
        assertEquals("the test runner should mark this failure", "this assertion intentionally fails")
    }
}
