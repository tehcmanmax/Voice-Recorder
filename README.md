# Fossify Voice Recorder (Personal Fork)

> **Side-by-side personal fork** of [FossifyOrg/Voice-Recorder](https://github.com/FossifyOrg/Voice-Recorder) with:
> - Opt-in **Resume recording automatically after switching back to this profile** toggle (under **Settings → Recording**, disabled by default) for multi-user Android / GrapheneOS setups.
> - One-tap **Send to T3 Code** import (`com.t3tools.t3code` / `.preview` / `.dev`) from every Player row, multi-select action bar (up to 8 recordings), and a quiet post-recording notification (toggleable in **Settings → Recording**), with automatic fallback to the system share sheet if T3 Code isn't installed in the current profile.
>
> - **Package ID:** `org.fossify.voicerecorder.fork` (coexists alongside official `org.fossify.voicerecorder` with no package or provider conflicts)
> - **Launcher name:** `Voice Recorder (Fork)`
> - **Signing certificate SHA-256:** `A9:03:D8:91:20:40:02:D1:98:91:F7:0D:2C:B4:2C:94:4B:BC:63:B5:A9:4C:DF:76:12:02:60:5E:91:71:37:D9`
> - **Upstream tracking:** [Issue #481](https://github.com/FossifyOrg/Voice-Recorder/issues/481) · [PR #480](https://github.com/FossifyOrg/Voice-Recorder/pull/480) (clean upstream branch kept on `feature/auto-record-on-profile-switch`)
>
> ### Install & auto-update with Obtainium
> - **[Add to Obtainium (one-tap import)](https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22org.fossify.voicerecorder.fork%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Ftehcmanmax%2FVoice-Recorder%22%2C%22author%22%3A%22tehcmanmax%22%2C%22name%22%3A%22Voice%20Recorder%20%28Fork%29%22%7D)**
> - Or paste `https://github.com/tehcmanmax/Voice-Recorder` in Obtainium → **Add App**, or import [`obtainium.json`](obtainium.json).
> - Bare deep link: `obtainium://app/%7B%22id%22%3A%22org.fossify.voicerecorder.fork%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Ftehcmanmax%2FVoice-Recorder%22%2C%22author%22%3A%22tehcmanmax%22%2C%22name%22%3A%22Voice%20Recorder%20%28Fork%29%22%7D`
>
> ### Cutting a new release
> Bump `VERSION_NAME` (e.g. `1.7.5-fork.2`) and `VERSION_CODE` in `gradle.properties`, commit, then push a matching `*-fork.*` tag (or trigger the **Fork Release (Obtainium)** workflow manually).

---

## Fossify Voice Recorder

<img alt="Logo" src="graphics/icon.webp" width="120" />

<a href="https://play.google.com/store/apps/details?id=org.fossify.voicerecorder"><img alt='Get it on Google Play' src='https://play.google.com/intl/en_us/badges/static/images/badges/en_badge_web_generic.png' height=80/></a> <a href="https://f-droid.org/packages/org.fossify.voicerecorder/"><img src="https://fdroid.gitlab.io/artwork/badge/get-it-on-en.svg" alt="Get it on F-Droid" height=80/></a> <a href="https://apt.izzysoft.de/fdroid/index/apk/org.fossify.voicerecorder"><img src="https://gitlab.com/IzzyOnDroid/repo/-/raw/master/assets/IzzyOnDroid.png" alt="Get it on IzzyOnDroid" height=80/></a>

Introducing Fossify Voice Recorder – where capturing crystal-clear audio and preserving precious moments is effortless and enjoyable. Seamlessly blend
simplicity with functionality as you embark on a journey of seamless recording experiences tailored to your needs.

**🔊 HIGH-QUALITY AUDIO CAPTURE:**  
Remember every word, every note, and every emotion with pristine audio quality. Fossify Voice Recorder empowers you to capture high-fidelity recordings
effortlessly, ensuring that every detail is preserved with clarity and precision.

**🎙️ VERSATILE RECORDING OPTIONS:**  
From voice memos to musical inspirations, this intuitive app transforms your device into a versatile recording studio. Explore the freedom to document your
surroundings and unleash your creativity with ease.

**🚀 NO-FUSS FUNCTIONALITY:**  
Enjoy a clutter-free experience with Fossify Voice Recorder. Say goodbye to unnecessary features and hello to a streamlined interface designed for intuitive
navigation and seamless recording.

**📊 INTUITIVE VISUALIZATION:**  
Immerse yourself in the recording process with real-time sound volume visualization. Experience the thrill of monitoring your recordings with a sleek,
interactive display that enhances your recording experience.

**🔒 PRIVACY-FIRST APPROACH:**  
Rest easy knowing that your privacy is our priority. Fossify Voice Recorder operates offline, ensuring maximum privacy, security, and stability without the need
for internet access. Your recordings remain confidential and under your control at all times.

**🎨 CUSTOMIZABLE INTERFACE:**  
Personalize your recording experience with customizable colors and themes. Embrace the sleek elegance of material design and dark theme options, offering a
visually stunning experience tailored to your preferences.

**🤝 USER-FRIENDLY FEATURES:**  
Discover intuitive functionalities like customizable filename formats and practical widgets for quick recordings. With Fossify Voice Recorder, the power to
record is in your hands.

**🌐 AD-FREE & OPEN-SOURCE:**  
Say goodbye to intrusive ads and unnecessary permissions. Fossify Voice Recorder is ad-free, fully open-source, and grants you the freedom to use the app as you
please, without compromise.

Capture moments, preserve memories, and unleash your creativity with Fossify Voice Recorder. Download now and experience recording like never before.

➡️ Explore more Fossify apps: https://www.fossify.org<br>
➡️ Open-Source Code: https://www.github.com/FossifyOrg<br>
➡️ Join the community on Reddit: https://www.reddit.com/r/Fossify<br>
➡️ Connect on Telegram: https://t.me/Fossify

<div align="center">
<img alt="App image" src="fastlane/metadata/android/en-US/images/phoneScreenshots/1_en-US.png" width="30%">
<img alt="App image" src="fastlane/metadata/android/en-US/images/phoneScreenshots/2_en-US.png" width="30%">
<img alt="App image" src="fastlane/metadata/android/en-US/images/phoneScreenshots/3_en-US.png" width="30%">
</div>
