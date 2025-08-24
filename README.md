# OCR Math Expression Android App

## Project Setup Instructions

### 1. Project Structure
```
app/src/main/
├── java/com/ragnar/ocrimplementation/
│   ├── MainActivity.kt
│   └── test/
│       ├── TestRunnerActivity.kt
│       ├── OCRProcessor.kt
│       ├── TestDataLoader.kt
│       ├── MathExpressionValidator.kt
│       └── TestResultsAdapter.kt
├── res/
│   ├── layout/
│   │   ├── activity_main.xml
│   │   ├── activity_test_runner.xml
│   │   └── item_test_result.xml
│   └── values/
│       └── strings.xml
└── assets/
    └── math_datasets/
        ├── equations.xlsx
        ├── 1.png
        ├── 2.png
        └── ...
```

### 2. Dataset Setup

#### Create the Excel file (`equations.xlsx`)
The Excel file should have 2 columns:
- Column A: Expression (e.g., "3 + 4", "10 - 5")
- Column B: Answer (e.g., 7, 5)

Example content:
```
3 + 4    | 7
10 - 5   | 5
6 * 2    | 12
8 / 2    | 4
15 + 25  | 40
```

#### Image Files
- Name images as `1.png, 2.png, 3.png, ...`
- Each image corresponds to the row number in the Excel file
- Images should contain handwritten math expressions matching the Excel data

### 3. Required Permissions
The app automatically requests camera permissions. Ensure your device has:
- Camera access
- Storage access (for reading assets)

### 4. Dependencies
All required dependencies are included in `build.gradle.kts`:
- Google ML Kit Text Recognition
- Apache POI (for Excel reading)
- exp4j (for math expression evaluation)
- CameraX (for camera functionality)

### 5. How to Use

#### Main Activity
1. Launch the app
2. Grant camera permissions
3. Use "Capture Image" to test OCR on real-time camera feed
4. Use "Run Tests" to navigate to the test runner

#### Test Runner Activity
1. Click "Start Tests" to begin automated testing
2. The app will:
   - Load the dataset from assets
   - Process each image with ML Kit OCR
   - Compare results with expected values
   - Display accuracy metrics and detailed results
3. Use "Clear Results" to reset the test results

### 6. Testing Framework
The app includes comprehensive testing:
- `OCRMathExpressionTest.kt` - Unit tests for all components
- Dataset validation
- OCR processing verification
- Math expression evaluation testing

### 7. Key Features
- **Real-time OCR**: Capture and process handwritten math expressions
- **Batch Testing**: Automated testing against provided dataset
- **Accuracy Metrics**: Detailed results with per-image analysis
- **Expression Validation**: Smart matching of OCR results with expected values
- **Error Handling**: Robust error handling for various edge cases

### 8. Technical Details
- **Min SDK**: 26
- **Target SDK**: 36
- **ML Kit**: Google's on-device text recognition
- **Math Evaluation**: exp4j library for expression evaluation
- **File Format**: Excel (.xlsx) for dataset storage

### 9. Expected Performance
The OCR accuracy will depend on:
- Image quality
- Handwriting clarity
- Expression complexity
- Lighting conditions

### 10. Troubleshooting
- Ensure all images are properly named and placed in assets
- Check Excel file format and column structure
- Verify camera permissions are granted
- Test with clear, well-lit handwritten expressions for best results