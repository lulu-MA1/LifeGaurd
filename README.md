# LifeGuard

**LifeGuard** is a smart IoT pool safety system designed to prevent child drowning incidents in home swimming pools. It pairs an ESP32-based sensor unit (ultrasonic distance/height sensing and a vibration sensor on the pool gate) with a Firebase backend and a companion Android app, so parents and caregivers can monitor pool access and receive real-time alerts from anywhere.

When a child shorter than a configured safety height approaches the pool gate, or the gate is disturbed unexpectedly, the system raises an alert, logs the event, and pushes a notification to the family's phones. Parents can remotely lock/unlock the pool gate and adjust the minimum allowed height directly from the app.

## Key Features

- **Real-time monitoring** — live pool gate and height-sensor status synced through Firebase Realtime Database.
- **Instant push notifications** — Firebase Cloud Messaging alerts when someone triggers the gate sensor or an unauthorized entry is detected.
- **Alert history** — a chronological, date-grouped log of all pool-area alerts backed by Cloud Firestore.
- **Remote gate control** — open/close the pool door lock remotely from the app.
- **Configurable child height limit** — parents set the minimum height required to access the pool area.
- **Role-based accounts** — Parent and Caregiver roles with different permissions, managed from a Users screen.
- **Authentication** — secure email/password sign-up, sign-in, and password reset via Firebase Authentication.
- **Bilingual-ready UI** — includes Arabic-language notification strings alongside English.
- **Informational screens** — in-app About Us, FAQ, and Contact Us sections.

## Tech Stack

| Layer | Technology |
|---|---|
| Hardware | ESP32 microcontroller, ultrasonic distance sensor, vibration/door sensor, electronic door lock |
| Backend / Cloud | Firebase Realtime Database, Cloud Firestore, Firebase Authentication, Firebase Cloud Messaging |
| Mobile App | Android (Java), Material Components, AndroidX |
| Build Tooling | Gradle |

This repository contains both the **Android companion app** and the **ESP32 firmware** (`firmware/lifeguard_esp32.ino`). The firmware reads the ultrasonic and vibration sensors, controls the door lock, and syncs sensor/height/door state with the app through the same Firebase Realtime Database `ControlHeight` node.

## Project Structure

```
lifegaurdapp/
├── firmware/
│   └── lifeguard_esp32.ino     # ESP32 firmware: ultrasonic + vibration sensors, door lock, Firebase sync
├── app/
│   ├── google-services.json.example   # Template — copy to google-services.json with your own Firebase config
│   ├── build.gradle                   # App-level Gradle config & dependencies
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/example/lifegaurd/
│       │   │   ├── WelcomeActivity.java        # Splash / entry screen
│       │   │   ├── SigninActivity.java         # Login
│       │   │   ├── SignupActivity.java         # Registration
│       │   │   ├── ForgotPasswordActivity.java # Password reset
│       │   │   ├── MainActivity.java           # Alerts feed & notifications
│       │   │   ├── ControlHeightActivity.java  # Height limit & door lock control
│       │   │   ├── UsersActivity.java          # Parent/Caregiver management
│       │   │   ├── ContactActivity.java        # Contact Us screen
│       │   │   ├── FAQActivity.java            # FAQ screen
│       │   │   ├── AboutUsActivity.java        # About Us screen
│       │   │   ├── adapter/                    # RecyclerView adapters
│       │   │   ├── helper/                     # Utilities & Firebase messaging service
│       │   │   └── model/                      # Data models (Users, AlertData, ControlHeight, ...)
│       │   └── res/                            # Layouts, drawables, strings, themes
│       ├── androidTest/                        # Instrumented tests
│       └── test/                               # Unit tests
├── gradle/
├── screenshots/                        # App screenshots used in this README
├── build.gradle                        # Project-level Gradle config
├── settings.gradle
└── gradlew / gradlew.bat
```

## Setup & Installation

### Prerequisites

- Android Studio (Giraffe or newer recommended)
- JDK 8+
- A Firebase project (Realtime Database, Cloud Firestore, Authentication, and Cloud Messaging enabled)
- An ESP32 with an ultrasonic sensor and a vibration/door sensor, wired to write into the same Firebase Realtime Database (`ControlHeight` node)

### Steps

1. **Clone the repository**
   ```bash
   git clone https://github.com/lulu-MA1/LifeGaurd.git
   cd LifeGaurd
   ```

2. **Configure Firebase**
   - Create a Firebase project at [console.firebase.google.com](https://console.firebase.google.com).
   - Register an Android app with the package name `com.example.lifegaurd`.
   - Download your own `google-services.json` and place it in `app/`, replacing/renaming the provided `app/google-services.json.example`.
   - Enable **Authentication** (Email/Password), **Realtime Database**, **Cloud Firestore**, and **Cloud Messaging** in the Firebase console.

3. **Open in Android Studio**
   - Open the project root folder in Android Studio.
   - Let Gradle sync and download dependencies.

4. **Build & Run**
   ```bash
   ./gradlew assembleDebug
   ```
   or use the Run button in Android Studio to deploy to an emulator or physical device.

5. **Flash the ESP32 firmware**
   - Open `firmware/lifeguard_esp32.ino` in the Arduino IDE (with ESP32 board support and the `Firebase_ESP_Client` library installed).
   - Replace the placeholder constants with your own values:
     - `WIFI_SSID`, `WIFI_PASSWORD` — your WiFi network credentials.
     - `API_KEY` — the `current_key` value from your `google-services.json`.
     - `DATABASE_URL` — your Firebase Realtime Database URL.
   - Wire the ultrasonic sensor (trigger/echo on pins 18/19), the vibration/limit-switch sensor (pin 23), and the door lock relay (pin 5) as referenced in the code.
   - Flash to the ESP32. It will connect to WiFi and sync sensor/height/door state to the `ControlHeight` node, the same node the app reads and writes.

## Usage

1. **Sign up** for a Parent account, or have a Parent add you as a Caregiver from the **Users** screen.
2. **Sign in** to reach the main **Alerts** feed, showing a live, date-grouped history of pool-area events.
3. Go to the **Pools** tab to:
   - View/adjust the **Child Height Limit**.
   - **Open/close** the pool door lock remotely.
4. Manage family members and their roles (Parent/Caregiver) from the **Users** tab.
5. Receive a **push notification** whenever the sensor detects someone at the pool gate or an unauthorized entry attempt.
6. Use the navigation drawer for **About Us**, **FAQ**, **Contact Us**, and **Log Out**.

## Screenshots

| | | |
|---|---|---|
| ![Welcome](screenshots/1.png) | ![Login](screenshots/2.png) | ![Sign Up](screenshots/3.png) |
| Splash Screen | Login | Sign Up |
| ![Alerts](screenshots/4.png) | ![Door Locked](screenshots/5.png) | ![Door Unlocked](screenshots/6.png) |
| Alerts Feed | Pool Door Locked | Pool Door Unlocked |
| ![Edit Height](screenshots/7.png) | ![Users](screenshots/8.png) | ![Add User](screenshots/9.png) |
| Edit Height Limit | Users List | Add New User |
| ![Nav Menu](screenshots/10.png) | ![About Us](screenshots/11.png) | ![Notification](screenshots/12.png) |
| Navigation Drawer | About Us | Push Notification |
| ![Notification Action](screenshots/13.png) | | |
| Notification with Actions | | |

## Team / Developers

LifeGuard was developed as a **university graduation project** (2025) by the Information Technology department team at **Al-Imam Mohammad Ibn Saud Islamic University**.

## License

This project is licensed under the MIT License — see the [LICENSE](LICENSE) file for details. It also documents the project's status as a university graduation project, with all rights reserved to the project owner.
