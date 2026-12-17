package com.example

import com.example.model.DrivingMode
import com.example.model.estimateDriveMinutes
import com.example.model.estimateRangeKm
import com.example.model.haversineKm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun haversineKm_calculatesRealisticIstanbulDistance() {
        // Kadıköy -> Levent (~10 km air distance)
        val dist = haversineKm(40.9906, 29.0292, 41.0782, 29.0112)
        assertTrue("Expected distance ~9.8 km, got $dist", dist in 8.5..11.5)
    }

    @Test
    fun estimateDriveMinutes_scalesWithDistance() {
        assertTrue(estimateDriveMinutes(14.0) >= 15)
        assertEquals(1, estimateDriveMinutes(0.05))
    }

    @Test
    fun estimateRangeKm_respectsDrivingModes() {
        val eco = estimateRangeKm(80, DrivingMode.ECO)
        val normal = estimateRangeKm(80, DrivingMode.NORMAL)
        val sport = estimateRangeKm(80, DrivingMode.SPORT)
        assertTrue(eco > normal && normal > sport)
    }
}
