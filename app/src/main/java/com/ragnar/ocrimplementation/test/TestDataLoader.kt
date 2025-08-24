package com.ragnar.ocrimplementation.test

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import org.apache.poi.ss.usermodel.WorkbookFactory
import java.io.IOException

data class TestDataItem(
    val imagePath: String,
    val expectedExpression: String,
    val expectedAnswer: Double
)

class TestDataLoader(private val context: Context) {

    suspend fun loadTestData(): List<TestDataItem> {
        return try {
            loadFromExcel()
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun loadFromExcel(): List<TestDataItem> {
        val testDataList = mutableListOf<TestDataItem>()

        try {
            val assetManager = context.assets
            val inputStream = assetManager.open("math_datasets/equations.xlsx")

            val workbook = WorkbookFactory.create(inputStream)
            val sheet = workbook.getSheetAt(0)

            // Skip header row (if exists)
            val startRow = if (sheet.getRow(0)?.getCell(0)?.stringCellValue?.contains("expression", true) == true) 1 else 0

            for (i in startRow until sheet.lastRowNum + 1) {
                val row = sheet.getRow(i) ?: continue

                try {
                    val expressionCell = row.getCell(0)
                    val answerCell = row.getCell(1)

                    if (expressionCell != null && answerCell != null) {
                        val expression = when (expressionCell.cellType) {
                            org.apache.poi.ss.usermodel.CellType.STRING -> expressionCell.stringCellValue
                            org.apache.poi.ss.usermodel.CellType.NUMERIC -> expressionCell.numericCellValue.toString()
                            else -> continue
                        }

                        val answer = when (answerCell.cellType) {
                            org.apache.poi.ss.usermodel.CellType.NUMERIC -> answerCell.numericCellValue
                            org.apache.poi.ss.usermodel.CellType.STRING -> {
                                try {
                                    answerCell.stringCellValue.toDouble()
                                } catch (e: NumberFormatException) {
                                    continue
                                }
                            }
                            else -> continue
                        }

                        val imagePath = "${i}.png" // Assuming images are named 1.png, 2.png, etc.

                        testDataList.add(
                            TestDataItem(
                                imagePath = imagePath,
                                expectedExpression = expression.trim(),
                                expectedAnswer = answer
                            )
                        )
                    }
                } catch (e: Exception) {
                    // Skip invalid rows
                    continue
                }
            }

            workbook.close()
            inputStream.close()

        } catch (e: IOException) {
            e.printStackTrace()
        }

        return testDataList
    }

    fun loadImageFromAssets(imagePath: String): Bitmap? {
        return try {
            val assetManager = context.assets
            val inputStream = assetManager.open("math_datasets/$imagePath")
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream.close()
            bitmap
        } catch (e: IOException) {
            e.printStackTrace()
            null
        }
    }

    // Alternative method to get available image files
    fun getAvailableImages(): List<String> {
        return try {
            val assetManager = context.assets
            val files = assetManager.list("math_datasets/") ?: arrayOf()
            files.filter { it.endsWith(".png", ignoreCase = true) }
        } catch (e: IOException) {
            emptyList()
        }
    }
}