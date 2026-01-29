# OTP Authentication App (Passwordless Login)

## 📌 Overview
This Android application demonstrates a **passwordless authentication flow** using **Email + OTP**, followed by a **session tracking screen**.  
All logic is implemented **locally (no backend)** to demonstrate understanding of **Jetpack Compose**, **ViewModel + UI State**, **Coroutines**, and **clean architecture**.

The app follows **one-way data flow**, avoids global mutable state, and correctly handles edge cases such as OTP expiry, incorrect attempts, resend logic, and screen rotation.

---

## 🧱 Tech Stack
- **Language:** Kotlin
- **UI:** Jetpack Compose
- **Architecture:** ViewModel + StateFlow (UI State)
- **Async:** Kotlin Coroutines
- **Analytics SDK:** Timber
- **IDE:** Android Studio

---

## 🔐 OTP Logic & Expiry Handling

### OTP Generation
- A **6-digit numeric OTP** is generated locally.
- OTP is generated **per email address**.
- Generating a new OTP:
    - Invalidates the previous OTP
    - Resets the attempt count
    - Resets the expiry timer (60 seconds)

### OTP Validation Rules
- OTP length: **6 digits**
- OTP expiry: **60 seconds**
- Maximum attempts: **3**
- Validation outcomes:
    - ✅ Success → user logged in
    - ❌ Expired OTP → rejected
    - ❌ Incorrect OTP → attempt count increases
    - ❌ Attempts exceeded → OTP invalidated

### Expiry Handling
- OTP expiry is checked using:
    - `System.currentTimeMillis()`
    - Stored `generatedAt` timestamp
- Expired OTP data is removed defensively.

---

## 🗂 Data Structures Used (and Why)

### `Map<String, OtpData>`
Each email address maps to its own OTP data.

**Why this structure?**
- Each email has an independent OTP lifecycle
- Fast lookup using email as the key
- Clean separation of user-specific OTP data
- Easy to invalidate or reset OTPs independently

### `OtpData`
```kotlin
data class OtpData(
    val otp: String,
    val generatedAt: Long,
    var attempts: Int
)
