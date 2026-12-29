/*
 * This file is created by fankes on 2022/10/1.
 */
@file:Suppress("MemberVisibilityCanBePrivate")

package io.github.nitsuya.donottryaccessibility.data

import android.app.Activity
import android.content.Context
import android.net.Uri
import com.highcapable.yukihookapi.hook.factory.prefs
import com.highcapable.yukihookapi.hook.log.YLog
import com.highcapable.yukihookapi.hook.param.PackageParam
import com.highcapable.yukihookapi.hook.xposed.prefs.data.PrefsData
import io.github.nitsuya.donottryaccessibility.BuildConfig
import io.github.nitsuya.donottryaccessibility.utils.tool.FrameworkTool
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory

/**
 * Global configuration storage controller.
 */
object ConfigData {

    private const val BLOCK_APPS = "_block_apps"

    val blockApps by lazy {
        PrefsDataSetString(BLOCK_APPS, hashSetOf(BuildConfig.APPLICATION_ID))
    }

    fun refresh() {
        blockApps.refresh()
    }

    /** Current instance - [Context] or [PackageParam] */
    private var instance: Any? = null

    /**
     * Initializes the storage controller.
     * @param instance instance - must be [Context] or [PackageParam]
     * @throws IllegalStateException if the type is invalid
     */
    fun init(instance: Any) {
        when (instance) {
            is Context, is PackageParam -> this.instance = instance
            else -> error("Unknown type for init ConfigData")
        }
    }

    /**
     * Reads [Set]<[String]> data.
     * @param key preference key name
     * @return [Set]<[String]>
     */
    internal fun getStringSet(key: String, value: Set<String> = hashSetOf()) = when (instance) {
        is Context -> (instance as Context).prefs().getStringSet(key, value)
        is PackageParam -> (instance as PackageParam).prefs.getStringSet(key, value)
        else -> error("Unknown type for get prefs data")
    }

    /**
     * Stores [Set]<[String]> data.
     * @param key preference key name
     * @param value preference value
     */
    internal fun putStringSet(key: String, value: Set<String>) {
        when (instance) {
            is Context -> (instance as Context).prefs().edit { putStringSet(key, value) }
            is PackageParam -> YLog.warn("Not support for this method")
            else -> error("Unknown type for put prefs data")
        }
    }

    /**
     * Reads [Int] data.
     * @param data preference data template
     * @return [Int]
     */
    internal fun getInt(data: PrefsData<Int>) = when (instance) {
        is Context -> (instance as Context).prefs().get(data)
        is PackageParam -> (instance as PackageParam).prefs.get(data)
        else -> error("Unknown type for get prefs data")
    }

    /**
     * Stores [Int] data.
     * @param data preference data template
     * @param value preference value
     */
    internal fun putInt(data: PrefsData<Int>, value: Int) {
        when (instance) {
            is Context -> (instance as Context).prefs().edit { put(data, value) }
            is PackageParam -> YLog.warn("Not support for this method")
            else -> error("Unknown type for put prefs data")
        }
    }

    /**
     * Reads [Boolean] data.
     * @param data preference data template
     * @return [Boolean]
     */
    internal fun getBoolean(data: PrefsData<Boolean>) = when (instance) {
        is Context -> (instance as Context).prefs().get(data)
        is PackageParam -> (instance as PackageParam).prefs.get(data)
        else -> error("Unknown type for get prefs data")
    }

    /**
     * Stores [Boolean] data.
     * @param data preference data template
     * @param value preference value
     */
    internal fun putBoolean(data: PrefsData<Boolean>, value: Boolean) {
        when (instance) {
            is Context -> (instance as Context).prefs().edit { put(data, value) }
            is PackageParam -> YLog.warn("Not support for this method")
            else -> error("Unknown type for put prefs data")
        }
    }

    data class PrefsDataSetString(private val key: String, var data: HashSet<String> = hashSetOf()){
        init {
            refresh()
        }
        internal fun refresh(){
            data = getStringSet(key, data).toHashSet()
        }
        internal fun callRefresh(){
            when (instance) {
                is Context -> FrameworkTool.refreshFrameworkPrefsData(instance as Context)
                is PackageParam -> YLog.warn("Not support for this method")
                else -> error("Unknown type for get prefs data")
            }
        }
        fun contains(element: String) = data.contains(element)
        fun add(element: String) {
            if(data.add(element)){
                putStringSet(key, data)
                callRefresh()
            }
        }
        fun remove(element: String) {
            if(data.remove(element)){
                putStringSet(key, data)
                callRefresh()
            }
        }
        fun switch(element: String){
            if(!contains(element)) add(element)
            else remove(element)
        }
        fun replaceAll(newData: HashSet<String>){
            data.clear()
            data.addAll(newData);
            callRefresh()
        }
    }


    /**
     * Exports the configuration to a user-selected URI.
     * @param context current Context
     * @param uri URI of the save location selected by the user
     */
    fun exportConfig(
        context: Context,
        uri: Uri
    ): Boolean {
        return try {
            // Read the configuration from ConfigData
            val blockApps = ConfigData.blockApps.data
            // Build the configuration content as XML
            val xmlContent = StringBuilder().apply {
                appendLine("<?xml version='1.0' encoding='utf-8' standalone='yes' ?>")
                appendLine("<map>")
                appendLine("    <set name=\"_block_apps\">")
                blockApps.forEach { app ->
                    appendLine("        <string>$app</string>")
                }
                appendLine("    </set>")
                appendLine("</map>")
            }.toString()
            // Write the content through ContentResolver
            context.contentResolver.openOutputStream(uri)?.use { output ->
                output.write(xmlContent.toByteArray())
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Imports the configuration from a user-selected URI.
     * @param activity current Activity instance
     * @param uri file URI selected by the user
     * @return whether the import succeeded
     */
    fun importConfig(
        activity: Activity,
        uri: Uri
    ): Boolean {
        return try {
            // Open the XML file
            activity.contentResolver.openInputStream(uri)?.use { input ->
                val parser = XmlPullParserFactory.newInstance().newPullParser().apply {
                    setInput(input, "UTF-8")
                }
                var newBlockApps: HashSet<String> = hashSetOf()
                var eventType = parser.eventType
                // Parse the XML file
                while (eventType != XmlPullParser.END_DOCUMENT) {
                    when (eventType) {
                        XmlPullParser.START_TAG -> {
                            when (parser.name) {
                                "string" -> {
                                    parser.next()
                                    if (parser.eventType == XmlPullParser.TEXT) {
                                        newBlockApps.add(parser.text)
                                    }
                                }
                            }
                        }
                    }
                    eventType = parser.next()
                }
                blockApps.replaceAll(newBlockApps)
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}