package com.motorent.telegram.handler

import com.motorent.telegram.BotUpdate
import com.motorent.telegram.state.DialogState

/**
 * Validates that a callback query belongs to the current dialog state, so that
 * stale or malformed callbacks are handled gracefully instead of crashing.
 */
object CallbackValidator {

    fun isValid(callbackData: String?, currentState: DialogState): Boolean {
        if (callbackData.isNullOrBlank()) return false
        val statePrefix = callbackData.substringBefore(':')
        val expectedState = runCatching { DialogState.valueOf(statePrefix) }.getOrNull()
        return expectedState != null && expectedState == currentState
    }
}
