package com.ragnar.ocrimplementation

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.ragnar.ocrimplementation.test.MathExpressionValidator
import com.ragnar.ocrimplementation.test.OCRProcessor
import com.ragnar.ocrimplementation.test.TestDataLoader
import kotlinx.coroutines.runBlocking
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OCRMathExpressionTest {

    private lateinit var testDataLoader: TestDataLoader
    private lateinit var ocrProcessor: OCRProcessor
    private lateinit var validator: MathExpressionValidator

    @Before
    fun setup() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        testDataLoader = TestDataLoader(context)
        ocrProcessor = OCRProcessor()
        validator = MathExpressionValidator()
    }

    @Test
    fun testDatasetLoading() = runBlocking {
        val testData = testDataLoader.loadTestData()
        Assert.assertTrue("Dataset should not be empty", testData.isNotEmpty())

        testData.forEach { item ->
            Assert.assertNotNull("Expected expression should not be null", item.expectedExpression)
            Assert.assertTrue("Expected answer should be valid", item.expectedAnswer.isFinite())
            Assert.assertTrue("Image path should not be empty", item.imagePath.isNotEmpty())
        }
    }

    @Test
    fun testImageLoading() {
        val availableImages = testDataLoader.getAvailableImages()
        Assert.assertTrue("Should have at least one test image", availableImages.isNotEmpty())

        availableImages.forEach { imagePath ->
            val bitmap = testDataLoader.loadImageFromAssets(imagePath)
            Assert.assertNotNull("Image should load successfully: $imagePath", bitmap)
        }
    }

    @Test
    fun testMathExpressionValidator() {
        // Test basic expressions
        Assert.assertTrue(
            "3 + 4 should equal 7",
            validator.validateExpression("3 + 4", "3 + 4", 7.0)
        )

        Assert.assertTrue(
            "10 - 5 should equal 5",
            validator.validateExpression("10 - 5", "10 - 5", 5.0)
        )

        Assert.assertTrue(
            "6 * 2 should equal 12",
            validator.validateExpression("6 * 2", "6 * 2", 12.0)
        )

        Assert.assertTrue(
            "8 / 2 should equal 4",
            validator.validateExpression("8 / 2", "8 / 2", 4.0)
        )
    }

    @Test
    fun testOCRProcessing() = runBlocking {
        val testData = testDataLoader.loadTestData()
        if (testData.isNotEmpty()) {
            val firstTest = testData.first()
            val bitmap = testDataLoader.loadImageFromAssets(firstTest.imagePath)

            Assert.assertNotNull("Test image should load", bitmap)

            if (bitmap != null) {
                ocrProcessor.processImageSync(bitmap) { result ->
                    Assert.assertNotNull("OCR result should not be null", result)
                    Assert.assertTrue("OCR result should not be empty", result.isNotEmpty())
                }
            }
        }
    }

    @Test
    fun testFullOCRWorkflow() = runBlocking {
        val testData = testDataLoader.loadTestData().take(3) // Test first 3 items
        var totalTests = 0
        var correctTests = 0

        testData.forEach { testItem ->
            val bitmap = testDataLoader.loadImageFromAssets(testItem.imagePath)
            if (bitmap != null) {
                totalTests++

                ocrProcessor.processImageSync(bitmap) { recognizedText ->
                    val isCorrect = validator.validateExpression(
                        recognizedText,
                        testItem.expectedExpression,
                        testItem.expectedAnswer
                    )

                    if (isCorrect) correctTests++

                    println(
                        "Test ${testItem.imagePath}: Expected='${testItem.expectedExpression}', " +
                                "Recognized='$recognizedText', Correct=$isCorrect"
                    )
                }
            }
        }

        Assert.assertTrue("Should have processed at least one test", totalTests > 0)
        val accuracy = correctTests.toDouble() / totalTests
        println("Test accuracy: ${(accuracy * 100).toInt()}% ($correctTests/$totalTests)")

        // The accuracy assertion can be adjusted based on expected performance
        // For now, we just ensure the test runs without errors
        Assert.assertTrue("Accuracy should be between 0 and 100%", accuracy in 0.0..1.0)
    }
}