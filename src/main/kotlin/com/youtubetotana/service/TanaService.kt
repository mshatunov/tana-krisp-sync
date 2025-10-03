package com.youtubetotana.service

import org.springframework.beans.factory.annotation.Value
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.WebClient
import reactor.core.publisher.Mono

data class TanaNode(
    val name: String,
    val description: String? = null
)

data class TanaRequest(
    val targetNodeId: String = "INBOX",
    val nodes: List<TanaNode>
)

@Service
class TanaService(
    private val webClientBuilder: WebClient.Builder,
    @Value("\${tana.api.token}") private val tanaApiToken: String
) {

    private val webClient: WebClient = webClientBuilder.baseUrl("https://europe-west1-tagr-prod.cloudfunctions.net").build()

    fun sendToInbox(text: String): Mono<String> {
        val tanaRequest = createTanaRequest(text)
        return webClient.post()
            .uri("/addToNodeV2")
            .contentType(MediaType.APPLICATION_JSON)
            .header("Authorization", "Bearer $tanaApiToken")
            .bodyValue(tanaRequest)
            .retrieve()
            .bodyToMono(String::class.java)
    }

    fun createTanaRequest(text: String): TanaRequest {
        return TanaRequest(nodes = listOf(TanaNode(name = text)))
    }
}
