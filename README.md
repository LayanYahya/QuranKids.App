# 📖 QuranKids

An educational Android app that helps children memorize the Holy Quran through repetition, with a simple interface and soft colors.

## ✨ Features

- Choose from all 114 surahs, each with its correct number of ayahs.
- Select an ayah range (from–to) and the number of repetitions.
- Play the audio of each ayah with pause, stop, and previous/next navigation.
- Show the ayah text and the Mushaf page image.
- Remember the last range chosen for each surah.
- Daily reminder notification at a user-selected time.
- A chick that grows with consecutive days of practice.
- Confetti celebration when a repetition is completed.
- Night mode, a settings menu, and an About page.

## 🛠️ Tech Stack

- **Language:** Java
- **Platform:** Android (minimum API 24)
- **Database:** SQLite (ayahs, progress, notification settings)
- **Networking:** Volley
- **Data source:** [AlQuran Cloud API](https://alquran.cloud/api)
- **Audio:** MediaPlayer
- **Notifications:** AlarmManager + BroadcastReceiver

## 🚀 Getting Started

1. Clone the project: git clone (https://github.com/LayanYahya/QuranKids.git)
2. Open the `QuranKidsApp` folder in Android Studio.
3. Wait for Gradle to sync.
4. Run the app on an emulator or a real device (internet is required).

## Screenshots
| Home |  Night Mode | Repeat | About|
|---|---|---|---|
| ![](C:\Users\ليان\OneDrive\Desktop\Home.png) | ![](C:\Users\ليان\OneDrive\Desktop\NightMood.png) | ![](C:\Users\ليان\OneDrive\Desktop\repeat.png) | ![](C:\Users\ليان\OneDrive\Desktop\about.png)


## 📌 Notes

- The app needs an internet connection to load ayah text, audio, and Mushaf images.
- This is an educational project.
