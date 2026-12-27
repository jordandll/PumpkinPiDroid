package com.example.pumpkinpiremote

import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LedHitTestTest {

    @Test
    fun boardHasTwelveLeds() {
        assertEquals(12, PumpkinLeds.all.size)
    }

    @Test
    fun commandsMatchRemoteRpiProtocol() {
        val expected = setOf(
            "sides.left.0",
            "sides.left.1",
            "sides.left.2",
            "sides.left.3",
            "sides.left.4",
            "sides.right.0",
            "sides.right.1",
            "sides.right.2",
            "sides.right.3",
            "sides.right.4",
            "eyes.left",
            "eyes.right",
        )
        assertEquals(expected, PumpkinLeds.all.map { it.command }.toSet())
        PumpkinLeds.all.forEach { led ->
            assertEquals(led.id, led.command)
        }
    }

    @Test
    fun monitorResponseParsesActiveLedIds() {
        assertEquals(
            setOf("eyes.left", "sides.right.4"),
            parseMonitorResponse("eyes.left\nsides.right.4"),
        )
    }

    @Test
    fun monitorResponseParsesNoLedsOn() {
        assertEquals(emptySet<String>(), parseMonitorResponse("none"))
    }

    @Test
    fun serverBusyWarningIsRecognized() {
        assertTrue(isServerBusyWarning(SERVER_BUSY_WARNING))
        assertTrue(isServerBusyWarning("prefix $SERVER_BUSY_WARNING"))
    }

    @Test
    fun unrelatedServerResponseIsNotRecognizedAsBusyWarning() {
        assertTrue(!isServerBusyWarning("commands accepted"))
    }

    @Test(expected = IOException::class)
    fun monitorResponseRejectsUnknownLedIds() {
        parseMonitorResponse("eyes.left\nnot.an.led")
    }

    @Test(expected = IOException::class)
    fun monitorResponseRejectsEmptyResponse() {
        parseMonitorResponse("")
    }

    @Test
    fun eyesAreGreenAndSidesAreRed() {
        PumpkinLeds.all.forEach { led ->
            val expected = if (led.id.startsWith("eyes.")) LedKind.Green else LedKind.Red
            assertEquals(led.id, expected, led.kind)
        }
    }

    @Test
    fun tappingEachLedCenterHitsThatLed() {
        PumpkinLeds.all.forEach { led ->
            val hit = PumpkinLeds.hitTest(led.nx, led.ny)
            assertNotNull("expected hit for ${led.id}", hit)
            assertEquals(led.id, hit!!.id)
        }
    }

    @Test
    fun tappingSlightlyOffCenterStillHits() {
        val led = PumpkinLeds.byId("eyes.left")!!
        val offset = PumpkinLeds.HIT_RADIUS * 0.4f
        val hit = PumpkinLeds.hitTest(led.nx + offset, led.ny)
        assertEquals("eyes.left", hit?.id)
    }

    @Test
    fun tappingFaceCenterMisses() {
        assertNull(PumpkinLeds.hitTest(0.50f, 0.48f))
    }

    @Test
    fun tappingStemMisses() {
        assertNull(PumpkinLeds.hitTest(0.50f, 0.05f))
    }

    @Test
    fun leftSideIndicesIncreaseTowardTheStem() {
        val left = (0..4).map { PumpkinLeds.byId("sides.left.$it")!! }
        for (i in 0 until 4) {
            assertTrue(
                "sides.left.$i should be below sides.left.${i + 1}",
                left[i].ny > left[i + 1].ny,
            )
        }
    }

    @Test
    fun rightSideIndicesIncreaseTowardTheStem() {
        val right = (0..4).map { PumpkinLeds.byId("sides.right.$it")!! }
        for (i in 0 until 4) {
            assertTrue(
                "sides.right.$i should be below sides.right.${i + 1}",
                right[i].ny > right[i + 1].ny,
            )
        }
    }
}
