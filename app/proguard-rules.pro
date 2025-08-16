# Keep only absolutely essential ML Kit classes
-keep class com.google.mlkit.vision.text.Text { *; }
-keep class com.google.mlkit.vision.text.TextRecognition { *; }
-keep class com.google.mlkit.vision.text.TextRecognizer { *; }
-keep class com.google.mlkit.vision.text.latin.TextRecognizerOptions { *; }
-keep class com.google.mlkit.vision.common.InputImage { *; }

# Keep essential GMS classes
-keep class com.google.android.gms.tasks.Task { *; }
-keep class com.google.android.gms.tasks.OnSuccessListener { *; }
-keep class com.google.android.gms.tasks.OnFailureListener { *; }

# Keep our app classes minimal
-keep class com.ragnar.ocrimplementation.MainActivity {
    <init>(...);
    public void onCreate(android.os.Bundle);
}

# Remove everything else aggressively
-dontwarn **
-ignorewarnings

# Additional size optimizations
-assumenosideeffects class java.lang.String {
    public java.lang.String(byte[]);
    public java.lang.String(byte[], int);
    public java.lang.String(byte[], int, int);
}

-assumenosideeffects class java.lang.StringBuilder {
    public java.lang.StringBuilder();
    public java.lang.StringBuilder(int);
    public java.lang.StringBuilder(java.lang.String);
}

# Remove reflection
-assumenosideeffects class java.lang.Class {
    public java.lang.reflect.Method[] getMethods();
    public java.lang.reflect.Method[] getDeclaredMethods();
}