package com.motorent.telegram.state

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.Instant

interface DialogStateRepository : JpaRepository<DialogStateEntity, Long> {

    @Modifying
    @Query("delete from DialogStateEntity e where e.updatedAt < :cutoff")
    fun deleteExpired(@Param("cutoff") cutoff: Instant): Int
}
