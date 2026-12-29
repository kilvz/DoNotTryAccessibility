/*
 * This file is created by fankes on 2022/6/3.
 */
package io.github.nitsuya.donottryaccessibility.utils.factory

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ListView
import androidx.viewbinding.ViewBinding
import com.highcapable.yukihookapi.hook.factory.method
import com.highcapable.yukihookapi.hook.type.android.LayoutInflaterClass

/**
 * Binds a [BaseAdapter] to a [ListView].
 * @param initiate builder body
 * @return [BaseAdapter]
 */
inline fun ListView.bindAdapter(initiate: BaseAdapterCreater.() -> Unit) =
    BaseAdapterCreater(context).apply(initiate).baseAdapter?.apply { adapter = this } ?: error("BaseAdapter not binded")

/**
 * [BaseAdapter] creator class.
 * @param context context instance
 */
class BaseAdapterCreater(val context: Context) {

    /** Current [List] data callback */
    var listDataCallback: (() -> List<*>)? = null

    /** Current [BaseAdapter] */
    var baseAdapter: BaseAdapter? = null

    /**
     * Binds the [List] data to the [ListView].
     * @param result data provider callback
     */
    fun onBindDatas(result: (() -> List<*>)) {
        listDataCallback = result
    }

    /**
     * Binds a [BaseAdapter] to a [ListView].
     * @param bindViews callback - ([VB] item binding, [Int] position)
     */
    inline fun <reified VB : ViewBinding> onBindViews(crossinline bindViews: (binding: VB, position: Int) -> Unit) {
        baseAdapter = object : BaseAdapter() {
            val methodInflate = VB::class.java.method {
                name = "inflate"
                param(LayoutInflaterClass)
            }.get()
            override fun getCount() = listDataCallback?.let { it() }?.size ?: 0
            override fun getItem(position: Int) = listDataCallback?.let { it() }?.get(position)
            override fun getItemId(position: Int) = position.toLong()
            override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
                var holderView = convertView
                val holder: VB
                if (convertView == null) {
                    holder = methodInflate.invoke<VB>(LayoutInflater.from(context)) ?: error("ViewHolder binding failed")
                    holder.root.tag = holder
                    holderView = holder.root
                } else {
                    holder = convertView.tag as VB
                }
                bindViews(holder, position)
                return holderView ?: error("ViewHolder binding failed")
            }
        }
    }
}