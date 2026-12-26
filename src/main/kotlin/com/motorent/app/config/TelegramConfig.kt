package com.motorent.app.config

import com.motorent.telegram.MotorentTelegramBot
import com.motorent.telegram.TelegramProperties
import com.motorent.telegram.handler.UpdateHandler
import org.slf4j.LoggerFactory
import org.springframework.boot.ApplicationRunner
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.telegram.telegrambots.meta.TelegramBotsApi
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession

@Configuration
@EnableConfigurationProperties(TelegramProperties::class)
class TelegramConfig {

    private val log = LoggerFactory.getLogger(TelegramConfig::class.java)

    @Bean
    fun telegramBotsApi(): TelegramBotsApi = TelegramBotsApi(DefaultBotSession::class.java)

    @Bean
    fun telegramBot(properties: TelegramProperties, updateHandler: UpdateHandler): MotorentTelegramBot =
        MotorentTelegramBot(properties.token, properties.username, updateHandler)

    @Bean
    fun telegramBotRegistrar(
        botsApi: TelegramBotsApi,
        bot: MotorentTelegramBot,
        properties: TelegramProperties,
    ): ApplicationRunner =
        ApplicationRunner {
            if (properties.token.isBlank()) {
                log.info("Telegram bot token is not configured; skipping long-polling registration")
            } else {
                botsApi.registerBot(bot)
            }
        }
}
