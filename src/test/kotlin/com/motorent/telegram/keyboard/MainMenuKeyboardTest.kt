package com.motorent.telegram.keyboard

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class MainMenuKeyboardTest {

    @Test
    fun `main menu has exactly four buttons`() {
        val markup = MainMenuKeyboard.build()
        assertThat(markup.keyboard.flatMap { it }).hasSize(4)
    }
}
