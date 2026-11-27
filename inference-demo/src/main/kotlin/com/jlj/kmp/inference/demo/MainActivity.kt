package com.jlj.kmp.inference.demo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.jlj.kmp.inference.demo.ui.DemoScreen

/**
 * @CreateDate: 2026/11/27
 * @Author: SoFarNoBug
 * @Description: Compose 宿主 Activity；edge-to-edge + 聊天页。
 */
class MainActivity : ComponentActivity() {
    private val _viewModel: DemoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    DemoScreen(viewModel = _viewModel)
                }
            }
        }
    }
}
