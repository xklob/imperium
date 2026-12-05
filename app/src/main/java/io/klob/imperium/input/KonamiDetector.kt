package io.klob.imperium.input

import android.view.KeyEvent

enum class KonamiKey {
    UP,
    DOWN,
    LEFT,
    RIGHT,
    B,
    A,
}

enum class KonamiKeyResult {
    IGNORED,
    MATCHED_B,
    TRIGGERED,
}

class KonamiDetector {
    private val entered = mutableListOf<KonamiKey>()
    private val tapTimestamps = mutableListOf<Long>()

    fun onKey(key: KonamiKey?): KonamiKeyResult {
        if (key == null) {
            entered.clear()
            return KonamiKeyResult.IGNORED
        }

        entered.add(key)
        while (entered.isNotEmpty() && !isPrefix()) {
            entered.removeAt(0)
        }

        if (entered.size == SEQUENCE.size) {
            entered.clear()
            tapTimestamps.clear()
            return KonamiKeyResult.TRIGGERED
        }

        if (entered.size == SEQUENCE.size - 1 && key == KonamiKey.B) {
            return KonamiKeyResult.MATCHED_B
        }

        return KonamiKeyResult.IGNORED
    }

    fun onVersionTap(nowMs: Long): Boolean {
        tapTimestamps.removeAll { nowMs - it > TAP_WINDOW_MS || nowMs < it }
        tapTimestamps.add(nowMs)
        if (tapTimestamps.size >= REQUIRED_TAPS) {
            tapTimestamps.clear()
            entered.clear()
            return true
        }
        return false
    }

    fun resetKeys() {
        entered.clear()
    }

    fun resetAll() {
        entered.clear()
        tapTimestamps.clear()
    }

    private fun isPrefix(): Boolean {
        for (i in entered.indices) {
            if (entered[i] != SEQUENCE[i]) return false
        }
        return true
    }

    companion object {
        const val REQUIRED_TAPS = 7
        const val TAP_WINDOW_MS = 3_000L

        private val SEQUENCE = listOf(
            KonamiKey.UP,
            KonamiKey.UP,
            KonamiKey.DOWN,
            KonamiKey.DOWN,
            KonamiKey.LEFT,
            KonamiKey.RIGHT,
            KonamiKey.LEFT,
            KonamiKey.RIGHT,
            KonamiKey.B,
            KonamiKey.A,
        )
    }
}

class KonamiKeyHandler(
    private val detector: KonamiDetector,
) {
    private val consumedDownKeyCodes = mutableSetOf<Int>()

    fun reset() {
        detector.resetKeys()
        consumedDownKeyCodes.clear()
    }

    fun onKeyEvent(
        event: KeyEvent,
        ignoreInput: Boolean,
        rainbowOn: Boolean,
        onToggleRainbow: () -> Unit,
        onExitRainbow: () -> Unit,
    ): Boolean {
        if (ignoreInput) {
            reset()
            return false
        }

        if (event.action == KeyEvent.ACTION_UP) {
            return consumedDownKeyCodes.remove(event.keyCode)
        }

        if (event.action != KeyEvent.ACTION_DOWN) {
            return false
        }

        if (event.repeatCount > 0) {
            return event.keyCode in consumedDownKeyCodes
        }

        if (event.isCtrlPressed || event.isAltPressed || event.isMetaPressed || event.isShiftPressed) {
            detector.resetKeys()
            return false
        }

        if (event.keyCode == KeyEvent.KEYCODE_ESCAPE) {
            detector.resetKeys()
            if (rainbowOn) {
                consumedDownKeyCodes.add(event.keyCode)
                onExitRainbow()
                return true
            }
            return false
        }

        val key = mapKeyCode(event.keyCode)
        return when (detector.onKey(key)) {
            KonamiKeyResult.IGNORED -> false
            KonamiKeyResult.MATCHED_B -> {
                if (event.keyCode == KeyEvent.KEYCODE_BUTTON_B) {
                    consumedDownKeyCodes.add(event.keyCode)
                    true
                } else {
                    false
                }
            }

            KonamiKeyResult.TRIGGERED -> {
                consumedDownKeyCodes.add(event.keyCode)
                onToggleRainbow()
                true
            }
        }
    }

    companion object {
        fun mapKeyCode(keyCode: Int): KonamiKey? = when (keyCode) {
            KeyEvent.KEYCODE_DPAD_UP -> KonamiKey.UP
            KeyEvent.KEYCODE_DPAD_DOWN -> KonamiKey.DOWN
            KeyEvent.KEYCODE_DPAD_LEFT -> KonamiKey.LEFT
            KeyEvent.KEYCODE_DPAD_RIGHT -> KonamiKey.RIGHT
            KeyEvent.KEYCODE_B, KeyEvent.KEYCODE_BUTTON_B -> KonamiKey.B
            KeyEvent.KEYCODE_A, KeyEvent.KEYCODE_BUTTON_A -> KonamiKey.A
            else -> null
        }
    }
}
