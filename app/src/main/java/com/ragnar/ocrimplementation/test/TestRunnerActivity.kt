package com.ragnar.ocrimplementation.test

import android.os.Bundle
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ragnar.ocrimplementation.R
import kotlinx.coroutines.launch

class TestRunnerActivity : AppCompatActivity() {

    private lateinit var testDataLoader: TestDataLoader
    private lateinit var ocrProcessor: OCRProcessor
    private lateinit var validator: MathExpressionValidator
    private lateinit var testResultsAdapter: TestResultsAdapter

    // UI Components
    private lateinit var btnStartTests: Button
    private lateinit var btnClearResults: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var tvStatus: TextView
    private lateinit var recyclerViewResults: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_test_runner)

        initializeViews()
        initializeComponents()
        setupUI()
    }

    private fun initializeViews() {
        btnStartTests = findViewById(R.id.btnStartTests)
        btnClearResults = findViewById(R.id.btnClearResults)
        progressBar = findViewById(R.id.progressBar)
        tvStatus = findViewById(R.id.tvStatus)
        recyclerViewResults = findViewById(R.id.recyclerViewResults)
    }

    private fun initializeComponents() {
        testDataLoader = TestDataLoader(this)
        ocrProcessor = OCRProcessor()
        validator = MathExpressionValidator()
        testResultsAdapter = TestResultsAdapter()
    }

    private fun setupUI() {
        recyclerViewResults.apply {
            layoutManager = LinearLayoutManager(this@TestRunnerActivity)
            adapter = testResultsAdapter
        }

        btnStartTests.setOnClickListener {
            runTests()
        }

        btnClearResults.setOnClickListener {
            clearResults()
        }
    }

    private fun runTests() {
        btnStartTests.isEnabled = false
        progressBar.visibility = android.view.View.VISIBLE
        tvStatus.text = "Loading test data..."

        lifecycleScope.launch {
            try {
                val testData = testDataLoader.loadTestData()

                if (testData.isEmpty()) {
                    tvStatus.text = "No test data found"
                    Toast.makeText(this@TestRunnerActivity,
                        "No test data found in assets", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                tvStatus.text = "Running OCR tests... (${testData.size} images)"

                val results = mutableListOf<TestResult>()
                var correctCount = 0

                for ((index, testItem) in testData.withIndex()) {
                    tvStatus.text = "Processing image ${index + 1}/${testData.size}"

                    val bitmap = testDataLoader.loadImageFromAssets(testItem.imagePath)
                    if (bitmap != null) {
                        ocrProcessor.processImageSync(bitmap) { recognizedText ->
                            val isCorrect = validator.validateExpression(
                                recognizedText,
                                testItem.expectedExpression,
                                testItem.expectedAnswer
                            )

                            if (isCorrect) correctCount++

                            val result = TestResult(
                                imageFileName = testItem.imagePath,
                                expectedExpression = testItem.expectedExpression,
                                expectedAnswer = testItem.expectedAnswer.toString(),
                                recognizedText = recognizedText,
                                isCorrect = isCorrect
                            )
                            results.add(result)
                        }
                    }
                }

                val accuracy = (correctCount.toDouble() / testData.size * 100)
                tvStatus.text = "Tests completed! Accuracy: ${String.format("%.1f", accuracy)}% ($correctCount/${testData.size})"

                testResultsAdapter.updateResults(results)

            } catch (e: Exception) {
                tvStatus.text = "Error running tests: ${e.message}"
                Toast.makeText(this@TestRunnerActivity,
                    "Error: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                progressBar.visibility = android.view.View.GONE
                btnStartTests.isEnabled = true
            }
        }
    }

    private fun clearResults() {
        testResultsAdapter.updateResults(emptyList())
        tvStatus.text = "Ready to run tests"
    }
}