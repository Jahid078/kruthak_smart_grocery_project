Kruthak - Smart Grocery-to-Recipe Utility (Android)
====================================================

Contents:
- Minimal Android Studio project skeleton (Kotlin + Jetpack Compose)
- Uses Camera Intent + ML Kit on-device Text Recognition for OCR (client must add Gradle/maven repo fetch)
- Parses recognized text into structured ingredients (name, quantity, unit)
- Local rule-based recipe generator (no cloud calls)
- MVVM architecture (ViewModel + Repository)
- Instructions to run and notes about on-device LLM vs fallback

Important:
- This is a prototype skeleton intended for demonstration and interview presentation.
- You will need Android Studio and internet to download dependencies (ML Kit) the first time you build.
- The final APK size depends on build settings. Optimize with ProGuard/R8 and remove unused libs to stay within size limits.

Files of interest:
- app/src/main/java/com/kruthak/MainActivity.kt
- app/src/main/java/com/kruthak/ui/GroceryViewModel.kt
- app/src/main/java/com/kruthak/ocr/OcrProcessor.kt
- app/src/main/java/com/kruthak/recipes/RecipeGenerator.kt
- app/README_RUN.md  (run instructions & design notes)

What this prototype does:
1. Let user take a photo of handwritten grocery list.
2. Runs ML Kit on-device text recognition to extract raw text.
3. Uses a parser to extract (name, quantity, unit) tuples.
4. Generates candidate recipes using a local rules-based engine.
5. Shows structured list + recipes in UI.

If you want, I can further:
- Expand to camera preview + crop
- Add confidence scores and UI improvements
- Implement encrypted local DB (Room + SQLCipher)
- Provide a sample APK (built and optimized)

Enjoy — and best of luck with your Kruthak application!
