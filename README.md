# 📱 Social Learning App

A modern **Social Learning App** built with **Jetpack Compose, Firebase, and AdMob**. The app combines learning, productivity, and social interaction into one cohesive experience.

---

## ✨ Features

### 🔐 Authentication & Onboarding

* Firebase Authentication (Email/Password)
* User profile stored in Firebase Realtime Database (name, email, avatar)
* Three-step onboarding flow:

  1. Welcome screen
  2. Features overview
  3. Privacy & Terms (with **Finish** button)
* Banner Ads on each onboarding screen
* Interstitial Ad on onboarding completion

### 📝 Quiz Module

* 5 multiple-choice questions (MCQs) per quiz
* 10-second timer per question (auto-skip when time ends)
* Final score display
* User scores saved in Firebase
* Quiz history screen to view past attempts

### ✅ Task Manager

* Add, edit, and delete personal tasks
* Fields: title, description, priority, status
* Filters: **All / Pending / Done**
* Real-time sync via Firebase Realtime Database

### 💬 Chat Module

* Real-time **group chat** using Firebase Realtime Database
* Text messaging support

### 🧭 Navigation

* Home screen with **bottom navigation tabs**:

  * Quiz
  * Tasks
  * Chat
  * Profile
* Profile screen shows name, email, quiz history, and task count

### 📢 Ads Integration

* **AdMob Banner Ads** integrated across onboarding
* **Interstitial Ad** triggered on onboarding completion

---

## 📸 Screenshots
<!-- App Logo -->
<div align="center">
  <img src="screenshots/Capture.PNG" alt="App Logo" width="120"/>
  <p><b>App Logo</b></p>
</div>

---

<!-- Splash Screen -->
<div>
  <p><b>Splash Screen</b></p>
  <img src="screenshots/0.jpg" alt="Splash Screen" width="300"/>
</div>

---

<!-- Onboarding Screens -->
<p><b>Onboarding Screens</b></p>
<table>
  <tr>
    <td align="center">
      <img src="screenshots/1.jpg" alt="Onboarding Welcome" width="300"/><br/>
      <b>Welcome</b>
    </td>
    <td align="center">
      <img src="screenshots/2.jpg" alt="Onboarding Features" width="300"/><br/>
      <b>Features</b>
    </td>
  </tr>
  <tr>
    <td align="center">
      <img src="screenshots/3.jpg" alt="Onboarding Privacy & Terms" width="300"/><br/>
      <b>Privacy & Terms</b>
    </td>
  </tr>
</table>

---

<!-- Auth Screens -->
<p><b>Authentication</b></p>
<table>
  <tr>
    <td align="center">
      <img src="screenshots/4.jpg" alt="Login Screen" width="300"/><br/>
      <b>Login</b>
    </td>
    <td align="center">
      <img src="screenshots/5.jpg" alt="Register Screen" width="300"/><br/>
      <b>Register</b>
    </td>
  </tr>
</table>

---

<!-- Home + Quiz -->
<p><b>Home & Quiz</b></p>
<table>
  <tr>
    <td align="center">
      <img src="screenshots/6.jpg" alt="Home Screen (Tabs)" width="300"/><br/>
      <b>Home</b>
    </td>
    <td align="center">
      <img src="screenshots/7.jpg" alt="Quiz Question" width="300"/><br/>
      <b>Quiz Q1</b>
    </td>
  </tr>
  <tr>
    <td align="center">
      <img src="screenshots/8.jpg" alt="Quiz Question" width="300"/><br/>
      <b>Quiz Q2</b>
    </td>
    <td align="center">
      <img src="screenshots/9.jpg" alt="Quiz Question" width="300"/><br/>
      <b>Quiz Q3</b>
    </td>
  </tr>
</table>

---

<!-- Task Manager -->
<p><b>Task Manager</b></p>
<table>
  <tr>
    <td align="center">
      <img src="screenshots/11.jpg" alt="Task List" width="300"/><br/>
      <b>Task List</b>
    </td>
    <td align="center">
      <img src="screenshots/12.jpg" alt="Add/Edit Task" width="300"/><br/>
      <b>Add/Edit Task</b>
    </td>
  </tr>
</table>

---

<!-- Chat + Profile -->
<p><b>Chat & Profile</b></p>
<table>
  <tr>
    <td align="center">
      <img src="screenshots/13.jpg" alt="Chat Screen" width="300"/><br/>
      <b>Chat</b>
    </td>
    <td align="center">
      <img src="screenshots/14.jpg" alt="Profile Screen" width="300"/><br/>
      <b>Profile</b>
    </td>
  </tr>
</table>


## 🔧 Firebase Setup

### 1. Create a Firebase Project

* Go to [Firebase Console](https://console.firebase.google.com)
* Click **Add Project** and follow the steps

### 2. Add Android App

* Register your app with your package name.
* Download the generated `google-services.json`
* Place it inside the `app/` folder of your project

### 3. Enable Authentication

* In Firebase Console → **Authentication** → Enable **Email/Password**

### 4. Setup Realtime Database

* Go to **Realtime Database** → Create Database
* Choose **Start in test mode** (for development only)
* Add security rules for production

## ⚠️ Notice about `google-services.json`

This repository contains a `google-services.json` file for **demo and testing purposes only**.

* The Firebase project linked to this file is **not used in production**.
* No sensitive or real user data is stored or processed.
* Billing is **not enabled** on the Firebase project.
* If you plan to build a similar app, please create your own Firebase project and generate a new `google-services.json`.

🚫 **Do not reuse the provided Firebase configuration in production applications.**

## 📦 Deliverables

* ✅ Clean, modular code (Jetpack Compose + MVVM)
* ✅ Firebase Authentication + Database integration
* ✅ AdMob Banner + Interstitial integration
* ✅ This README file with setup instructions
* ✅ APK build for demonstration

---

## 🚀 How to Run

1. Clone this repository

```bash
git clone https://github.com/your-username/social-learning-app.git
cd social-learning-app
```

2. Add your `google-services.json` file into `app/`
3. Open project in **Android Studio**
4. Sync Gradle
5. Run on emulator or device

