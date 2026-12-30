<img src="screenshots/icon-512.png" width="96" alt="">

# Translate

Translation that happens on the phone: text you type, paste, select in another app or photograph. For the [Mudita Kompakt](https://mudita.com/products/kompakt/) and other E Ink devices with Android 12 or later.

| | | | |
|---|---|---|---|
| ![Translating](screenshots/1-translate.png) | ![Over another app](screenshots/2-selection.png) | ![Languages](screenshots/3-languages.png) | ![From a picture](screenshots/4-picture.png) |

## Features

- **Type or paste:** the translation appears when you pause.
- **Selected text:** choose Translate in the menu of apps such as Mailbox, Messaging and Memo.
- **Pictures:** read the words from a photo, check them and translate.
- **Languages:** 59 to download, and any two can be paired, by way of English.
- **Latin letters:** see how Greek, Cyrillic, Japanese and other scripts sound.
- **Copy and Share:** send a translation on, or to Memo as a note.
- **Saved draft:** what you typed is still there after the app closes.

Everything it does, in detail: [the guide](docs/GUIDE.md).

## Good to know

- Nothing is translated until you download a language, 15 to 80 MB each. Some of Mozilla's models are still trials, and are marked.
- It does not speak, listen, or translate documents or web pages.

## Install

Download [tsuyaku.apk](https://github.com/wanderwildwood/tsuyaku/releases/latest/download/tsuyaku.apk) and open it on the phone. For updates, use [InkWell](https://github.com/kongeskog/inkwell) or [Obtainium](https://github.com/ImranR98/Obtainium).

## Privacy

What you translate is never sent anywhere. The app goes online only to download a language you press, from Mozilla's store or GitHub. No history is kept beyond the text you are working on. The full list is in the [privacy policy](PRIVACY.md).

## Building

Needs the Android NDK named in `app/build.gradle.kts`.

```
git submodule update --init --recursive
./gradlew assembleRelease
```

Without a signing key of your own in `signing/`, the APK comes out unsigned.

## Credits and license

A fork of [Offline Translator](https://github.com/DavidVentura/offline-translator) by David Ventura (GPL version 3 or later). Uses the [Bergamot translator](https://github.com/browsermt/bergamot-translator), [Tesseract](https://github.com/tesseract-ocr/tesseract), Mozilla's translation models (MPL 2.0) and Mudita's [MMD](https://github.com/mudita/MMD). All the parts and their licenses are in [the guide's credits](docs/GUIDE.md#credit).

[GPL-3.0-only](LICENSE); files carried over from Offline Translator keep their own notice, version 3 or later. Questions and ideas: [Discord](https://discord.gg/UMW8yJg7dQ).
