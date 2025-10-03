# YouTube to Tana Sync

This application syncs your YouTube "Watch Later" playlist with your Tana inbox. It fetches the latest videos, transcribes them, generates notes using OpenAI, and sends them to your Tana inbox.

## Prerequisites

- Java 17 or higher
- An active Tana account
- An active OpenAI account
- A Google account

## Setup

1.  **Tana API Token**
    - In Tana, go to `Settings` > `API Tokens`.
    - Create a new token for your workspace and copy it.
    - In the `src/main/resources/application.properties` file, paste the token as the value for `tana.api.token`.

2.  **OpenAI API Key**
    - Go to the [OpenAI API keys page](https://platform.openai.com/account/api-keys) and create a new secret key.
    - In the `src/main/resources/application.properties` file, paste the key as the value for `openai.api.key`.

3.  **YouTube API Credentials**
    - Go to the [Google Cloud Console](https://console.cloud.google.com/).
    - Create a new project.
    - Go to `APIs & Services` > `Enabled APIs & services` and enable the `YouTube Data API v3`.
    - Go to `Credentials` > `Create Credentials` > `OAuth client ID`.
    - Select `Desktop app` as the application type.
    - Click `Create`.
    - Click `DOWNLOAD JSON` to download the `client_secrets.json` file.
    - Place the `client_secrets.json` file in the `src/main/resources` directory of this project.

## Running the Application

1.  **Build the application:**
    ```bash
    ./gradlew build
    ```

2.  **Run the application:**
    ```bash
    java -jar build/libs/tana-youtube-sync-0.0.1-SNAPSHOT.jar
    ```

3.  **Authorization:**
    - On the first run, the application will open a new tab in your browser asking you to authorize it to access your YouTube account.
    - Log in with your Google account and grant the requested permissions.
    - If the browser flow completes successfully, the application will store the credentials in the `.credentials` directory and will not ask for authorization again.

4.  **Syncing:**
    - The application will now run in the background and check for new videos in your "Watch Later" playlist every 5 minutes.
    - You can change the sync frequency by modifying the `scheduler.cron.expression` in the `application.properties` file.
