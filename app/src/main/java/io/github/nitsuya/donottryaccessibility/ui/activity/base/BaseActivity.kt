@file:Suppress("MemberVisibilityCanBePrivate")

package io.github.nitsuya.donottryaccessibility.ui.activity.base

import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.WindowCompat
import androidx.viewbinding.ViewBinding
import com.highcapable.yukihookapi.hook.factory.current
import com.highcapable.yukihookapi.hook.factory.method
import com.highcapable.yukihookapi.hook.type.android.LayoutInflaterClass
import io.github.nitsuya.donottryaccessibility.R
import io.github.nitsuya.donottryaccessibility.utils.factory.isNotSystemInDarkMode

abstract class BaseActivity<VB : ViewBinding> : AppCompatActivity() {

    /**
     * Get the binding layout object
     */
    lateinit var binding: VB

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = current().generic()?.argument()?.method {
            name = "inflate"
            param(LayoutInflaterClass)
        }?.get()?.invoke<VB>(layoutInflater) ?: error("binding failed")
        setContentView(binding.root)
        /** Hide the system title bar */
        supportActionBar?.hide()
        /** Initialize the edge-to-edge status bar */
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = isNotSystemInDarkMode
            isAppearanceLightNavigationBars = isNotSystemInDarkMode
        }
        ResourcesCompat.getColor(resources, R.color.colorThemeBackground, null).also {
            window?.statusBarColor = it
            window?.navigationBarColor = it
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) window?.navigationBarDividerColor = it
        }
        /** Load the subclass */
        onCreate()
    }

    /** Callback for [onCreate] */
    abstract fun onCreate()
}