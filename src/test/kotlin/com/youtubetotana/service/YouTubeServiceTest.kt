package com.youtubetotana.service

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.web.reactive.function.client.WebClient

class YouTubeServiceTest {

    private lateinit var youTubeService: YouTubeService

    @BeforeEach
    fun setUp() {
        youTubeService = YouTubeService("./.credentials", "WL", WebClient.builder())
    }

    @Test
    fun `extractTranscriptUrlFromHtml should return the correct URL`() {
        // Given
        val html = """
            <html>
                <body>
                    <script>
                        var ytInitialPlayerResponse = {
                            "captions": {
                                "playerCaptionsTracklistRenderer": {
                                    "captionTracks": [
                                        {
                                            "baseUrl": "https://example.com/transcript?lang=en",
                                            "languageCode": "en"
                                        }
                                    ]
                                }
                            }
                        };
                    </script>
                </body>
            </html>
        """.replace(";", "") // The service removes the semicolon, so we do too for the test

        // When
        val result = youTubeService.extractTranscriptUrlFromHtml(html)

        // Then
        assertEquals("https://example.com/transcript?lang=en", result)
    }

    @Test
    fun `parseTranscriptXml should return the transcript text`() {
        // Given
        val xml = """<transcript><text>Hello</text><text>world</text></transcript>"""

        // When
        val result = youTubeService.parseTranscriptXml(xml)

        // Then
        assertEquals("Hello\nworld", result)
    }
}
