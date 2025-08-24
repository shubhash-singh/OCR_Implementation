package com.ragnar.ocrimplementation.test

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.ragnar.ocrimplementation.R

data class TestResult(
    val imageFileName: String,
    val expectedExpression: String,
    val expectedAnswer: String,
    val recognizedText: String,
    val isCorrect: Boolean
)

class TestResultsAdapter : RecyclerView.Adapter<TestResultsAdapter.TestResultViewHolder>() {

    private var results = listOf<TestResult>()

    fun updateResults(newResults: List<TestResult>) {
        results = newResults
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TestResultViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_test_result, parent, false)
        return TestResultViewHolder(view)
    }

    override fun onBindViewHolder(holder: TestResultViewHolder, position: Int) {
        holder.bind(results[position])
    }

    override fun getItemCount() = results.size

    class TestResultViewHolder(
        itemView: View
    ) : RecyclerView.ViewHolder(itemView) {

        private val tvImageName: TextView = itemView.findViewById(R.id.tvImageName)
        private val tvExpected: TextView = itemView.findViewById(R.id.tvExpected)
        private val tvRecognized: TextView = itemView.findViewById(R.id.tvRecognized)
        private val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)

        fun bind(result: TestResult) {
            tvImageName.text = result.imageFileName
            tvExpected.text = "Expected: ${result.expectedExpression} = ${result.expectedAnswer}"
            tvRecognized.text = "Recognized: ${result.recognizedText}"
            tvStatus.text = if (result.isCorrect) "✓ CORRECT" else "✗ INCORRECT"
            tvStatus.setTextColor(
                if (result.isCorrect)
                    android.graphics.Color.GREEN
                else
                    android.graphics.Color.RED
            )

            // Set background color based on result
            itemView.setBackgroundColor(
                if (result.isCorrect)
                    android.graphics.Color.parseColor("#E8F5E8")
                else
                    android.graphics.Color.parseColor("#FFF0F0")
            )
        }
    }
}