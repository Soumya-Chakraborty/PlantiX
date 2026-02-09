package com.example.plantix.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class PlantixUiStateTest {

    @Test
    fun defaultState_isIdle() {
        val state = PlantixUiState()
        assertFalse(state.isLoading)
        assertNull(state.error)
        assertFalse(state.predictions.isNotEmpty())
    }
}
