package com.motorent.telegram.handler

import com.motorent.telegram.BotAction
import com.motorent.telegram.BotUpdate
import com.motorent.telegram.keyboard.MainMenuKeyboard
import com.motorent.telegram.message.Messages
import com.motorent.telegram.state.DialogState
import com.motorent.telegram.state.DialogStateService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup

class TelegramUpdateHandlerTest {

    private val dialogStateService = mock<DialogStateService>()
    private val rentalScenarioHandler = mock<RentalScenarioHandler>()
    private val handler = TelegramUpdateHandler(dialogStateService, rentalScenarioHandler)

    @Test
    fun `start command resets state and shows main menu`() {
        whenever(dialogStateService.getState(1L)).thenReturn(DialogState.MAIN_MENU)

        val actions = handler.handle(BotUpdate(chatId = 1, text = "/start"))

        verify(dialogStateService).reset(1L)
        val send = actions.filterIsInstance<BotAction.SendMessage>().single()
        assertThat(send.text).isEqualTo(Messages.START)
        assertThat((send.replyMarkup as ReplyKeyboardMarkup).keyboard.flatMap { it }).hasSize(4)
    }

    @Test
    fun `cancel resets state to main menu`() {
        whenever(dialogStateService.getState(1L)).thenReturn(DialogState.MAIN_MENU)

        val actions = handler.handle(BotUpdate(chatId = 1, text = Messages.CANCEL))

        verify(dialogStateService).reset(1L)
        assertThat(actions.filterIsInstance<BotAction.SendMessage>().single().text).isEqualTo(Messages.CANCELLED)
    }

    @Test
    fun `rent button starts the rental scenario`() {
        whenever(dialogStateService.getState(1L)).thenReturn(DialogState.MAIN_MENU)

        handler.handle(BotUpdate(chatId = 1, text = MainMenuKeyboard.RENT))

        verify(rentalScenarioHandler).start(any())
    }

    @Test
    fun `cancel during rental delegates to the rental handler`() {
        whenever(dialogStateService.getState(1L)).thenReturn(DialogState.SELECT_START_DATE)

        handler.handle(BotUpdate(chatId = 1, text = Messages.CANCEL))

        verify(rentalScenarioHandler).cancel(any())
    }

    @Test
    fun `stale callback does not crash and resets state`() {
        whenever(dialogStateService.getState(1L)).thenReturn(DialogState.MAIN_MENU)

        val actions = handler.handle(
            BotUpdate(chatId = 1, callbackQueryId = "cb1", callbackData = "SELECT_START_DATE:2027-01-10")
        )

        verify(dialogStateService).reset(1L)
        assertThat(actions.any { it is BotAction.AnswerCallback }).isTrue()
        assertThat(actions.filterIsInstance<BotAction.SendMessage>().single().text).isEqualTo(Messages.STALE_CALLBACK)
    }

    @Test
    fun `invalid callback data is rejected`() {
        whenever(dialogStateService.getState(1L)).thenReturn(DialogState.SELECT_START_DATE)

        val actions = handler.handle(
            BotUpdate(chatId = 1, callbackQueryId = "cb1", callbackData = "garbage")
        )

        verify(dialogStateService).reset(1L)
        assertThat(actions.any { it is BotAction.AnswerCallback }).isTrue()
    }
}
