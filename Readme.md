# ft_hangouts

A native Android contacts and SMS messaging application built from scratch using **Kotlin**, **XML**, and **SQLite** with zero third-party external libraries, developed as part of the **1337 / 42 Mobile Piscine** curriculum.

---

## Overview

`ft_hangouts` is a lightweight, offline-first personal communication manager designed around Android's core architecture components and Material 3 design principles. It enables users to manage contacts locally, send and receive real-time SMS messages, place direct phone calls, and customize the app's visual theme and language dynamically.

---

## Features

### Contact Management (CRUD)
* **Create, Read, Update, Delete:** Full local persistence powered by native `SQLiteOpenHelper`.
* **Rich Contact Profiles:** Store first name, last name, phone number, email address, home address, and profile avatar.
* **Custom Avatars:** Pick and persist contact profile images from the device gallery with Material 3 `ShapeableImageView` framing.
* **Direct Phone Calls:** Initiate calls directly from a contact's detail/chat screen using `ACTION_CALL` (`CALL_PHONE` permission).

### Real-Time SMS Messaging
* **Send & Receive SMS:** Uses `SmsManager` for outgoing messages and a high-priority `BroadcastReceiver` (`SmsReceiver`) listening to `android.provider.Telephony.SMS_RECEIVED` for incoming messages—even when the app is closed.
* **Auto-Contact Creation:** Automatically creates a contact entry when an SMS arrives from an unknown phone number and links the message thread seamlessly.
* **Chat UI:** Clean conversation view distinguishing sent and received message bubbles with timestamps and dynamic theme colors.

### Dynamic Customization & Localization
* **Material 3 Theme Overlays:** Switch header and accent color palettes on the fly (`Amber`, `SoftBlue`, `SageGreen`) applied dynamically before `super.onCreate()` in `BaseActivity`.
* **Multi-Language Support:** Built-in localization (English, French, Spanish) managed via custom `ContextWrapper` (`LocaleHelper`) and persisted across app restarts.

### Application Lifecycle Tracking
* **Background Timestamp Toast:** Tracks when the entire application moves to the background using an inline `Application.ActivityLifecycleCallbacks` observer registered in `App.kt`.
* **Configuration-Change Safe:** Filters out screen rotations (`isChangingConfigurations`) so the last-backgrounded timestamp toast only triggers when genuinely returning from outside the app.

---

## Architecture & Project Structure

The project follows a clean, modular package structure under `dev.eledrissi.ft_hangouts`:

```text
app/src/main/
├── java/dev/eledrissi/ft_hangouts/
│   ├── adapters/
│   │   ├── ContactAdapter.kt       # RecyclerView adapter for the contacts list
│   │   └── MessageAdapter.kt       # RecyclerView adapter for sent/received SMS bubbles
│   ├── moduls/                     # Data models (Contact, Message)
│   ├── utils/                      # Helper utilities (DatabaseHelper, LocaleHelper, etc.)
│   ├── App.kt                      # Custom Application class with global lifecycle observer
│   ├── BaseActivity.kt             # Base activity handling locale, dynamic themes, & shared DB helper
│   ├── MainActivity.kt             # Home screen displaying contacts list & theme/language menu
│   ├── CreateContactActivity.kt    # Form screen for adding and editing contacts
│   ├── ChatActivity.kt             # Conversation thread, SMS sender, & call action
│   └── SmsReceiver.kt              # BroadcastReceiver intercepting incoming SMS intents
└── res/
    ├── drawable/                   # Custom XML shapes, rounded chat bubbles, & layout dividers
    ├── layout/                     # Activity & RecyclerView item XML layouts
    ├── menu/                       # Toolbar action menus
    ├── values/                     # Default strings, colors, & Material 3 theme overlays
    ├── values-fr/                  # French translations
    └── values-es/                  # Spanish translations
```

---

## Permissions

Declared in `AndroidManifest.xml` and requested safely at runtime:

| Permission | Purpose |
| :--- | :--- |
| `SEND_SMS` | Send outgoing SMS messages from `ChatActivity`. |
| `RECEIVE_SMS` | Intercept incoming SMS broadcasts via `SmsReceiver`. |
| `READ_SMS` | Access SMS data for message synchronization. |
| `CALL_PHONE` | Place direct phone calls from a contact's screen. |

---

## Getting Started

### Prerequisites
* **Android Studio** (Ladybug or newer recommended)
* **JDK 17+**
* **Android SDK** (Min SDK 24 / Target SDK 33+)
* Physical Android device or Emulator with telephony/SMS support

### Build & Run
1. Clone the repository:
   ```bash
   git clone https://github.com/aabouqas/ft_hangouts.git
   cd ft_hangouts
   ```
2. Open the project in **Android Studio** and allow Gradle to sync.
3. Run the `app` configuration on an emulator or physical device.
4. *(Emulator Testing)* Use the Emulator's **Extended Controls (`...`) -> Phone** panel to simulate incoming SMS messages and phone calls.

---

## Author

* **Aissam Abouqassime El Edrissi** (`aabouqas`) — 1337 Coding School (42 Network)
