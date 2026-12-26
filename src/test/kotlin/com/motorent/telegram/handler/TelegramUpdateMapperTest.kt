package com.motorent.telegram.handler

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.telegram.telegrambots.meta.api.objects.CallbackQuery
import org.telegram.telegrambots.meta.api.objects.Chat
import org.telegram.telegrambots.meta.api.objects.Contact
import org.telegram.telegrambots.meta.api.objects.Message
import org.telegram.telegrambots.meta.api.objects.Update
import org.telegram.telegrambots.meta.api.objects.User

class TelegramUpdateMapperTest {

    @Test
    fun `maps text message`() {
        val update = Update().apply {
            message = Message().apply {
                chat = Chat().apply { id = 123L }
                text = "/start"
                from = User().apply { id = 456L }
            }
        }

        val botUpdate = TelegramUpdateMapper.toBotUpdate(update)

        assertThat(botUpdate?.chatId).isEqualTo(123L)
        assertThat(botUpdate?.text).isEqualTo("/start")
        assertThat(botUpdate?.userTelegramId).isEqualTo(456L)
    }

    @Test
    fun `maps callback query`() {
        val update = Update().apply {
            callbackQuery = CallbackQuery().apply {
                id = "cb1"
                data = "SELECT_START_DATE:2027-01-10"
                message = Message().apply { chat = Chat().apply { id = 123L } }
                from = User().apply { id = 456L }
            }
        }

        val botUpdate = TelegramUpdateMapper.toBotUpdate(update)

        assertThat(botUpdate?.chatId).isEqualTo(123L)
        assertThat(botUpdate?.callbackQueryId).isEqualTo("cb1")
        assertThat(botUpdate?.callbackData).isEqualTo("SELECT_START_DATE:2027-01-10")
    }

    @Test
    fun `maps name and contact from raw update`() {
        val update = Update().apply {
            message = Message().apply {
                chat = Chat().apply { id = 123L }
                from = User().apply { id = 456L; firstName = "Иван"; lastName = "Петров" }
                contact = Contact().apply {
                    phoneNumber = "+79990001122"
                    firstName = "Иван"
                    lastName = "Петров"
                }
            }
        }

        val botUpdate = TelegramUpdateMapper.toBotUpdate(update)

        assertThat(botUpdate?.userTelegramId).isEqualTo(456L)
        assertThat(botUpdate?.firstName).isEqualTo("Иван")
        assertThat(botUpdate?.lastName).isEqualTo("Петров")
        assertThat(botUpdate?.contactPhone).isEqualTo("+79990001122")
        assertThat(botUpdate?.text).isNull()
    }
}
