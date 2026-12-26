package com.motorent.telegram.handler

import com.motorent.telegram.BotAction
import com.motorent.telegram.BotUpdate

interface UpdateHandler {
    fun handle(update: BotUpdate): List<BotAction>
}
