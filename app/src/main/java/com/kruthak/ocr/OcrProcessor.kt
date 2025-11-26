package com.kruthak.smartgrocery.ocr

import android.content.Context
import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import kotlinx.coroutines.tasks.await

class OcrProcessor(private val ctx: Context) {

    suspend fun processBitmap(bitmap: Bitmap): String {
        // Preprocessing steps could be: rotation correction, contrast adjust, binarization (omitted here)
        val image = InputImage.fromBitmap(bitmap, 0)
        val recognizer = TextRecognition.getClient()
        val result = recognizer.process(image).await()
        val sb = StringBuilder()
        for (block in result.textBlocks) {
            sb.append(block.text).append("\n")
        }
        return sb.toString().trim()
    }
}
