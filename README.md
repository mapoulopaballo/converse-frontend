#  Converse.ai - Android Voice-Driven Scheduling Frontend

An offline-first voice recognition and weekly task scheduling Android client built in Java. The application combines local wake-word detection via Vosk with real-time WebSocket streaming and REST API communication to connect directly to the Converse.ai Spring Boot & Ollama backend.

---

## Tech Stack

| Layer                   | Technology                                                      |
|:------------------------|:----------------------------------------------------------------|
| **Language**            | Java                                                            |
| **Speech Recognition**  | Vosk Android (`model-en` loaded from `assets/`)                 |
| **Real-Time Streaming** | OkHttp WebSockets                                               |
| **REST Networking**     | Retrofit /  OkHttp (HTTP GET & POST with DTOs)                  |
| **UI & Layout**         | Android XML (`ConstraintLayout` , `RecyclerView` , Custom Grid) |
| **Build System**        | Gradle (Kotlin DSL)                                             |

---

## Core Features & Architecture

### 1. Personalized Greeting & Offline Wake-Word Detection
* **Dynamic User Greeting:** Upon launch ,  the greeting screen retrieves the authenticated user`s profile name from the MySQL database via an HTTP `GET` request.
* **Background Wake-Word Engine:** A dedicated Java service offloads the `model-en` Vosk speech model from the `assets/` directory to continuously listen for the wake word locally on the device without requiring cloud speech APIs.

### 1. Real-Time Voice-to-Task Pipeline (WebSockets + Ollama)
* **Speech Capture Overlay:** Once the wake word is detected , the app reveals a dedicated speech capture layout that streams raw transcribed speech to the Spring Boot backend over a persistent WebSocket connection.
* **Live State Feedback:** As Ollama processes the natural-language input on the backend ,  the Android UI transition through clear real-time states:
* 1. Displays **`Processing`** while the LLM extracts task metadata.
  2. Renders the parsed task preview on screen for **10 seconds**.
  3. Confirms persistence with **`Task saved to the table`**  once stored in MySQL.
 
### 3. Interactive Weekly Schedule Grid & Manual Entry
* **7-day Timetable Layout:** The **Schedules** view organizes tasks inside a structured weekly grid hours along the vertical rows and the 7days of the week across the columns.
* **Manual Task Creation:** Tapping the **Add Task** button opens a form where users enter a **Task Title**, pick the target **Date** and **Time** from dropdown selectors,  and submit via an HTTP `POST` request.
* **Layered Network Architecture:** REST network calls follow strict of concerns using Retrofit service interfaces, dedicated Request/Response DTOs, and a base-to-child activity inheritance pattern (`BaseActivity` handling shared lifecycle and network setup for child screens).

---

## Local Setup & Configuration

1. **Prerequisites:** Android Studio, Java, JDK 17+, and a running  instance of the [Converse.ai Spring Boot Backend](https://github.com/mapoulopaballo).
2. **Vosk Model:** Confirms the `model-en` acoustic model folder is present inside `app/src/main/assets/`.
3. **Backend BASE URL:** Point the REST and WebSocket client URLs to your local machine (`10.0.2.2:8080` for emulator or `localhost:8080` via `adb reverse` over USB)and run the app on an Android device.

 
















