package com.motorent.telegram.handler

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class PhoneNumberTest {

    @Test
    fun `russian 8 prefix normalizes to plus 7`() {
        assertThat(PhoneNumber.normalize("89990001122")).isEqualTo("+79990001122")
    }

    @Test
    fun `russian 7 prefix normalizes to plus 7`() {
        assertThat(PhoneNumber.normalize("79990001122")).isEqualTo("+79990001122")
    }

    @Test
    fun `already international number is preserved`() {
        assertThat(PhoneNumber.normalize("+79990001122")).isEqualTo("+79990001122")
    }

    @Test
    fun `spaces dashes and parentheses are stripped`() {
        assertThat(PhoneNumber.normalize("8 (900) 123-45-67")).isEqualTo("+79001234567")
    }

    @Test
    fun `foreign country code is preserved`() {
        assertThat(PhoneNumber.normalize("+15551234567")).isEqualTo("+15551234567")
    }

    @Test
    fun `non numeric input is rejected`() {
        assertThat(PhoneNumber.normalize("abc")).isNull()
        assertThat(PhoneNumber.normalize("; DROP TABLE users; --")).isNull()
    }

    @Test
    fun `too short or too long numbers are rejected`() {
        assertThat(PhoneNumber.normalize("123")).isNull()
        assertThat(PhoneNumber.normalize("1234567890123456")).isNull()
    }

    @Test
    fun `blank input is rejected`() {
        assertThat(PhoneNumber.normalize(null)).isNull()
        assertThat(PhoneNumber.normalize("   ")).isNull()
    }
}
