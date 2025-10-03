package com.youtubetotana

import com.youtubetotana.service.YouTubeService
import org.springframework.boot.CommandLineRunner
import org.springframework.stereotype.Component

@Component
class SetupRunner(
    private val youTubeService: YouTubeService
) : CommandLineRunner {
    override fun run(vararg args: String?) {
        println("Welcome to YouTube to Tana Sync!")
        println("This application requires you to authorize it to access your YouTube account.")
        println("Please follow the instructions in your browser to complete the authorization.")

        try {
            // Initializing the YouTubeService will trigger the authorization flow
            // if credentials are not already stored.
            youTubeService.getLatestVideos()
            println("YouTube authorization successful.")
        } catch (e: Exception) {
            println("An error occurred during YouTube authorization: ${e.message}")
            println("Please make sure you have a valid client_secrets.json file in your resources directory.")
        }
    }
}
