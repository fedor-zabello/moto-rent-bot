package com.motorent.telegram.state

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.Duration
import java.time.Instant
import java.util.Optional

class DialogStateServiceTest {

    private val repository = mock<DialogStateRepository>()
    private val properties = DialogStateProperties(ttl = Duration.ofHours(24))
    private val service = DialogStateService(repository, properties)

    @Test
    fun `set and get transitions state`() {
        val entity = DialogStateEntity(telegramId = 1, state = DialogState.MAIN_MENU.name)
        whenever(repository.findById(1L)).thenReturn(Optional.of(entity))
        whenever(repository.save(any())).thenAnswer { it.arguments[0] as DialogStateEntity }

        service.set(1L, DialogState.SELECT_MOTORCYCLE, null)

        assertThat(entity.state).isEqualTo(DialogState.SELECT_MOTORCYCLE.name)
        assertThat(service.getState(1L)).isEqualTo(DialogState.SELECT_MOTORCYCLE)
    }

    @Test
    fun `reset returns state to main menu`() {
        val entity = DialogStateEntity(telegramId = 1, state = DialogState.SELECT_START_DATE.name)
        whenever(repository.findById(1L)).thenReturn(Optional.of(entity))
        whenever(repository.save(any())).thenAnswer { it.arguments[0] as DialogStateEntity }

        service.reset(1L)

        assertThat(entity.state).isEqualTo(DialogState.MAIN_MENU.name)
        assertThat(entity.context).isNull()
    }

    @Test
    fun `cleanup deletes expired states`() {
        val now = Instant.parse("2027-01-01T00:00:00Z")
        whenever(repository.deleteExpired(any())).thenReturn(3)

        val deleted = service.cleanupExpired(now)

        assertThat(deleted).isEqualTo(3)
        verify(repository).deleteExpired(now.minus(Duration.ofHours(24)))
    }
}
