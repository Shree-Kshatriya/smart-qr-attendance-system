# Smart QR Attendance System (Android App)

An Android app for secure, automated attendance management. Teachers show a QR code that **refreshes every 10 seconds**, which prevents students from sharing it to mark proxy attendance.

## Features
- Dynamic QR code that changes every 10 seconds to prevent proxy attendance
- Real-time data storage and sync across devices using Firebase
- Export attendance as a **CSV** file for analysis in Google Sheets

## Technologies
- Java
- XML (Android layouts)
- Firebase (real-time database)
- Android Studio

## How to Run
1. Clone or download this repository.
2. Open the project in **Android Studio**.
3. Create your own Firebase project at console.firebase.google.com and add an Android app to it.
4. Download your `google-services.json` and place it in the `app/` folder. (This file is not included in the repository for security.)
5. Enable the Firebase services the app uses ([e.g. Realtime Database / Firestore / Authentication]).
6. Click **Run** to launch the app on an emulator or a phone.

## How It Works
1. The teacher starts an attendance session and a QR code appears on the screen.
2. The code refreshes every 10 seconds.
3. Students scan the current code to mark attendance.
4. Attendance is saved to Firebase in real time.
5. The teacher exports the records as a CSV file.


## Author
Shree Mukund Kshatriya
[LinkedIn](https://www.linkedin.com/in/shree-kshatriya-876440341) | [GitHub](https://github.com/Shree-Kshatriya)
