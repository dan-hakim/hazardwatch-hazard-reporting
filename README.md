# HazardWatch — Crowdsourced Hazard Reporting App
ICT602 Mobile Technology Group Project

An Android app that shows the user's location and nearby hazards on a map, and
lets users crowdsource new **Road Hazard** and **Environmental Hazard** reports.
Reports are stored in Firebase Firestore (the "server") and downloaded
dynamically as map markers — nothing is hard-coded. A companion web dashboard
lists and filters all submitted reports.

## Project structure

```
HazardApp/
├── app/                        Android Studio project (open this root folder in Android Studio)
│   └── src/main/java/com/hazardapp/crowdsource/
│       ├── HazardApplication.java      Applies saved Day/Night theme on launch
│       ├── model/
│       │   ├── Hazard.java             Data model (matches Firestore document)
│       │   └── HazardRepository.java   Reads/writes the "hazards" Firestore collection
│       └── ui/
│           ├── MainActivity.java       Map screen: location + live hazard markers + FAB
│           ├── ReportHazardActivity.java  Crowdsourcing form
│           └── AboutActivity.java      About page (edit strings.xml with your details)
├── webdashboard/index.html     Web app that lists/filters all hazard reports (Firebase Hosting)
├── firebase/
│   ├── firestore.rules         Security rules (public read, validated create-only writes)
│   └── firebase.json           Hosting config
└── README.md
```

## 1. Firebase setup (do this first) — ~10 minutes

1. Go to https://console.firebase.google.com, sign in with a Google account,
   click **Add project**, name it (e.g. "HazardWatch"), disable Google
   Analytics if you want to keep it simple, and click **Create project**.
2. On the project overview page, click the **Android icon** to add an app:
   - Android package name: `com.hazardapp.crowdsource` (must match exactly)
   - App nickname: HazardWatch (optional)
   - Click **Register app**, then **Download google-services.json**.
   - Move that downloaded file into `HazardApp/app/` (same folder as
     `build.gradle` for the app module) — it replaces
     `app/google-services.json.README.txt`'s placeholder role.
   - Click through "Next" and skip adding the Firebase SDK manually — it's
     already declared in this project's `build.gradle` files.
3. Back on the project overview page, click the **</> (web) icon** to add a
   second app:
   - App nickname: HazardWatch Dashboard
   - Do NOT tick "Also set up Firebase Hosting" yet (do it in step 5)
   - Click **Register app** — it will show you a `firebaseConfig` object.
   - Copy that whole object and paste it into `webdashboard/index.html`,
     replacing the placeholder `firebaseConfig` near the bottom of the file.
4. In the left sidebar, click **Build > Firestore Database > Create database**.
   Choose a region close to you, start in **production mode**, click Enable.
   Then go to the **Rules** tab, delete the default rules, paste in the
   entire contents of `firebase/firestore.rules` from this project, and
   click **Publish**.
5. (Optional but recommended) Enable **Firebase Hosting** so your group has a
   real public URL for the About page's website link:
   ```
   npm install -g firebase-tools
   firebase login
   cd HazardApp/firebase
   firebase init hosting     # choose "Use an existing project" -> pick your project
                              # public directory: ../webdashboard  (already set in firebase.json)
                              # single-page app: No
   firebase deploy
   ```
   Firebase will print a live URL like `https://your-project.web.app` —
   this is your web dashboard, and a good candidate for the "application
   website" link required on the About page.

## 2. Google Maps setup — ~5 minutes

1. Go to https://console.cloud.google.com and select the **same project**
   Firebase created for you (Firebase projects are also Google Cloud
   projects — use the project switcher at the top).
2. Go to **APIs & Services > Library**, search for **Maps SDK for Android**,
   click it, click **Enable**.
3. Go to **APIs & Services > Credentials > Create Credentials > API key**.
   A new key appears — click **Edit API key** (pencil icon) to restrict it:
   - Application restrictions: **Android apps** > Add package name
     `com.hazardapp.crowdsource` and its SHA-1 fingerprint. Get the debug
     SHA-1 by running this from the `HazardApp/` folder:
     ```
     ./gradlew signingReport
     ```
     (look for `Variant: debug` -> `SHA1: ...`)
   - API restrictions: select **Maps SDK for Android** only.
   - Click Save.
4. Copy the key and paste it into `app/src/main/AndroidManifest.xml`,
   replacing `YOUR_GOOGLE_MAPS_API_KEY_HERE`.

## 3. Open and run in Android Studio

1. Open Android Studio > **Open** > select the `HazardApp/` folder.
2. Let Gradle sync (downloads Firebase/Maps dependencies — needs internet).
3. Run on a device or emulator **with Google Play services** (required for
   Maps + Location). Grant location permission when prompted.
4. Tap the orange FAB to submit a test hazard report — it should appear
   instantly as a custom marker (orange triangle = road, blue droplet =
   environmental) on the map, and in the web dashboard.

## 4. Publish source code to GitHub

1. Create a new **empty** repository at https://github.com/new (don't tick
   "Add a README").
2. From inside the `HazardApp/` folder, run:
   ```
   chmod +x init_github.sh
   ./init_github.sh https://github.com/YOUR_USERNAME/YOUR_REPO.git
   ```
3. Paste the resulting GitHub URL into `about_github_url` in `strings.xml`.

## 5. Record the YouTube demo & take screenshots

Screenshots and video must be captured from a real run of the app (on a
device/emulator), so this is the one step that has to happen on your end —
run through this checklist while recording:
   - Grant location permission → show current location on the map
   - Submit a Road Hazard report → show it appear as an orange marker
   - Submit an Environmental Hazard report → show it appear as a blue marker
   - Tap a marker → show the info window (category, description, reporter, time)
   - Open the About page → show member details, copyright, GitHub link
   - Toggle Day/Night theme
   - Open the web dashboard in a browser → show the same reports listed,
     filter by category, search by name/description

## 4. Firestore data model (`hazards` collection)

| Field         | Type      | Notes                                             |
|---------------|-----------|----------------------------------------------------|
| reporterName  | string    | Captured once on first launch                     |
| category      | string    | "Road Hazard" or "Environmental Hazard"           |
| description   | string    | Free text from the user                           |
| latitude      | number    | Device GPS at time of report                      |
| longitude     | number    | Device GPS at time of report                      |
| address       | string    | Reverse-geocoded human-readable location           |
| deviceInfo    | string    | Manufacturer/model/OS version — acts as user-agent |
| reportedAt    | timestamp | Auto-filled by Firestore server on write           |

## 5. Customizing before submission (per the rubric)

- **App identity**: edit `colorPrimary`/`colorAccent` in `res/values/colors.xml`,
  app name in `strings.xml`, and the launcher icon vectors in
  `res/drawable/ic_launcher_*.xml`.
- **About page**: fill in `about_members_details` and `about_github_url` in
  `strings.xml` with your real group/student details and GitHub repo link.
- **Day/Night theme**: already wired up via the menu's "Toggle Day / Night"
  option and `values-night/` resources — test both modes.
- **GitHub**: push this whole `HazardApp/` folder (it already has a
  `.gitignore` excluding `google-services.json` — decide as a group whether to
  keep API keys out of a public repo, or make the repo private).

## 6. What still needs group work

- Different marker **icons** (not just colors) per category — swap
  `BitmapDescriptorFactory.defaultMarker(...)` in `MainActivity.renderMarkers()`
  for custom PNG/vector icons via `BitmapDescriptorFactory.fromResource(...)`.
- Photo attachment for reports (Firebase Storage) — optional stretch feature.
- Written report, YouTube demo video, and role division writeup (see
  `report-outline.docx` provided separately).
