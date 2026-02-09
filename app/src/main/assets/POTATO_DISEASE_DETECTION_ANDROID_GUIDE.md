# Potato Disease Detection Model - Android Deployment Guide

## Overview
This guide explains how to deploy the EfficientNetB3-based potato disease detection model on Android devices. The model was trained to detect various potato diseases using the PlantVillage dataset and has been converted to TensorFlow Lite format for mobile deployment.

## Model Information
- **Architecture**: EfficientNetB3
- **Dataset**: PlantVillage potato disease images
- **Input Format**: RGB images of size 224x224 pixels
- **Output**: Classification probabilities for different potato diseases
- **Model Format**: TensorFlow Lite (.tflite)

## Prerequisites

### Development Environment
- Android Studio Arctic Fox or later
- Android SDK API level 21 or higher
- Kotlin or Java programming knowledge
- TensorFlow Lite Android library

### Dependencies
Add the following dependency to your app's `build.gradle` file:

```gradle
implementation 'org.tensorflow:tensorflow-lite:2.13.0'
implementation 'org.tensorflow:tensorflow-lite-support:0.4.4'
implementation 'org.tensorflow:tensorflow-lite-metadata:0.4.4'
```

## Model Conversion Process

The model was converted from Keras (.keras) format to TensorFlow Lite (.tflite) format using the following process:

1. The original model (`best_model.keras`) was loaded using Keras/TensorFlow
2. A TensorFlow Lite converter was used to convert the model
3. The converted model was saved as `best_model.tflite`

The conversion script (`convert_h5_to_tflite.py`) handles this process automatically:

```python
import tensorflow as tf
from tensorflow import keras

# Load the Keras model
model = keras.models.load_model('best_model.keras')

# Convert the model to TensorFlow Lite format
converter = tf.lite.TFLiteConverter.from_keras_model(model)
tflite_model = converter.convert()

# Save the TFLite model
with open('best_model.tflite', 'wb') as f:
    f.write(tflite_model)
```

## Android Integration

### 1. Add Model to Project
Place the `best_model.tflite` file in your app's `assets` folder:
```
app/src/main/assets/best_model.tflite
```

### 2. Create Image Preprocessing Utility
Create a utility class to preprocess input images:

```kotlin
import org.tensorflow.lite.support.image.ImageProcessor
import org.tensorflow.lite.support.image.TensorImage
import org.tensorflow.lite.support.image.ops.ResizeOp
import org.tensorflow.lite.support.tensorbuffer.TensorBuffer

class ImagePreprocessor {
    fun preprocessImage(bitmap: Bitmap): TensorImage {
        // Resize the bitmap to 224x224 (model input size)
        val resizedBitmap = Bitmap.createScaledBitmap(bitmap, 224, 224, true)
        
        // Create TensorImage from bitmap
        val tensorImage = TensorImage.fromBitmap(resizedBitmap)
        
        // Create image processor
        val imageProcessor = ImageProcessor.Builder()
            .add(ResizeOp(224, 224, ResizeOp.ResizeMethod.BILINEAR))
            .build()
        
        // Process the image
        return imageProcessor.process(tensorImage)
    }
}
```

### 3. Create Model Inference Class
Create a class to handle model inference:

```kotlin
import android.content.res.AssetFileDescriptor
import android.content.res.AssetManager
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.support.common.FileUtil
import org.tensorflow.lite.support.tensorbuffer.TensorBuffer
import java.io.FileInputStream
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel

class PotatoDiseaseClassifier(private val assetManager: AssetManager) {
    private var interpreter: Interpreter? = null
    
    init {
        loadModel()
    }
    
    private fun loadModel() {
        try {
            val modelBuffer = loadModelFile("best_model.tflite")
            interpreter = Interpreter(modelBuffer)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    private fun loadModelFile(modelPath: String): MappedByteBuffer {
        val fileDescriptor: AssetFileDescriptor = assetManager.openFd(modelPath)
        val inputStream = FileInputStream(fileDescriptor.fileDescriptor)
        val fileChannel: FileChannel = inputStream.channel
        val startOffset = fileDescriptor.startOffset
        val declaredLength = fileDescriptor.declaredLength
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength)
    }
    
    fun classifyImage(inputBuffer: TensorBuffer): FloatArray? {
        val outputBuffer = TensorBuffer.createFixedSize(intArrayOf(1,getNumOutputClasses()))
        interpreter?.run(inputBuffer.buffer, outputBuffer.buffer.rewind())
        return outputBuffer.floatArray
    }
    
    private fun getNumOutputClasses(): Int {
        // This depends on your model's output shape
        // For PlantVillage potato disease classification, typically 4 classes:
        // Healthy, Early Blight, Late Blight, and other diseases
        return 4 // Adjust based on your model's output
    }
    
    fun close() {
        interpreter?.close()
        interpreter = null
    }
}
```

### 4. Implement MainActivity
Here's an example of how to use the classifier in your activity:

```kotlin
import android.graphics.Bitmap
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import org.tensorflow.lite.support.tensorbuffer.TensorBuffer

class MainActivity : AppCompatActivity() {
    private lateinit var classifier: PotatoDiseaseClassifier
    private lateinit var preprocessor: ImagePreprocessor
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        classifier = PotatoDiseaseClassifier(assets)
        preprocessor = ImagePreprocessor()
        
        // Example of how to classify an image
        // imageView is an ImageView containing the potato leaf image
        val bitmap = imageView.drawable.toBitmap()
        classifyPotatoDisease(bitmap)
    }
    
    private fun classifyPotatoDisease(bitmap: Bitmap) {
        // Preprocess the image
        val tensorImage = preprocessor.preprocessImage(bitmap)
        
        // Perform classification
        val result = classifier.classifyImage(tensorImage.tensorBuffer)
        
        // Process the results
        if (result != null) {
            val diseaseIndex = result.indexOf(result.maxOrNull())
            val confidence = result.maxOrNull() ?: 0f
            
            // Map index to disease name
            val diseaseName = mapIndexToDisease(diseaseIndex)
            
            // Display results
            displayResults(diseaseName, confidence)
        }
    }
    
    private fun mapIndexToDisease(index: Int): String {
        val diseases = arrayOf(
            "Healthy",
            "Early Blight", 
            "Late Blight",
            "Other Disease"
        )
        return if (index < diseases.size) diseases[index] else "Unknown"
    }
    
    private fun displayResults(diseaseName: String, confidence: Float) {
        // Update UI with results
        resultTextView.text = "Disease: $diseaseName\nConfidence: ${confidence * 100}%"
    }
    
    override fun onDestroy() {
        super.onDestroy()
        classifier.close()
    }
}
```

## Model Input/Output Specifications

### Input Requirements
- **Shape**: [1, 224, 224, 3] (batch_size, height, width, channels)
- **Data Type**: Float32
- **Value Range**: [0, 1] or normalized with ImageNet statistics
- **Format**: RGB image

### Output Interpretation
- **Shape**: [1, N] where N is the number of disease classes
- **Data Type**: Float32
- **Values**: Probabilities for each disease class (should sum to ~1.0)

## Performance Optimization Tips

### 1. Quantization
For better performance on mobile devices, consider using quantized models:
- Quantized models are smaller and faster
- May have slightly reduced accuracy
- Consider using float16 or int8 quantization

### 2. Threading
Run inference on a background thread to prevent UI blocking:

```kotlin
ExecutorService executor = Executors.newSingleThreadExecutor();
executor.execute(() -> {
    // Run model inference here
    float[] results = classifier.classifyImage(inputBuffer);
    // Handle results on main thread
    runOnUiThread(() -> displayResults(results));
});
```

### 3. GPU Acceleration
Enable GPU acceleration for compatible devices:

```kotlin
val options = Interpreter.Options().setUseNNAPI(true)
// or for GPU delegate
val gpuDelegate = GpuDelegate()
val options = Interpreter.Options().addDelegate(gpuDelegate)
val interpreter = Interpreter(modelBuffer, options)
```

## Common Diseases Detected

Based on the PlantVillage dataset, the model typically detects:
1. **Healthy** - Normal, disease-free leaves
2. **Early Blight** - Caused by Alternaria solani
3. **Late Blight** - Caused by Phytophthora infestans
4. **Other diseases** - Various other potato leaf conditions

## Troubleshooting

### Model Loading Issues
- Ensure the `.tflite` file is in the `assets` folder
- Check that the model file isn't corrupted
- Verify the TensorFlow Lite version compatibility

### Poor Classification Results
- Ensure input images are properly preprocessed (224x224 RGB)
- Check that pixel values are normalized correctly
- Verify the model was trained on similar images

### Performance Issues
- Use quantized models for better performance
- Run inference on background threads
- Consider using GPU delegates for acceleration

## Additional Resources

- [TensorFlow Lite Android Guide](https://www.tensorflow.org/lite/guide/android)
- [TensorFlow Lite Android API Reference](https://www.tensorflow.org/lite/api_docs/java/org/tensorflow/lite/package-summary)
- [PlantVillage Dataset Information](https://github.com/spMohanty/PlantVillage-Dataset)

## Model Accuracy and Limitations

### Expected Performance
- The EfficientNetB3 model typically achieves high accuracy (>95%) on the PlantVillage dataset
- Real-world performance may vary based on image quality and lighting conditions

### Limitations
- Model performance depends on image quality and similarity to training data
- Works best with clear, well-lit images of potato leaves
- May struggle with images containing multiple plants or severe occlusion
- Environmental factors (lighting, angle, distance) can affect accuracy

## Updating the Model

To update the model with a newer version:
1. Replace the `best_model.tflite` file in the assets folder
2. Update the `getNumOutputClasses()` method if the number of classes changed
3. Adjust the `mapIndexToDisease()` mapping if class labels changed
4. Test thoroughly to ensure compatibility

This guide provides a complete workflow for deploying the potato disease detection model on Android devices, from model conversion to integration and optimization.