# HazardWatch

A community-powered hazard reporting system. Users report road and environmental hazards from an Android app, and the reports appear as live markers on a map and in a web dashboard.

## Features

**Android app**
- Live Google Map of reported hazards, with a different marker for each category
- Report a hazard with category, description and current location
- Tap a marker to see the description, reporter and time
- Day and night mode
- Animated splash screen and About page

**Web admin dashboard**
- Live table of all reports
- Filter by category and search by reporter or description
- Report counts by category

## How it works

```
Android app  ──►  Cloud Firestore  ──►  Map markers (app)
                                   └─►  Admin dashboard (web)
```

Reports can be created and read, but not edited or deleted from the app or dashboard.

## Tech stack

- **Mobile:** Java, Android SDK (minimum 24, target 34), Material Components
- **Maps and location:** Google Maps SDK, Fused Location Provider
- **Backend:** Firebase Cloud Firestore
- **Web:** HTML, CSS, JavaScript

## Getting started

1. Clone this repository and open it in Android Studio.
2. Create a Firebase project and enable Cloud Firestore.
3. Add an Android app with the package name `com.hazardapp.crowdsource`, then put `google-services.json` in the `app/` folder.
4. Create a Google Maps API key and set it in `app/src/main/AndroidManifest.xml`.
5. Deploy the rules in `firebase/firestore.rules`.
6. Replace `firebaseConfig` in `firebase/webdashboard/index.html` with your own.
7. Run the app, and open `index.html` in a browser for the dashboard.

## Team

| Member | Role |
|---|---|
| Muhammad Danial Hakim Bin Zulkifly | Mobile application, map and markers |
| Muhammad Irsyaruddin Shah Bin Abdul Halim Shah | Web server-side application |
| Muhammad Adryan Al-Hafidz Bin Salehuddin | Video presentation and written report |
