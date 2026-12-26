package com.motorent.rental.context

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.time.LocalDate

class RentalContextCodecTest {

    private val codec = RentalContextCodec()

    @Test
    fun `context survives serialize and deserialize`() {
        val context = RentalContext(
            motorcycleId = "m1",
            startDate = LocalDate.of(2027, 1, 10),
            endDate = LocalDate.of(2027, 1, 13),
            customerId = "c1",
            idempotencyKey = "1:m1:2027-01-10:2027-01-13",
        )

        val json = codec.serialize(context)
        val restored = codec.deserialize(json)

        assertThat(restored).isEqualTo(context)
    }

    @Test
    fun `null context deserializes to empty`() {
        assertThat(codec.deserialize(null)).isEqualTo(RentalContext())
    }

    @Test
    fun `dates are serialized as iso strings`() {
        val json = codec.serialize(RentalContext(startDate = LocalDate.of(2027, 1, 10)))

        assertThat(json).contains("2027-01-10")
    }
}
