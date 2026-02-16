package com.example.plantix.ml

import android.content.Context
import android.content.res.AssetFileDescriptor
import android.graphics.Bitmap
import com.example.plantix.utils.LocalLogger
import com.example.plantix.utils.Result
import org.tensorflow.lite.DataType
import org.tensorflow.lite.Interpreter
import java.io.BufferedReader
import java.io.FileInputStream
import java.io.InputStreamReader
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel

class DiseaseClassifier(
    private val context: Context,
    private val labelPath: String = "labels.txt",
    private val threshold: Float = 0.5f,
    private val minAgreementRatio: Float = 0.6f,
    private val minAvgConfidence: Float = 0.6f
) {
    private val logTag = "DiseaseClassifier"
    private var labels: List<String> = emptyList()
    private var resolvedLabelPath: String = labelPath
    private var modelVersion: String? = null

    fun classify(bitmap: Bitmap): Result<List<Prediction>> {
        val labels = ensureLabels()
        if (labels.isEmpty()) {
            return Result.Error(Exception("No labels"), "No labels found for disease detection.")
        }

        ensureModelVersion()
        val models = listDiseaseModels()
        if (models.isEmpty()) {
            return Result.Error(Exception("No models"), "No disease models found in assets.")
        }

        val options = Interpreter.Options().apply { setNumThreads(4) }
        val aggregate = FloatArray(labels.size)
        val voteCounts = IntArray(labels.size)
        var usedModels = 0

        for (modelPath in models) {
            try {
                val modelFile = loadModelFile(context, modelPath)
                val interpreter = Interpreter(modelFile, options)
                val runtime = buildRuntime(interpreter)

                if (runtime.outputClasses != labels.size || runtime.inputHeight <= 0 || runtime.inputWidth <= 0) {
                    LocalLogger.w(
                        logTag,
                        "Skipping $modelPath: output classes ${runtime.outputClasses} " +
                            "!= labels ${labels.size}"
                    )
                    interpreter.close()
                    continue
                }

                val output = runInferenceForModel(interpreter, bitmap, runtime)
                var bestIndex = 0
                var bestScore = output.firstOrNull() ?: 0f
                for (i in output.indices) {
                    val score = output[i]
                    aggregate[i] += score
                    if (score > bestScore) {
                        bestScore = score
                        bestIndex = i
                    }
                }
                voteCounts[bestIndex] += 1
                usedModels += 1
                interpreter.close()
            } catch (e: Exception) {
                LocalLogger.e(logTag, "Failed to run model $modelPath", e)
            }
        }

        if (usedModels == 0) {
            return Result.Error(Exception("No valid models"), "No valid disease models could be run.")
        }

        LocalLogger.i(
            logTag,
            "Validation passed: usedModels=$usedModels version=${modelVersion ?: "unknown"}"
        )

        val averaged = aggregate.map { it / usedModels }
        val winner = selectWinner(voteCounts, averaged)
        val voteShare = voteCounts[winner].toFloat() / usedModels.toFloat()
        val avgConfidence = averaged[winner]

        if (voteShare < minAgreementRatio || avgConfidence < minAvgConfidence) {
            LocalLogger.w(
                logTag,
                "No approved result: voteShare=$voteShare avgConfidence=$avgConfidence"
            )
            return Result.Success(emptyList())
        }

        val predictions = ArrayList<Prediction>()
        for (i in averaged.indices) {
            if (i < labels.size) {
                predictions.add(Prediction(labels[i], averaged[i]))
            }
        }

        val sortedPredictions = predictions
            .sortedByDescending { it.confidence }
            .filter { it.confidence >= threshold }

        return if (sortedPredictions.isEmpty()) {
            Result.Success(emptyList())
        } else {
            Result.Success(sortedPredictions)
        }
    }

    fun close() {
        // No persistent interpreter in ensemble mode.
    }

    private fun ensureLabels(): List<String> {
        if (labels.isNotEmpty()) return labels
        return try {
            resolvedLabelPath = resolveLabelPath()
            labels = loadLabels(context, resolvedLabelPath)
            labels
        } catch (e: Exception) {
            LocalLogger.e(logTag, "Failed to load labels", e)
            emptyList()
        }
    }

    private fun ensureModelVersion() {
        if (modelVersion != null) return
        modelVersion = try {
            val text = context.assets.open("model_version.txt").bufferedReader().use { it.readText() }
            text.trim().ifBlank { null }
        } catch (e: Exception) {
            null
        }
        if (modelVersion == null) {
            LocalLogger.w(logTag, "Model version tag missing (model_version.txt)")
        }
    }

    private fun listDiseaseModels(): List<String> {
        return try {
            val assets = context.assets.list("")?.toList().orEmpty()
            assets
                .filter { it.endsWith(".tflite", ignoreCase = true) }
                .filterNot { it.equals("leaf_gate_model.tflite", ignoreCase = true) }
                .filterNot { it.equals("potato_model.tflite", ignoreCase = true) }
                .sorted()
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun buildRuntime(interpreter: Interpreter): ModelRuntime {
        val inputTensor = interpreter.getInputTensor(0)
        val inputShape = inputTensor.shape()
        val inputHeight = if (inputShape.size == 4) inputShape[1] else 256
        val inputWidth = if (inputShape.size == 4) inputShape[2] else 256
        val inputChannels = if (inputShape.size == 4) inputShape[3] else 3
        val inputDataType = inputTensor.dataType()

        val outputTensor = interpreter.getOutputTensor(0)
        val outputShape = outputTensor.shape()
        val outputClasses = if (outputShape.size == 2) outputShape[1] else 0

        LocalLogger.d(
            logTag,
            "Model runtime: input=${inputWidth}x${inputHeight}x$inputChannels " +
                "type=$inputDataType output=$outputClasses"
        )

        return ModelRuntime(
            inputWidth = inputWidth,
            inputHeight = inputHeight,
            inputChannels = inputChannels,
            inputDataType = inputDataType,
            outputClasses = outputClasses
        )
    }

    private fun runInferenceForModel(
        interpreter: Interpreter,
        bitmap: Bitmap,
        runtime: ModelRuntime
    ): FloatArray {
        val resizedBitmap = Bitmap.createScaledBitmap(
            bitmap,
            runtime.inputWidth,
            runtime.inputHeight,
            true
        )

        return if (runtime.inputDataType == DataType.FLOAT32) {
            val output01 = runInference(interpreter, resizedBitmap, runtime, FloatPreprocessMode.SCALE_0_1)
            val output0255 = runInference(interpreter, resizedBitmap, runtime, FloatPreprocessMode.SCALE_0_255)

            val max01 = output01.maxOrNull() ?: 0f
            val max0255 = output0255.maxOrNull() ?: 0f

            if (max0255 > max01) {
                LocalLogger.d(logTag, "Preprocess picked: 0..255 (max=$max0255)")
                output0255
            } else {
                LocalLogger.d(logTag, "Preprocess picked: 0..1 (max=$max01)")
                output01
            }
        } else {
            runInference(interpreter, resizedBitmap, runtime, FloatPreprocessMode.SCALE_0_1)
        }
    }

    private fun runInference(
        interpreter: Interpreter,
        bitmap: Bitmap,
        runtime: ModelRuntime,
        mode: FloatPreprocessMode
    ): FloatArray {
        val inputBuffer = convertBitmapToByteBuffer(bitmap, runtime, mode)
        val outputArray = Array(1) { FloatArray(runtime.outputClasses) }
        interpreter.run(inputBuffer, outputArray)
        return outputArray[0]
    }

    private fun convertBitmapToByteBuffer(
        bitmap: Bitmap,
        runtime: ModelRuntime,
        mode: FloatPreprocessMode
    ): ByteBuffer {
        val bytesPerChannel = if (runtime.inputDataType == DataType.UINT8) 1 else 4
        val bufferSize = runtime.inputWidth * runtime.inputHeight * runtime.inputChannels * bytesPerChannel
        val byteBuffer = ByteBuffer.allocateDirect(bufferSize)
        byteBuffer.order(ByteOrder.nativeOrder())

        val intValues = IntArray(runtime.inputWidth * runtime.inputHeight)
        bitmap.getPixels(intValues, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)

        var pixel = 0
        for (i in 0 until runtime.inputHeight) {
            for (j in 0 until runtime.inputWidth) {
                val value = intValues[pixel++]
                val r = (value shr 16) and 0xFF
                val g = (value shr 8) and 0xFF
                val b = value and 0xFF

                if (runtime.inputDataType == DataType.UINT8) {
                    writeChannelsUInt8(byteBuffer, runtime.inputChannels, r, g, b)
                } else {
                    writeChannelsFloat(byteBuffer, runtime.inputChannels, r, g, b, mode)
                }
            }
        }

        byteBuffer.rewind()
        return byteBuffer
    }

    private fun writeChannelsUInt8(
        buffer: ByteBuffer,
        channels: Int,
        r: Int,
        g: Int,
        b: Int
    ) {
        for (c in 0 until channels) {
            val value = when (c) {
                0 -> r
                1 -> g
                2 -> b
                3 -> 255
                else -> 0
            }
            buffer.put(value.toByte())
        }
    }

    private fun writeChannelsFloat(
        buffer: ByteBuffer,
        channels: Int,
        r: Int,
        g: Int,
        b: Int,
        mode: FloatPreprocessMode
    ) {
        fun scale(value: Int): Float {
            return if (mode == FloatPreprocessMode.SCALE_0_1) {
                value / 255.0f
            } else {
                value.toFloat()
            }
        }

        val rScaled = scale(r)
        val gScaled = scale(g)
        val bScaled = scale(b)
        val gray = (0.2989f * rScaled + 0.5870f * gScaled + 0.1140f * bScaled)

        for (c in 0 until channels) {
            val value = when (c) {
                0 -> if (channels == 1) gray else rScaled
                1 -> if (channels == 1) gray else gScaled
                2 -> if (channels == 1) gray else bScaled
                3 -> if (channels == 1) gray else 1.0f
                else -> 0.0f
            }
            buffer.putFloat(value)
        }
    }

    private fun loadModelFile(context: Context, modelPath: String): ByteBuffer {
        return try {
            val fileDescriptor: AssetFileDescriptor = context.assets.openFd(modelPath)
            val inputStream = FileInputStream(fileDescriptor.fileDescriptor)
            val fileChannel: FileChannel = inputStream.channel
            val startOffset: Long = fileDescriptor.startOffset
            val declaredLength: Long = fileDescriptor.declaredLength
            fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength)
        } catch (e: Exception) {
            val bytes = context.assets.open(modelPath).use { it.readBytes() }
            val buffer = ByteBuffer.allocateDirect(bytes.size)
            buffer.order(ByteOrder.nativeOrder())
            buffer.put(bytes)
            buffer.rewind()
            buffer
        }
    }

    private fun loadLabels(context: Context, labelPath: String): List<String> {
        val labels = ArrayList<String>()
        val reader = BufferedReader(InputStreamReader(context.assets.open(labelPath)))
        var line: String? = reader.readLine()
        while (line != null) {
            if (line.isNotEmpty()) {
                labels.add(line)
            }
            line = reader.readLine()
        }
        reader.close()
        return labels
    }

    private fun resolveLabelPath(): String {
        return try {
            val assets = context.assets.list("")?.toList().orEmpty()
            val candidate = assets.firstOrNull { it == labelPath }
            if (candidate != null) {
                candidate
            } else {
                assets.firstOrNull { it.endsWith(".txt", ignoreCase = true) && "label" in it.lowercase() }
                    ?: labelPath
            }
        } catch (e: Exception) {
            labelPath
        }
    }

    private fun selectWinner(voteCounts: IntArray, averaged: List<Float>): Int {
        var bestIndex = 0
        var bestVotes = voteCounts.firstOrNull() ?: 0
        for (i in voteCounts.indices) {
            val votes = voteCounts[i]
            if (votes > bestVotes) {
                bestVotes = votes
                bestIndex = i
            } else if (votes == bestVotes) {
                if (averaged[i] > averaged[bestIndex]) {
                    bestIndex = i
                }
            }
        }
        return bestIndex
    }
}

private data class ModelRuntime(
    val inputWidth: Int,
    val inputHeight: Int,
    val inputChannels: Int,
    val inputDataType: DataType,
    val outputClasses: Int
)

private enum class FloatPreprocessMode {
    SCALE_0_1,
    SCALE_0_255
}
