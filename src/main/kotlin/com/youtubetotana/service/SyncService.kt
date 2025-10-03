package com.youtubetotana.service

import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import java.util.concurrent.ConcurrentHashMap

@Service
class SyncService(
    private val youTubeService: YouTubeService,
    private val openAIService: OpenAIService,
    private val tanaService: TanaService
) {
    private val processedVideoIds = ConcurrentHashMap.newKeySet<String>()

    @Scheduled(cron = "\${scheduler.cron.expression}")
    fun syncYoutubeToTana() {
        println("Starting YouTube to Tana sync...")
        val videos = youTubeService.getLatestVideos()

        for (video in videos) {
            val videoId = video.contentDetails.videoId
            if (!processedVideoIds.contains(videoId)) {
                println("Processing video: ${video.snippet.title} ($videoId)")

                val transcript = youTubeService.getTranscript(videoId)

                if (!transcript.startsWith("Could not retrieve transcript")) {
                    val notes = openAIService.generateNotes(transcript)
                    val textToSend = "YouTube video summary: ${video.snippet.title}\\n\\n$notes"
                    println("Sending to Tana: $textToSend")
                    tanaService.sendToInbox(textToSend).subscribe {
                        println("Successfully sent notes for video $videoId to Tana.")
                    }
                } else {
                    println(transcript)
                }

                processedVideoIds.add(videoId)
            }
        }
        println("Sync finished.")
    }
}
