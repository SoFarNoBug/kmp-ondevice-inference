package com.jlj.kmp.inference.demo

import android.content.Context
import java.io.File

/**
 * @CreateDate: 2026/11/27
 * @Author: SoFarNoBug
 * @Description: 将 assets/mnn-model 解压到 filesDir，供 ModelRef 使用真实路径。
 */
class ModelAssetUnpacker(
    private val _context: Context,
) {
    fun ensureExtracted(): String {
        val outDir = File(_context.filesDir, MODEL_DIR)
        outDir.mkdirs()
        val weightOut = File(outDir, WEIGHT_NAME)
        val configOut = File(outDir, CONFIG_NAME)
        val marker = File(outDir, MARKER_NAME)
        val ready =
            marker.isFile &&
                configOut.isFile &&
                weightOut.isFile &&
                weightOut.length() >= MIN_WEIGHT_BYTES
        if (!ready) {
            ASSET_FILES.forEach { name ->
                copyAsset(name, File(outDir, name))
            }
            marker.writeText(weightOut.length().toString())
        }
        require(configOut.isFile) { "Missing extracted config: ${configOut.absolutePath}" }
        return configOut.absolutePath
    }

    private fun copyAsset(name: String, dst: File) {
        _context.assets.open("$ASSET_DIR/$name").use { input ->
            dst.outputStream().use { output -> input.copyTo(output) }
        }
    }

    companion object {
        private const val ASSET_DIR = "mnn-model"
        private const val MODEL_DIR = "mnn-model"
        private const val CONFIG_NAME = "config.json"
        private const val WEIGHT_NAME = "llm.mnn.weight"
        private const val MARKER_NAME = ".ready"
        /** Pocket-0.3B weight ~171MB；低于此视为未解压完整。 */
        private const val MIN_WEIGHT_BYTES = 100L * 1024L * 1024L
        private val ASSET_FILES = listOf(
            "config.json",
            "llm.mnn",
            "llm.mnn.weight",
            "tokenizer.mtok",
            "llm_config.json",
        )
    }
}
