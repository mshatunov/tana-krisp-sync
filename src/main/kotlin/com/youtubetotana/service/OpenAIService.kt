package com.youtubetotana.service

import com.aallam.openai.api.chat.ChatCompletionRequest
import com.aallam.openai.api.chat.ChatMessage
import com.aallam.openai.api.chat.ChatRole
import com.aallam.openai.api.model.ModelId
import com.aallam.openai.client.OpenAI
import kotlinx.coroutines.runBlocking
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service

@Service
class OpenAIService(
    @Value("\${openai.api.key}") private val openaiApiKey: String
) {

    private val openAI = OpenAI(openaiApiKey)

    fun generateNotes(transcript: String): String {
        val chatCompletionRequest = ChatCompletionRequest(
            model = ModelId("gpt-3.5-turbo"),
            messages = listOf(
                ChatMessage(
                    role = ChatRole.System,
                    content = "You are a helpful assistant that summarizes YouTube video transcripts. Create a concise summary of the following transcript, highlighting the key points and any action items."
                ),
                ChatMessage(
                    role = ChatRole.User,
                    content = transcript
                )
            )
        )
        return runBlocking {
            val completion = openAI.chatCompletion(chatCompletionRequest)
            completion.choices.first().message.content ?: ""
        }
    }
}
