package com.jlj.kmp.inference.demo

import android.app.Application
import com.jlj.kmp.inference.OnDeviceInference
import com.jlj.kmp.inference.mnn.MnnProvider

/**
 * @CreateDate: 2026/11/27
 * @Author: SoFarNoBug
 * @Description: Demo 进程入口；显式 install MnnProvider（ADR 0010）。
 */
class DemoApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        OnDeviceInference.install(MnnProvider())
    }
}
