# 🩸 Blood Donation App

**A Smart Blood Donation Tracking Application for Android**

**Blood Donation App** is an Android application designed to simplify blood donation management. It helps users manage donor records, track donation activities, view donation statistics, and send thank-you notifications through WhatsApp.

The application aims to make blood donation tracking more organized, accessible, and efficient.

<img width="1504" height="1128" alt="image" src="https://github.com/user-attachments/assets/1a678b36-f596-402e-8279-180d6f78b5db" />


---

## ✨ Features

- **Donor Management:** Register and manage blood donor records.
- **Local Database:** Store donor information locally using SQLite with Room.
- **Donation Tracking:** Keep track of blood donation activities.
- **Statistics & Analytics:** Visualize donation data through statistical charts.
- **WhatsApp Notifications:** Send thank-you notifications to donors through WhatsApp integration.
- **AI Integration:** Includes Firebase AI integration for AI-powered capabilities.
- **Modern UI:** Built with Jetpack Compose and Material 3.

---

## 🛠️ Tech Stack

| Technology | Purpose |
| :--- | :--- |
| **Kotlin** | Main programming language |
| **Jetpack Compose** | UI development |
| **Material 3** | Modern UI components |
| **Room Database** | Local data persistence |
| **SQLite** | Local database |
| **Firebase AI** | AI integration |
| **Firebase App Check** | Application security |
| **Retrofit** | HTTP networking |
| **OkHttp** | Network communication |
| **Moshi** | JSON serialization |
| **Kotlin Coroutines** | Asynchronous operations |
| **KSP** | Code generation |
| **Gradle** | Build automation |

---

## 📁 Project Structure

```text
Blood_Donation_APP/
│
├── app/
│   └── Android application source code
│
├── gradle/
│   └── Dependency and version configurations
│
├── whatsapp-backend/
│   └── WhatsApp notification backend
│
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew
└── metadata.json

```

---

## 🚀 Getting Started

### Prerequisites

* Android Studio
* JDK 11 or compatible Gradle JDK
* Android SDK
* Git

### Installation

1. **Clone the repository:**
```bash
git clone [https://github.com/codedByCan/Blood_Donation_APP.git](https://github.com/codedByCan/Blood_Donation_APP.git)

```


2. **Navigate to the project directory:**
```bash
cd Blood_Donation_APP

```


3. **Open the project in Android Studio.**
4. **Allow Gradle to sync and download the required dependencies.**
5. **Configure the required Firebase and environment settings.**
6. **Run the application on an Android emulator or physical device.**

### Environment Configuration

The project uses the Secrets Gradle Plugin and supports `.env` and `.env.example` configuration files.

Create your local environment configuration based on `.env.example` and provide the required API keys and credentials.

> **Important:** Never commit private API keys, Firebase credentials, signing keys, or other sensitive configuration files to version control.

---

## 📱 Platform Requirements

* **Platform:** Android
* **Minimum SDK:** 24 (Android 7.0)
* **Target SDK:** 37

---

## 🔐 Security

* Firebase App Check integration.
* Environment-based secret management.
* Secure handling of API credentials.
* Local database storage for donor records.

---

## 🎯 Project Goals

* Encourage blood donation awareness.
* Simplify donor record management.
* Improve donation tracking.
* Make donation statistics easier to understand.
* Support donor appreciation through automated WhatsApp notifications.

---

## 🤝 Contributing

Contributions are welcome!

1. Fork this repository.
2. Create a new branch:
```bash
git checkout -b feature/your-feature

```


3. Commit your changes:
```bash
git commit -m "Add: your feature"

```


4. Push your branch:
```bash
git push origin feature/your-feature

```


5. Open a Pull Request.

---

## 📄 License

No license has currently been specified for this repository. Please contact the repository owner before redistributing or reusing the source code.

---

## 👨‍💻 Developer

**codedByCan**

GitHub: [https://github.com/codedByCan](https://github.com/codedByCan)
