# පුණ්‍යානුමෝදනා පත — Offline Android & Web App

බෞද්ධ පිංකම් සඳහා දායකයාගේ නම, දායකත්වය සහ ස්ත්‍රී පුරුෂභාවය ඇතුළත් කර, ලස්සන සිංහල පුණ්‍යානුමෝදනා පෙළක් පෝස්ටර් template එකේ නියම තැනට යොදා PNG / PDF ලෙස සුරකින හෝ බෙදාගන්නා app එකකි. App එක **සම්පූර්ණයෙන්ම offline** ය; internet අවශ්‍ය නැත.

## APK දෙක

| App | අරමුණ | APK නම |
|---|---|---|
| පුණ්‍යානුමෝදනා | පත සාදන ප්‍රධාන app එක | `Punyanumodana.apk` |
| පුණ්‍යානුමෝදනා Admin | Request Key එකක් පරීක්ෂා කර Approve Key එකක් සාදන app එක | `Punyanumodana-Admin.apk` |

GitHub Actions `Build apk.yml` workflow එකෙන් මේ නම් දෙකෙන්ම APK සාදා `Punyanumodana-APKs` artifact එකට දමයි.

### User APK එක = Web app එකේ WebView wrapper

User APK එක hosted web app එක (`WEB_APP_URL`) WebView එකක විවෘත කරයි. එබැවින් web app එකේ වෙනස්කම් host එකට upload කළ පසු Android app එකට APK නැවත build කිරීම අවශ්‍ය නොවේ (service worker network-first ලෙස web app එක යාවත්කාලීන කරයි).

- GitHub repository එකේ **Settings → Secrets and variables → Actions → Variables** තුළ `WEB_APP_URL` (උදා: `https://punyanumodana.example.org/`) සකසන්න. HTTPS විය යුතුය.
- Local build එකේදී: `./gradlew -PwebAppUrl=https://... assembleUserRelease`. URL එක නොමැති APK එකක් ආරම්භයේදී පණිවිඩයක් පමණක් පෙන්වයි.
- Admin APK එක web app එක භාවිත නොකරයි; Approve Key සෑදීම එහි ඇත.

මේ ෆෝල්ඩරයේ `dist/` තුළ build කරන ලද `Punyanumodana.apk`, `Punyanumodana-Admin.apk` සහ `SHA256SUMS.txt` ඇත.

## Web app (iPhone / Apple)

එකම පුණ්‍යානුමෝදනා පත සාදන **static web app** එකක් `web app/` ෆෝල්ඩරයේ ඇත. එය iPhone, iPad සහ ඕනෑම නවීන browser එකක වැඩ කරයි. Backend එකක් හෝ database එකක් නැත; දායක විස්තර server එකට යන්නේ නැත.

- **Hosting:** `web app/` ෆෝල්ඩරයේ **ඇතුළත** ගොනු HTTPS static host එකකට upload කරන්න (Netlify, Cloudflare Pages, GitHub Pages හෝ වෙනත් host). `file://` ලෙස double-click කරන්න එපා.
- **iPhone install:** Safari → Share → **Add to Home Screen**. Apple, වෙබ් අඩවියකට ස්වයංක්‍රීයව install කිරීමට ඉඩ නොදේ; app එකේ Install App බොත්තම නිවැරදි පියවර පෙන්වයි.
- **Free use & activation:** උපාංගයකට පත් **3** ක් නොමිලේ සෑදිය හැක. ඉන් පසු Request Key එක Admin app එකට යවා, ලැබෙන Approve Key එක paste කර එක් වරක් activate කරන්න; activate කළ පසු අසීමිත පත් සෑදිය හැක. Approval එක locally verify වී සෘජුවම විවෘත වේ.
- **Safari → Home Screen:** iPhone Home Screen web apps Safari storage එකෙන් වෙන්ව පවතී. App එකේ cookie/hash handoff එක සහ **Transfer code** එක මගින් approval එක රැගෙන යා හැක. Activation එක localStorage, `pnm_activation` cookie සහ IndexedDB යන තැනක verified පිටපත් ලෙස තබා, සෑම launch එකකදීම නැවත verify කරයි. වඩාත්ම විශ්වාසදායක ක්‍රමය: පළමුව Home Screen එකට එකතු කර, installed app එක තුළ activate කරන්න.
- **Security:** Web app එකේ ඇත්තේ public key එක පමණි. මුළු repository එක public host එකකට හෝ public GitHub repo එකකට දාන්න එපා; Admin private key සහ keystore repository එකේ ඇත.

සම්පූර්ණ hosting, install, activation, offline සහ troubleshooting උපදෙස්: [`web app/README.md`](web%20app/README.md).

## ප්‍රධාන විශේෂාංග

- සාමාන්‍ය පෝස්ටර් template එක app එක තුළම ඇත; අවශ්‍ය නම් ඔබේම පෝස්ටරයක් upload කරන්න පුළුවන්.
- Upload කළ template එකේ පෙළ යොදන හිස් තැන ස්වයංක්‍රීයව හඳුනාගෙන, ඇඟිල්ලෙන් drag / resize කර නිවැරදි කරගන්න පුළුවන්.
- පෙළ template එකේ සීමාවෙන් එළියට නොයන ලෙස font size එක ස්වයංක්‍රීයව කුඩා වේ; ඉතා කුඩා වීමට සිදුවුවහොත් app එක අවවාද පණිවිඩයක් පෙන්වයි.
- Noto Serif Sinhala font එක app එක තුළම bundle කර ඇත; දුරකථනයේ font එක මත රඳා නොපවතී.
- දායකත්වයේ උදාහරණ මූල්‍යමය / ද්‍රව්‍යමය / මිශ්‍ර ආධාර ලෙස පෙන්වයි.
- පිරිමි / ගැහැණු තේරීම අනුව `මහතාටත්, එතුමාගේ` හෝ `මහත්මියටත්, එතුමියගේ` ලෙස පෙළ සකස් වේ.
- අවශ්‍ය නම් අමතර පණිවිඩයක් ලියා ප්‍රධාන පෙළට පසුව එකතු කරන්න පුළුවන්.
- PNG සහ A4 PDF ලෙස සුරකින්න, WhatsApp / වෙනත් app හරහා බෙදාගන්න, හෝ print කරන්න.
- Activation එක offline ECDSA keypair එකකින් සිදුවේ; user app එකේ ඇත්තේ public key එක පමණි.

## GitHub Actions හරහා APK සෑදීම

1. මේ ෆෝල්ඩරයේ අන්තර්ගතය **private** GitHub repository එකකට push කරන්න. (`app/keystore/punyanumodana.jks` සහ admin private key ඇතුළත් විය යුතුය.)
2. Repository එකේ **Actions** tab එකට ගොස් **Build APKs** තෝරන්න.
3. **Run workflow** එබන්න. `main` හෝ `master` branch එකට push කිරීමෙන්ද build එක ආරම්භ වේ.
4. Build එක අවසන් වූ පසු **Artifacts → Punyanumodana-APKs** බාගන්න.
5. ZIP එකේ ඇති `Punyanumodana.apk` සහ `Punyanumodana-Admin.apk` දුරකථනයට install කරන්න. `SHA256SUMS.txt` එකෙන් ගොනු සත්‍යාපනය කළ හැක.

Workflow එක Java 17, Android SDK 35 සහ build-tools 34.0.0 ස්ථාපනය කර `assembleUserRelease` සහ `assembleAdminRelease` ධාවනය කරයි.

## දුරකථනයේ install කිරීම

- APK install කිරීමට “Unknown sources” / “Install unknown apps” අවසර දෙන්න.
- පළමුව **Admin app** එක සහ **User app** එක දෙකම install කරන්න.
- දෙකම එකම දුරකථනයේ තැබිය හැක; අවශ්‍ය නම් Admin app එක වෙනම උපාංගයක තබා WhatsApp මගින් key හුවමාරු කරන්න.

## Activation සිදුවන ආකාරය

1. User app එක විවෘත කරන්න. එය **Request Key** එකක් පෙන්වයි (උදා: `PNM-XXXXX-XXXXX-XXXXX-XXXXX`).
2. එය copy කර Admin app එකට යවන්න (WhatsApp / copy-paste).
3. Admin app එකේ paste කර **Approve Key සාදන්න** ඔබන්න. එය වලංගු නම් **Approve Key** එකක් සාදයි (`PNMA1...`).
4. එය copy කර User app එකේ **Activate** තිරයේ paste කර activate කරන්න.
5. Activation එක දුරකථනයේ SharedPreferences තුළ සුරැකේ. App data clear කළ විට නැවත activate කිරීමට සිදු වේ.

### ආරක්ෂණ අවවාදය

- Admin app එකේ ECDSA **private key** එක source code තුළම ඇත. එබැවින් repository එක **public** කරන්න එපා; public කළහොත් ඕනෑම කෙනෙකුට Admin app එක නැවත build කර keys සාදාගත හැක.
- Signing keystore එක සහ එහි password ද source තුළම ඇත. මෙය private distribution එකකට සුදුසුය; Play Store එකට පළ කරන්නේ නම් වෙනම keystore එකක් සහ secrets භාවිත කරන්න.
- APK එක වෙනත් කෙනෙකුට ලබා දෙන විට ඔවුන්ට admin keypair එක ලබා නොදෙන්න. User APK එකේ private key එක නොමැත.

## Template එකේ පෙළ තැබීම

- සාමාන්‍ය පෝස්ටරයේ පහළ ක්‍රීම් පැහැති කොටසට default region එක සකසා ඇත: `(0.055, 0.548, 0.945, 0.870)`.
- ඔබේම පෝස්ටරයක් upload කළ විට app එක විශාලතම ලා පැහැති ප්‍රදේශය සොයා එයට inset එකක් යොදයි.
- **පෙළ ස්ථානය සකසන්න** මගින් විවෘත වන තිරයේ හතරැස් කොටුව ඇඟිල්ලෙන් ගෙන යන්න හෝ කෙළවරේ handles වලින් size කරන්න. `සුරකින්න` ඔබන්න.
- පෙළ සෑම විටම මේ කොටුව තුළම clip වේ. පෙළ ගැලපෙන්නේ නැති නම් app එක error එකක් පෙන්වයි; එවිට region එක තරමක් විශාල කරන්න හෝ අමතර පණිවිඩය කෙටි කරන්න.
- සිංහල පෙළ රේඛා නොව, paragraph කිහිපයක් ලෙස මධ්‍යගතව යෙදේ. Custom template එකක් නැවත upload කළ විට පෙර region එක වෙනුවට අලුත් auto-detected region එකක් යෙදේ.

## Output සහ බෙදාගැනීම

- **PNG:** `Pictures/Punyanumodana/` (Android 10+) හෝ public Pictures (Android 7–9).
- **PDF:** A4 එකේ තනි පිටුවක්, `Downloads/Punyanumodana/` (Android 10+) හෝ public Downloads (Android 7–9).
- **WhatsApp:** PNG හෝ PDF තෝරා WhatsApp යෙදුමට share කරයි. WhatsApp නොමැති නම් වෙනත් බෙදාගැනීමේ යෙදුම් ලැයිස්තුවක් විවෘත වේ.
- **Print:** Android Print framework හරහා A4 PDF එකක් සාදා print කරයි.
- Android 7–9 වලදී පළමු save එකේදී storage අවසරය ඉල්ලනු ලැබේ.

## Local build

අවශ්‍යතා: JDK 17 (හෝ 21), Android SDK Platform 35, Build Tools 34.0.0.

```bash
# local.properties එකේ SDK path එක දමන්න
# sdk.dir=/path/to/Android/Sdk

./gradlew assembleUserRelease assembleAdminRelease
```

Linux/macOS:

```bash
chmod +x gradlew
./gradlew clean assembleUserRelease assembleAdminRelease
```

Windows:

```bat
gradlew.bat clean assembleUserRelease assembleAdminRelease
```

Outputs:

```text
app/build/outputs/apk/user/release/app-user-release.apk
app/build/outputs/apk/admin/release/app-admin-release.apk
```

## Project structure

```text
app/src/main/java/lk/punyanumodana/receipt/   # shared UI, rendering, export, activation
app/src/main/assets/template.png             # built-in poster
app/src/main/assets/fonts/                   # Noto Serif Sinhala + OFL license
app/src/user/java/.../AdminSigning.java      # stub — no private key
app/src/admin/java/.../AdminSigning.java     # ECDSA private key (keep private!)
app/src/main/res/values/                     # colors, styles, shared strings
web app/                                     # static iPhone/iPad PWA (no backend)
web app/README.md                            # web hosting, install, activation guide
app/src/user/res/values/strings.xml          # user app label
app/src/admin/res/values/strings.xml         # admin app label
.github/workflows/Build apk.yml              # APK build workflow
```

## Font බලපත්‍රය

Noto Serif Sinhala font එක SIL Open Font License යටතේ බෙදාහරිනු ලැබේ. සම්පූර්ණ බලපත්‍ර පෙළ `app/src/main/assets/fonts/OFL.txt` තුළ ඇත.

## ගැටලු විසඳීම

| ගැටලුව | විසඳුම |
|---|---|
| Build එකේදී SDK 35 නොමැති බව කියයි | `sdkmanager 'platforms;android-35' 'build-tools;34.0.0'` ධාවනය කරන්න. |
| APK install නොවේ | පැරණි app එකක් ඇත්නම් එය uninstall කරන්න; signing key එක වෙනස් නම් Android එයට ඉඩ නොදේ. |
| Template පෙළ ඉහළට / පහළට යයි | **පෙළ ස්ථානය සකසන්න** තුළ කොටුව නිවැරදි කරන්න. |
| “පෙළ සඳහා ඉඩ මදි” යයි පෙන්වයි | අමතර පණිවිඩය කෙටි කරන්න හෝ region එක විශාල කරන්න. |
| WhatsApp button එක වෙනත් app විවෘත කරයි | WhatsApp install කර නැත; එය සාමාන්‍යයෙන් අපේක්ෂිතය. |
| Request Key එක නැවත සෑදේ | App data clear කළ විටය. Activate කළ පසු එය නැවත අවශ්‍ය නැත. |
| Web app එකේ Install App නොපෙනේ | iPhone හි Safari Share → Add to Home Screen භාවිත කරන්න; https ලිපිනයක් විය යුතුය. |
| iPhone installed app එකේ නැවත activate ඉල්ලයි | Activation එක දැන් localStorage, `pnm_activation` cookie සහ IndexedDB යන තැනක verified පිටපත් ලෙස තබයි. Safari තුළ activate කර පසුව install කළා නම්, Success/Install තිරයේ Transfer code එක installed app එකේ Transfer code කොටුවට paste කරන්න. පළමුව Home Screen එකට එකතු කර installed app එක තුළ activate කිරීම වඩාත්ම විශ්වාසදායකයි. |

## තාක්ෂණික සටහන්

- Java පමණි; AndroidX හෝ බාහිර UI library නැත.
- Min SDK 24 (Android 7.0), compile SDK 35, target SDK 34.
- Receipt rendering: `Canvas` + `StaticLayout` + bundled variable font; auto-fit සහ region clipping.
- PDF: `PdfDocument` A4 (595×842 pt), 16 pt margin.
- Sharing: custom `ContentProvider` (`ReceiptFileProvider`) — FileProvider අවශ්‍ය නැත.
- Activation: ECDSA P-256 / SHA256withECDSA, Base32 request key + checksum, URL-safe Base64 signature.
- Storage: MediaStore (API 29+) සහ legacy public folders + runtime permission (API 24–28)."# punyanumodana-android-apk" 
