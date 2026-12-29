@file:Suppress("unused")

package io.github.nitsuya.donottryaccessibility.utils.factory

import android.app.Activity
import android.app.Service
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.PackageManager.PackageInfoFlags
import android.content.res.Configuration
import android.content.res.Resources
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.core.content.pm.PackageInfoCompat
import androidx.core.content.res.ResourcesCompat
import com.google.android.material.snackbar.Snackbar
import com.highcapable.yukihookapi.hook.factory.field
import com.highcapable.yukihookapi.hook.factory.method
import com.highcapable.yukihookapi.hook.log.YLog
import com.highcapable.yukihookapi.hook.type.android.ApplicationInfoClass
import com.highcapable.yukihookapi.hook.type.android.ContextClass
import com.highcapable.yukihookapi.hook.type.android.IntentClass
import com.highcapable.yukihookapi.hook.type.android.UserHandleClass
import io.github.nitsuya.donottryaccessibility.BuildConfig
import io.github.nitsuya.donottryaccessibility.R
import java.io.Serializable
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Whether the current system locale is Simplified Chinese.
 * @return [Boolean]
 */
val isSystemLanguageSimplifiedChinese
    get(): Boolean {
        val locale = Locale.getDefault()
        return locale.language == "zh" && locale.country == "CN"
    }

/**
 * Whether system dark mode is enabled.
 * @return [Boolean] true if enabled
 */
val Context.isSystemInDarkMode get() = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

/**
 * Whether system dark mode is disabled.
 * @return [Boolean] true if disabled
 */
inline val Context.isNotSystemInDarkMode get() = !isSystemInDarkMode

/**
 * Converts dp to px as [Int].
 * @param context context used to resolve display metrics
 * @return [Int]
 */
fun Number.dp(context: Context) = dpFloat(context).toInt()

/**
 * Converts dp to px as [Float].
 * @param context context used to resolve display metrics
 * @return [Float]
 */
fun Number.dpFloat(context: Context) = toFloat() * context.resources.displayMetrics.density

/**
 * Gets a [Drawable].
 * @param resId drawable resource ID
 * @return [Drawable]
 */
fun Resources.drawableOf(@DrawableRes resId: Int) = ResourcesCompat.getDrawable(this, resId, null) ?: error("Invalid resources")

/**
 * Gets a color.
 * @param resId color resource ID
 * @return [Int]
 */
fun Resources.colorOf(@ColorRes resId: Int) = ResourcesCompat.getColor(this, resId, null)

/**
 * Gets package info (with API compatibility).
 * @param packageName app package name
 * @param flag [PackageInfoFlags]
 * @return [PackageInfo] or null
 */
private fun Context.getPackageInfoCompat(packageName: String, flag: Number = 0) = runCatching {
    @Suppress("DEPRECATION", "KotlinRedundantDiagnosticSuppress")
    if (Build.VERSION.SDK_INT >= 33)
        packageManager?.getPackageInfo(packageName, PackageInfoFlags.of(flag.toLong()))
    else packageManager?.getPackageInfo(packageName, flag.toInt())
}.getOrNull()

/**
 * Gets the app version code (compatible with [PackageInfo.getLongVersionCode]).
 * @return [Long]
 */
private val PackageInfo.versionCodeCompat get() = PackageInfoCompat.getLongVersionCode(this)

/**
 * Gets all installed packages on the system.
 * @return [List]<[PackageInfo]>
 */
fun Context.listOfPackages() = runCatching {
    @Suppress("DEPRECATION", "KotlinRedundantDiagnosticSuppress")
    if (Build.VERSION.SDK_INT >= 33)
        packageManager?.getInstalledPackages(PackageInfoFlags.of(PackageManager.GET_CONFIGURATIONS.toLong()))
    else packageManager?.getInstalledPackages(PackageManager.GET_CONFIGURATIONS)
}.getOrNull() ?: emptyList()

/**
 * Gets the app label.
 * @param packageName app package name - defaults to the current app
 * @return [String] empty string if unavailable
 */
fun Context.appNameOf(packageName: String = getPackageName()) =
    getPackageInfoCompat(packageName)?.applicationInfo?.loadLabel(packageManager)?.toString() ?: ""

/**
 * Gets the app version name and version code.
 * @param packageName app package name - defaults to the current app
 * @return [String] empty string if unavailable
 */
fun Context.appVersionBrandOf(packageName: String = getPackageName()) =
    if (appVersionNameOf(packageName).isNotBlank()) "${appVersionNameOf(packageName)}(${appVersionCodeOf(packageName)})" else ""

/**
 * Gets the app version name.
 * @param packageName app package name - defaults to the current app
 * @return [String] empty string if unavailable
 */
fun Context.appVersionNameOf(packageName: String = getPackageName()) = getPackageInfoCompat(packageName)?.versionName ?: ""

/**
 * Gets the app version code.
 * @param packageName app package name - defaults to the current app
 * @return [Long] -1 if unavailable
 */
fun Context.appVersionCodeOf(packageName: String = getPackageName()) = getPackageInfoCompat(packageName)?.versionCodeCompat ?: -1L

/**
 * Gets the app target SDK version.
 * @param packageName app package name - defaults to the current app
 * @return [Int] -1 if unavailable
 */
fun Context.appTargetSdkOf(packageName: String = getPackageName()) = getPackageInfoCompat(packageName)?.applicationInfo?.targetSdkVersion ?: -1

/**
 * Gets the app minimum SDK version.
 * @param packageName app package name - defaults to the current app
 * @return [Int] -1 if unavailable
 */
fun Context.appMinSdkOf(packageName: String = getPackageName()) = getPackageInfoCompat(packageName)?.applicationInfo?.minSdkVersion ?: -1

/**
 * Gets the app CPU ABI name.
 * @param packageName app package name - defaults to the current app
 * @return [String] empty string if unavailable
 */
fun Context.appCpuAbiOf(packageName: String = getPackageName()) = runCatching {
    ApplicationInfoClass.field { name = "primaryCpuAbi" }.get(getPackageInfoCompat(packageName)?.applicationInfo).string()
}.getOrNull() ?: ""

/**
 * Gets the app icon.
 * @param packageName app package name - defaults to the current app
 * @return [Drawable] [R.drawable.ic_android] if unavailable
 */
fun Context.appIconOf(packageName: String = getPackageName()) =
    getPackageInfoCompat(packageName)?.applicationInfo?.loadIcon(packageManager) ?: resources.drawableOf(R.drawable.ic_android)

/**
 * Gets a [Serializable] extra (with API compatibility).
 * @param key extra key
 * @return [T] or null
 */
inline fun <reified T : Serializable> Intent.getSerializableExtraCompat(key: String): T? {
    @Suppress("DEPRECATION")
    return if (Build.VERSION.SDK_INT >= 33)
        getSerializableExtra(key, T::class.java)
    else getSerializableExtra(key) as? T?
}

/**
 * Converts a [List]<[T]> to an [ArrayList]<[T]>.
 * @return [ArrayList]<[T]>
 */
fun <T> List<T>.toArrayList() = toMutableList() as ArrayList<T>

/**
 * Formats the elapsed time since this timestamp in a friendly form.
 * @param now just now
 * @param second seconds ago
 * @param minute minutes ago
 * @param hour hours ago
 * @param day days ago
 * @param month months ago
 * @param year years ago
 * @return [String] friendly elapsed time
 */
fun Long.difference(now: String, second: String, minute: String, hour: String, day: String, month: String, year: String) =
    ((System.currentTimeMillis() - this) / 1000).toInt().let { diff ->
        when (diff) {
            in 0..10 -> now
            in 11..20 -> "10 $second"
            in 21..30 -> "20 $second"
            in 31..40 -> "30 $second"
            in 41..50 -> "40 $second"
            in 51..59 -> "50 $second"
            in 60..3599 -> "${(diff / 60).coerceAtLeast(1)} $minute"
            in 3600..86399 -> "${diff / 3600} $hour"
            in 86400..2591999 -> "${diff / 86400} $day"
            in 2592000..31103999 -> "${diff / 2592000} $month"
            else -> "${diff / 31104000} $year"
        }
    }

/**
 * Rounds to a fixed number of decimal places.
 * @param count number of decimal places - defaults to 2, supports up to 7
 * @return [String] formatted number, or the original value as a string if formatting fails
 */
fun Number.decimal(count: Int = 2) = runCatching {
    DecimalFormat(
        when (count) {
            0 -> "0"
            1 -> "0.0"
            2 -> "0.00"
            3 -> "0.000"
            4 -> "0.0000"
            5 -> "0.00000"
            6 -> "0.000000"
            7 -> "0.0000000"
            else -> "0.0"
        }
    ).apply { roundingMode = RoundingMode.HALF_UP }.format(this) ?: toString()
}.getOrNull() ?: this

/**
 * Converts this [Long] timestamp to a UTC time string.
 * @return [String]
 */
fun Long.toUtcTime() = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS", Locale.ROOT).format(Date(this)) ?: ""

/**
 * Shows a [Toast].
 * @param msg message text
 */
fun Context.toast(msg: String) {
    runCatching {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }.onFailure { YLog.warn(msg) }
}

/**
 * Shows a [Snackbar].
 * @param msg message text
 * @param actionText action button label - no action button when blank
 * @param callback action click callback
 */
fun Context.snake(msg: String, actionText: String = "", callback: () -> Unit = {}) =
    Snackbar.make((this as Activity).findViewById(android.R.id.content), msg, Snackbar.LENGTH_LONG).apply {
        if (actionText.isBlank()) return@apply
        setActionTextColor(if (isSystemInDarkMode) Color.BLACK else Color.WHITE)
        setAction(actionText) { callback() }
    }.show()


/**
 * Navigates to the specified screen.
 *
 * [T] is the target [Activity].
 * @param isOutSide whether to launch it from outside the app
 * @param initiate [Intent] builder body
 */
inline fun <reified T : Activity> Context.navigate(isOutSide: Boolean = false, initiate: Intent.() -> Unit = {}) = runCatching {
    startActivity((if (isOutSide) Intent() else Intent(if (this is Service) applicationContext else this, T::class.java)).apply {
        flags = if (this@navigate !is Activity) Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        else Intent.FLAG_ACTIVITY_NEW_TASK
        if (isOutSide) component = ComponentName(BuildConfig.APPLICATION_ID, T::class.java.name)
        initiate(this)
    })
}.onFailure { toast(msg = "Start ${T::class.java.name} failed") }

/**
 * Opens this app's system settings screen.
 * @param packageName package name
 */
fun Context.openSelfSetting(packageName: String = this.packageName) = runCatching {
    startActivity(Intent().apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK
        action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
        data = Uri.fromParts("package", packageName, null)
    })
}.onFailure { toast(msg = "Cannot open \"$packageName\"") }

/**
 * Opens the system browser.
 * @param url URL to open
 * @param packageName optional browser package name
 */
fun Context.openBrowser(url: String, packageName: String = "") = runCatching {
    startActivity(Intent().apply {
        if (packageName.isNotBlank()) setPackage(packageName)
        action = Intent.ACTION_VIEW
        data = Uri.parse(url)
        /** Prevent the browser from being stacked inside this app's task */
        flags = Intent.FLAG_ACTIVITY_NEW_TASK
    })
}.onFailure {
    if (packageName.isNotBlank()) snake(msg = "Cannot start \"$packageName\"")
    else snake(msg = "Start system browser failed")
}

/**
 * Whether the app can be launched.
 * @param packageName package name
 */
fun Context.isAppCanOpened(packageName: String = this.packageName) =
    runCatching { packageManager?.getLaunchIntentForPackage(packageName) != null }.getOrNull() ?: false

/**
 * Launches the specified app.
 * @param packageName app package name - defaults to the current app
 * @param userId app user ID - defaults to 0
 */
fun Context.openApp(packageName: String = getPackageName(), userId: Int = 0) = runCatching {
    ContextClass.method {
        name = "startActivityAsUser"
        param(IntentClass, UserHandleClass)
    }.get(this).call(packageManager.getLaunchIntentForPackage(packageName), UserHandleClass.method { name = "of" }.get().call(userId))
}.onFailure { toast(msg = "Cannot start \"$packageName\"${if (userId > 0) " for user $userId" else ""}") }


/**
 * Hides or shows the launcher icon.
 *
 * - You may need the latest LSPosed version to hide app icons on the launcher on newer Android versions.
 * @param isShow whether to show the icon
 */
fun Context.hideOrShowLauncherIcon(isShow: Boolean) {
    packageManager?.setComponentEnabledSetting(
        ComponentName(packageName, "${BuildConfig.APPLICATION_ID}.Home"),
        if (isShow) PackageManager.COMPONENT_ENABLED_STATE_DISABLED else PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
        PackageManager.DONT_KILL_APP
    )
}

/**
 * Whether the launcher icon is currently shown.
 * @return [Boolean]
 */
val Context.isLauncherIconShowing
    get() = packageManager?.getComponentEnabledSetting(
        ComponentName(packageName, "${BuildConfig.APPLICATION_ID}.Home")
    ) != PackageManager.COMPONENT_ENABLED_STATE_DISABLED