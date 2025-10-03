package com.youtubetotana.service

import com.google.api.services.youtube.model.PlaylistItem
import com.google.api.services.youtube.model.PlaylistItemContentDetails
import com.google.api.services.youtube.model.PlaylistItemSnippet
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Test
import reactor.core.publisher.Mono

class SyncServiceTest {

    private val youTubeService = mockk<YouTubeService>(relaxed = true)
    private val openAIService = mockk<OpenAIService>(relaxed = true)
    private val tanaService = mockk<TanaService>(relaxed = true)

    private val syncService = SyncService(youTubeService, openAIService, tanaService)

    @Test
    fun `syncYoutubeToTana should process new videos`() {
        // Given
        val video1 = PlaylistItem().apply {
            contentDetails = PlaylistItemContentDetails().setVideoId("video1")
            snippet = PlaylistItemSnippet().setTitle("Video 1")
        }
        val videos = listOf(video1)

        every { youTubeService.getLatestVideos() } returns videos
        every { youTubeService.getTranscript("video1") } returns "Transcript 1"
        every { openAIService.generateNotes("Transcript 1") } returns "Notes 1"
        every { tanaService.sendToInbox(any()) } returns Mono.just("Success")

        // When
        syncService.syncYoutubeToTana()

        // Then
        verify(exactly = 1) { tanaService.sendToInbox(any()) }
    }

    @Test
    fun `syncYoutubeToTana should not process existing videos`() {
        // Given
        val video1 = PlaylistItem().apply {
            contentDetails = PlaylistItemContentDetails().setVideoId("video1")
            snippet = PlaylistItemSnippet().setTitle("Video 1")
        }
        val videos = listOf(video1)

        every { youTubeService.getLatestVideos() } returns videos

        // Process the video once
        syncService.syncYoutubeToTana()

        // When
        // Process again
        syncService.syncYoutubeToTana()

        // Then
        verify(exactly = 1) { tanaService.sendToInbox(any()) }
    }
}
