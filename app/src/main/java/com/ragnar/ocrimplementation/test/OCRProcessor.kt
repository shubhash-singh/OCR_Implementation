package com.ragnar.ocrimplementation.test

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class OCRProcessor {

    private val textRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    fun processImage(bitmap: Bitmap, callback: (String) -> Unit) {
        val image = InputImage.fromBitmap(bitmap, 0)

        textRecognizer.process(image)
            .addOnSuccessListener { visionText ->
                val recognizedText = cleanMathExpression(visionText.text)
                callback(recognizedText)
            }
            .addOnFailureListener { e ->
                callback("Error: ${e.message}")
            }
    }

    suspend fun processImageSync(bitmap: Bitmap, callback: (String) -> Unit) {
        return suspendCancellableCoroutine { continuation ->
            val image = InputImage.fromBitmap(bitmap, 0)

            textRecognizer.process(image)
                .addOnSuccessListener { visionText ->
                    val recognizedText = cleanMathExpression(visionText.text)
                    callback(recognizedText)
                    continuation.resume(Unit)
                }
                .addOnFailureListener { e ->
                    callback("Error: ${e.message}")
                    continuation.resume(Unit)
                }
        }
    }

    private fun cleanMathExpression(rawText: String): String {
        return rawText
            .replace("\n", " ")
            .replace("\t", " ")
            .replace("\\s+".toRegex(), " ")
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("–", "-")
            .replace("=", "")
            .replace("equals", "")
            .replace("is", "")
            .trim()
            .let { text ->
                // Extract only mathematical expression (numbers and operators)
                val mathPattern = "[0-9+\\-*/()\\s]+".toRegex()
                val matches = mathPattern.findAll(text)
                matches.joinToString("") { it.value }.trim()
            }
    }

    fun release() {
        textRecognizer.close()
    }
}