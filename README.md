# FieldMaster — Offline AI Field Engineer Mobile App

**FieldMaster** is a Kotlin + Jetpack Compose Android application designed for field engineers and technicians operating in environments without internet connectivity. It provides real-time on-device computer vision diagnosis, step-by-step guided repairs with camera/LED state verification, voice interaction, and local job report persistence.

---

## 🌟 Key Features

* **Offline AI Vision Pipeline (SEE & UNDERSTAND):**
  * **CameraX + ML Kit Object Detection:** Detects hardware target bounds in real-time.
  * **HSV LED Classifier:** Analyzes router LED color states (Power, WAN, Internet) entirely on-device without cloud dependence.
  * **Diagnosis Engine:** Rule-based diagnosis providing confidence scores, condition checklists, and transparent reasoning traces ("Why?").

* **Guided Repair & Live Verification (INSTRUCT & VERIFY):**
  * Step-by-step interactive repair steps.
  * **Automatic Camera Verification:** Real-time LED state transition verifiers auto-advance steps upon physical action completion.
  * **Offline Voice Input:** Hands-free voice triggers (`Say "Done"`) powered by Android's offline `SpeechRecognizer`.

* **Enterprise Job Reporting & Persistence (RESOLVE & RECORD):**
  * Automatic local session recording stored in JSON.
  * Clean, official, receipt-style job reports detailing problem, actions taken, final verification status, and timestamp.
  * Enterprise SaaS visual language (Material 3 tokens, HSL colors, crisp typography, clean dark/light UI tokens).

---

## 🛠️ Architecture & Tech Stack

* **Language:** Kotlin
* **UI Framework:** Jetpack Compose + Material 3 (Custom Theme tokens)
* **Vision & ML:** CameraX 1.3.x + Google ML Kit Object Detection
* **Voice:** Android `SpeechRecognizer` (Offline mode enabled)
* **Architecture Pattern:** Single-Activity, MVVM + Unidirectional Data Flow (StateFlow), Activity-scoped Shared ViewModel (`AppViewModel`)
* **Persistence:** Local file-based JSON repository (`Gson`)

---

## 🚀 Getting Started

### Prerequisites
* Android Studio Ladybug / Koala or newer
* Android SDK (API Level 26 min, target API Level 37)
* Physical Android Device with camera (recommended for real CameraX / ML Kit testing)

### Build & Run
1. Clone this repository:
   ```bash
   git clone https://github.com/your-username/FieldMaster.git
   ```
2. Open the `fieldwise` folder in **Android Studio**.
3. Allow Gradle to sync dependencies.
4. Connect an Android device or start an emulator.
5. Click **Run 'app'** or build the APK via **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

---

## 📄 License
Designed & Developed for hackathon submission. All rights reserved.
