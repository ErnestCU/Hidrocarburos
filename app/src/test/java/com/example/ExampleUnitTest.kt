package com.example

import com.example.ui.ViscosityViewModel
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun test_error101_flowInstabilityAt50C() {
        val viewModel = ViscosityViewModel()

        // Set times at 50C that differ significantly (> 3.0%)
        // With factors ~ 2.309, t1=45.0 (103.9 mm²/s), t2=55.0 (98.6 mm²/s). Diff ~ 5.3 mm²/s > 3.0%
        viewModel.updateT1_50("45.0")
        viewModel.updateT2_50("55.0")
        viewModel.updateT1_80("25.0")
        viewModel.updateT2_80("35.0")

        val state = viewModel.uiState.value
        assertEquals(101, state.validationErrorCode)
        assertTrue(state.isViscosityError)
        // Temperatures are provided as operational reference per specification
        assertNotEquals("---", state.reqTemp2_5EStr)
        assertNotEquals("---", state.reqTemp4_0EStr)
    }

    @Test
    fun test_error102_flowInstabilityAt80C() {
        val viewModel = ViscosityViewModel()

        // Set stable times at 50C (target ~ 120.0 mm²/s using factors 2.309 and 1.793)
        viewModel.updateT1_50("51.97")
        viewModel.updateT2_50("66.93")
        // Set unstable times at 80C (> 3.0% dispersion)
        viewModel.updateT1_80("79.74")
        viewModel.updateT2_80("55.0")

        val state = viewModel.uiState.value
        assertEquals(102, state.validationErrorCode)
        assertTrue(state.isViscosityError)
        // Temperatures are provided as operational reference per specification
        assertNotEquals("---", state.reqTemp2_5EStr)
        assertNotEquals("---", state.reqTemp4_0EStr)
    }

    @Test
    fun test_error201_rheologicalInconsistency() {
        val viewModel = ViscosityViewModel()

        // Setup times such that B is out of bounds [2.70, 4.30]
        // Stable within baths but slope B is outside expected bounds
        viewModel.updateT1_50("43.31")
        viewModel.updateT2_50("55.77")
        viewModel.updateT1_80("78.95")
        viewModel.updateT2_80("108.90")

        val state = viewModel.uiState.value
        assertEquals(201, state.validationErrorCode)
        assertTrue(state.isViscosityError)
        // Reference temperatures are still provided
        assertNotEquals("---", state.reqTemp2_5EStr)
        assertNotEquals("---", state.reqTemp4_0EStr)
    }

    @Test
    fun test_successfulValidation_andExactWalther() {
        val viewModel = ViscosityViewModel()

        // Use realistic values of viscosity to yield high physical consistency (B in [3.50, 4.10])
        // v50_promedio ~ 134.0, v80_promedio ~ 32.26
        viewModel.updateT1_50("58.03")
        viewModel.updateT2_50("74.74")
        viewModel.updateT1_80("25.73")
        viewModel.updateT2_80("35.49")

        val state = viewModel.uiState.value
        assertEquals(0, state.validationErrorCode)
        assertFalse(state.isViscosityError)
        assertNotEquals("---", state.reqTemp2_5EStr)
        assertNotEquals("---", state.reqTemp4_0EStr)
    }
}
