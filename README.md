# SMSSyncV2

SMSSyncV2 is an Android application that automatically syncs your incoming SMS messages to a remote server.

## Features

*   **SMS Forwarding:** Automatically forwards incoming SMS messages to a user-defined endpoint.
*   **Request History:** Keeps a log of all forwarded messages and their status.
*   **Configurable Endpoints:** Easily add, remove, and manage multiple endpoints.
*   **Retry Mechanism:** Automatically retries sending messages that failed to sync.

## How to Use

1.  **Add an Endpoint:**
    *   Open the app and tap the "Settings" icon.
    *   Tap the "Add" button to add a new endpoint.
    *   Enter the URL of your server endpoint.
2.  **Permissions:**
    *   The app will request permission to read your SMS messages. This is required to forward them to your endpoint.
3.  **Syncing:**
    *   Once an endpoint is configured and permissions are granted, the app will automatically forward all incoming SMS messages.
    *   You can view the sync status of each message in the main screen.

## Building from Source

1.  **Clone the repository:**
    ```bash
    git clone git@github.com:shashikiran797/sms-sync-v2.git
    ```
2.  **Open in Android Studio:**
    *   Open Android Studio and select "Open an existing Android Studio project".
    *   Navigate to the cloned repository and select the `SMSSyncV2` directory.
3.  **Build the project:**
    *   Click the "Build" button or run the `./gradlew build` command in the terminal.

