# Play Store pass - what is done in 2.3 and what is left for Ace

Done in the repo:
- Adaptive launcher icon refreshed (pixel coin + crown vector, `res/drawable/ic_fg.xml`, dark teal background `#071417`).
- versionCode 5 / versionName 2.3.
- Store icon, 1024x500 feature graphic and 6 pixel-style screenshot layout mockups in `store/`.
- Short (<=80 chars) and full listing text in `store/listing.md`, plus data-safety notes.
- App has no INTERNET permission, no ads, no analytics (passes Play's Data Safety as "no data collected").

Left for Ace / his dad (Play Console, on the dev account):
1. Build the signed release bundle: the workflow only builds the debug APK today, so an `.aab` signed with the upload key is still needed (same as WestConnect's pass).
2. Take 2-8 real screenshots on the phone (Play wants actual device captures; the mockups are layout references only).
3. Upload the 512x512 icon and 1024x500 feature graphic from `store/`.
4. Paste the short + full description from `store/listing.md`.
5. Privacy policy URL (a page on his site like WestConnect's) - Play requires a link even when no data is collected.
6. Fill the Console forms: Data safety ("no data collected"), content rating questionnaire, app access (no login needed), target audience (13+ / Everyone).
7. Upload from his dad's developer account and submit for review.

Note: Play requires new apps to target Android 15 (API 35); the app already compiles against API 35.
