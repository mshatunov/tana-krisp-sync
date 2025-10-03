package com.youtubetotana.service

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.web.reactive.function.client.WebClient

class TanaServiceTest {

    private val tanaService = TanaService(WebClient.builder(), "test-token")

    @Test
    fun `sendToInbox should create the correct TanaRequest object`() {
        // Given
        val text = "Hello, Tana!"
        val expectedRequest = TanaRequest(nodes = listOf(TanaNode(name = text)))

        // When
        val actualRequest = tanaService.createTanaRequest(text)

        // Then
        assertEquals(expectedRequest, actualRequest)
    }
}
