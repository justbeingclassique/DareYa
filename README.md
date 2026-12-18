# Truth or Dare 21+ (native Android, built by GitHub)

## Build it
1. Create a PUBLIC GitHub repo and upload everything in this folder (keep the app/ and .github/ folders).
2. Open the Actions tab. "Build APK" runs on each push (or press Run workflow).
3. Open the finished run, download the truth-or-dare-apk artifact, unzip, install app-release.apk.
   (Allow "install unknown apps" for your browser or Files app when asked.)

## Add more cards without rebuilding
Edit cards.json in your repo (add lines to any category list) and commit.
The app downloads it automatically in the background every 12 hours,
every time the app opens, or instantly with the "Refresh cards now" button.
Categories: Real Life, Nasty, Naughty, Suggestive, Explicit.

The repo must stay public so the app can read cards.json.

## Cards
cards.json holds all the cards (over 300 hand-written cards). The build bundles it into the app so it works offline
from the first launch; after that the app keeps itself updated from this file on GitHub.
Add cards to any list in cards.json, commit, and tap "Refresh cards now" in the app.
