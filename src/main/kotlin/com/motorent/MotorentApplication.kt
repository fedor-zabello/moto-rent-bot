package com.motorent

import com.motorent.telegram.state.DialogStateProperties
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties(DialogStateProperties::class)
class MotorentApplication

fun main(args: Array<String>) {
    runApplication<MotorentApplication>(*args)
}
