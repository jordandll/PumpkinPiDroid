package com.example.pumpkinpiremote

enum class LedKind {
    Red,
    Green,
}

/**
 * One LED on the PumpkinPi board, with a tap target in normalized image space
 * (0..1 relative to the cropped board drawable).
 *
 * Side indices follow gpiozero LEDBoard `_order` of
 * `bottom, midbottom, middle, midtop, top`, matching RemoteRPi `server.py`.
 */
data class Led(
    val id: String,
    val command: String,
    val nx: Float,
    val ny: Float,
    val kind: LedKind,
)

object PumpkinLeds {
    /** Hit radius as a fraction of the displayed image width. */
    const val HIT_RADIUS: Float = 0.055f

    val all: List<Led> = listOf(
        Led("sides.left.4", "sides.left.4", 0.371f, 0.210f, LedKind.Red),
        Led("sides.right.4", "sides.right.4", 0.615f, 0.216f, LedKind.Red),
        Led("sides.left.3", "sides.left.3", 0.175f, 0.282f, LedKind.Red),
        Led("sides.right.3", "sides.right.3", 0.814f, 0.288f, LedKind.Red),
        Led("eyes.left", "eyes.left", 0.302f, 0.326f, LedKind.Green),
        Led("eyes.right", "eyes.right", 0.684f, 0.324f, LedKind.Green),
        Led("sides.left.2", "sides.left.2", 0.101f, 0.414f, LedKind.Red),
        Led("sides.right.2", "sides.right.2", 0.899f, 0.455f, LedKind.Red),
        Led("sides.left.1", "sides.left.1", 0.128f, 0.577f, LedKind.Red),
        Led("sides.right.1", "sides.right.1", 0.864f, 0.587f, LedKind.Red),
        Led("sides.left.0", "sides.left.0", 0.246f, 0.671f, LedKind.Red),
        Led("sides.right.0", "sides.right.0", 0.734f, 0.682f, LedKind.Red),
    )

    fun byId(id: String): Led? = all.find { it.id == id }

    /**
     * Nearest LED whose center is within [HIT_RADIUS] of the normalized tap.
     * [nx]/[ny] are in 0..1 image space (letterboxing already removed).
     */
    fun hitTest(nx: Float, ny: Float): Led? {
        val radiusSq = HIT_RADIUS * HIT_RADIUS
        var best: Led? = null
        var bestDistSq = radiusSq
        for (led in all) {
            val dx = led.nx - nx
            val dy = led.ny - ny
            val distSq = (dx * dx) + (dy * dy)
            if (distSq <= bestDistSq) {
                bestDistSq = distSq
                best = led
            }
        }
        return best
    }
}
