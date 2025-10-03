package com.youtubetotana.service

import com.google.api.client.auth.oauth2.Credential
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.json.JsonFactory
import com.google.api.client.json.gson.GsonFactory
import com.google.api.client.util.store.FileDataStoreFactory
import com.google.api.services.youtube.YouTube
import com.google.api.services.youtube.YouTubeScopes
import com.google.api.services.youtube.model.PlaylistItem
import com.google.gson.JsonParser
import org.jsoup.Jsoup
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.WebClient
import java.io.File
import java.io.InputStreamReader

@Service
class YouTubeService(
    @Value("\${app.home}") private val appHome: String,
    @Value("\${youtube.playlist.id}") private val playlistId: String,
    private val webClientBuilder: WebClient.Builder
) {
    private val jsonFactory: JsonFactory = GsonFactory.getDefaultInstance()
    private val httpTransport: NetHttpTransport = GoogleNetHttpTransport.newTrustedTransport()
    private val webClient: WebClient = webClientBuilder.build()

    private fun getCredentials(): Credential {
        val clientSecretsStream = YouTubeService::class.java.getResourceAsStream("/client_secrets.json")
            ?: throw Exception("client_secrets.json not found")

        val clientSecrets = GoogleClientSecrets.load(jsonFactory, InputStreamReader(clientSecretsStream))

        val flow = GoogleAuthorizationCodeFlow.Builder(httpTransport, jsonFactory, clientSecrets, listOf(YouTubeScopes.YOUTUBE_READONLY))
            .setDataStoreFactory(FileDataStoreFactory(File(appHome)))
            .setAccessType("offline")
            .build()

        val receiver = LocalServerReceiver.Builder().setPort(8888).build()
        return AuthorizationCodeInstalledApp(flow, receiver).authorize("user")
    }

    private val youtube: YouTube by lazy {
        YouTube.Builder(httpTransport, jsonFactory, getCredentials())
            .setApplicationName("youtube-to-tana")
            .build()
    }

    fun getLatestVideos(): List<PlaylistItem> {
        val request = youtube.playlistItems().list(listOf("snippet", "contentDetails"))
        request.playlistId = playlistId
        request.maxResults = 10

        return request.execute().items
    }

    fun getTranscript(videoId: String): String {
        return try {
            val videoUrl = "https://www.youtube.com/watch?v=$videoId"
            val html = webClient.get().uri(videoUrl).retrieve().bodyToMono(String::class.java).block()
                ?: return "Could not retrieve video page for video ID: $videoId"

            val transcriptUrl = extractTranscriptUrlFromHtml(html)
                ?: return "No English transcript found for video ID: $videoId"

            val transcriptXml = webClient.get().uri(transcriptUrl).retrieve().bodyToMono(String::class.java).block()
                ?: return "Could not retrieve transcript from URL for video ID: $videoId"

            parseTranscriptXml(transcriptXml)
        } catch (e: Exception) {
            "Could not retrieve transcript for video ID: $videoId. Error: ${e.message}"
        }
    }

    fun extractTranscriptUrlFromHtml(html: String): String? {
        val doc = Jsoup.parse(html)
        val scripts = doc.getElementsByTag("script")
        val ytInitialPlayerResponseScript = scripts.find { it.data().contains("ytInitialPlayerResponse") }
            ?: return null

        val scriptData = ytInitialPlayerResponseScript.data()
        val jsonString = scriptData.substringAfter("var ytInitialPlayerResponse = ").substringBefore(";</script>")
        val json = JsonParser.parseString(jsonString).asJsonObject

        val captionTracks = json.getAsJsonObject("captions")
            ?.getAsJsonObject("playerCaptionsTracklistRenderer")
            ?.getAsJsonArray("captionTracks")
            ?: return null

        return captionTracks.firstOrNull { it.asJsonObject.get("languageCode").asString == "en" }
            ?.asJsonObject?.get("baseUrl")?.asString
    }

    fun parseTranscriptXml(xml: String): String {
        val transcriptDoc = Jsoup.parse(xml)
        return transcriptDoc.getElementsByTag("text").joinToString("\n") { it.text() }
    }
}
