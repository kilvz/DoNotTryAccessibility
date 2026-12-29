/*
 * This file is created by fankes on 2022/5/12.
 */
@file:Suppress("unused")

package io.github.nitsuya.donottryaccessibility.utils.factory

import android.app.Dialog
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.viewbinding.ViewBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.progressindicator.CircularProgressIndicator
import com.google.android.material.shape.MaterialShapeDrawable
import com.highcapable.yukihookapi.YukiHookAPI
import com.highcapable.yukihookapi.hook.factory.method
import com.highcapable.yukihookapi.hook.type.android.LayoutInflaterClass

/**
 * Creates a custom view dialog for [VB].
 * @param isDisableMaterial3 whether to disable the Material 3 dialog style - defaults to false
 * @param initiate dialog builder body
 */
@JvmName(name = "showDialog_Generics")
inline fun <reified VB : ViewBinding> Context.showDialog(isDisableMaterial3: Boolean = false, initiate: DialogBuilder<VB>.() -> Unit) =
    DialogBuilder<VB>(context = this, isDisableMaterial3, VB::class.java).apply(initiate).show()

/**
 * Creates a dialog.
 * @param initiate dialog builder body
 * @param isDisableMaterial3 whether to disable the Material 3 dialog style - defaults to false
 */
inline fun Context.showDialog(isDisableMaterial3: Boolean = false, initiate: DialogBuilder<*>.() -> Unit) =
    DialogBuilder<ViewBinding>(context = this, isDisableMaterial3).apply(initiate).show()

/**
 * Dialog builder.
 * @param context context instance
 * @param isDisableMaterial3 whether to disable the Material 3 dialog style - defaults to false
 * @param bindingClass [Class] instance of the [ViewBinding], or null
 */
class DialogBuilder<VB : ViewBinding>(
    val context: Context,
    private val isDisableMaterial3: Boolean = false,
    private val bindingClass: Class<*>? = null
) {

    /** Builder instance */
    private var instance: AlertDialog.Builder? = null

    /** Dialog cancel listener */
    private var onCancel: (() -> Unit)? = null

    /** Dialog instance */
    private var dialogInstance: Dialog? = null

    /** Custom layout view */
    private var customLayoutView: View? = null

    private val mainHandler = Handler(Looper.getMainLooper())

    /**
     * Gets the binding layout object for [DialogBuilder].
     * @return [VB]
     */
    val binding by lazy {
        bindingClass?.method {
            name = "inflate"
            param(LayoutInflaterClass)
        }?.get()?.invoke<VB>(LayoutInflater.from(context))?.apply {
            customLayoutView = root
        } ?: error("This dialog maybe not a custom view dialog")
    }

    init {
        if (YukiHookAPI.Status.isXposedEnvironment) error("This dialog is not allowed to created in Xposed environment")
        instance = MaterialAlertDialogBuilder(context).also { builder ->
            if (isDisableMaterial3)
                builder.background = (builder.background as? MaterialShapeDrawable)?.apply { setCornerSize(15.dpFloat(context)) }
        }
    }

    /** Makes the dialog non-cancelable */
    fun noCancelable() {
        instance?.setCancelable(false)
    }

    /** Sets the dialog title */
    var title
        get() = ""
        set(value) {
            instance?.setTitle(value)
        }

    /** Sets the dialog message */
    var msg
        get() = ""
        set(value) {
            instance?.setMessage(value)
        }

    /** Sets the message shown in the progress dialog */
    var progressContent
        get() = ""
        set(value) {
            if (customLayoutView == null)
                customLayoutView = LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER or Gravity.START
                    addView(CircularProgressIndicator(context).apply {
                        isIndeterminate = true
                        trackCornerRadius = 10.dp(context)
                    })
                    addView(View(context).apply { layoutParams = ViewGroup.LayoutParams(20.dp(context), 5) })
                    addView(TextView(context).apply {
                        tag = "progressContent"
                        text = value
                    })
                    setPadding(20.dp(context), 20.dp(context), 20.dp(context), 20.dp(context))
                }
            else customLayoutView?.findViewWithTag<TextView>("progressContent")?.text = value
        }

    /**
     * Sets the dialog positive button.
     * @param text button label
     * @param callback click handler
     */
    fun confirmButton(text: String = locale.confirm, callback: () -> Unit = {}) {
        instance?.setPositiveButton(text) { _, _ -> callback() }
    }

    /**
     * Sets the dialog negative button.
     * @param text button label
     * @param callback click handler
     */
    fun cancelButton(text: String = locale.cancel, callback: () -> Unit = {}) {
        instance?.setNegativeButton(text) { _, _ -> callback() }
    }

    /**
     * Sets the dialog neutral button.
     * @param text button label
     * @param callback click handler
     */
    fun neutralButton(text: String = locale.more, callback: () -> Unit = {}) {
        instance?.setNeutralButton(text) { _, _ -> callback() }
    }

    /**
     * Sets a callback invoked when the dialog is dismissed.
     * @param callback callback
     */
    fun onCancel(callback: () -> Unit) {
        onCancel = callback
    }

    /** Dismisses the dialog */
    fun cancel() = dialogInstance?.cancel()

    /** Shows the dialog */
    fun show() {
        /** If the custom view dialog has not accessed [binding] yet, access it once so the layout is created before showing */
        if (bindingClass != null) binding
        runCatching {
            instance?.create()?.apply {
                customLayoutView?.let { setView(it) }
                dialogInstance = this
                setOnCancelListener { onCancel?.invoke() }
            }?.show()
        }
    }
}