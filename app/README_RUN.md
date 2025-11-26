RUN INSTRUCTIONS & DESIGN NOTES

1) Open the project in Android Studio (Electric Eel or newer recommended).
2) Gradle will download ML Kit and Compose dependencies. Make sure you have internet for the first build.
3) Connect an Android device or use emulator with camera support.
4) Run 'app' module. Grant camera permission when prompted.
5) Click 'Capture List (Camera)' to take a photo of a handwritten list. Or 'Use Sample' to test instantly.

Design Notes (short):
- Architecture: MVVM with a ViewModel (GroceryViewModel), a simple Repository pattern can be added for persistence.
- OCR: ML Kit on-device Text Recognition (no cloud). Preprocessing (rotate, adjust contrast/brightness, crop) recommended before passing to the recognizer.
- Parsing: Regex-based lightweight parser that extracts numeric qty and units; robust parsing needs more rules and normalization.
- Recipe Gen: A local rule-based engine mapping ingredient keywords to recipes. This satisfies the "no-cloud" requirement and keeps resource usage low.
- LLM Option: For richer recipe generation, integrate a lightweight on-device LLM (eg. Llama.cpp builds) — however, packaging such a model into APK increases size and requires native work. The fallback here is deterministic rule-based generation.

Error Handling:
- OcrProcessor returns raw text; errors are surfaced in the UI by leaving rawText empty.
- Parsing failures produce empty ingredient list; UI allows editing raw text.
- For model initialization failure (on-device LLM), provide a documented fallback: use the rule-based generator or temporary cloud API (if allowed).

Security & Offline:
- All cores run offline. To persist data securely, integrate EncryptedSharedPreferences or SQLCipher for Room (not included in this minimal prototype).

Packaging & Size:
- APK size depends on build; enable minify/ProGuard and remove debug symbols to reduce size.
