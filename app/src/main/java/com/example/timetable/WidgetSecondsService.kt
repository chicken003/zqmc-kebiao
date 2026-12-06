package com.example.timetable

import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import android.widget.RemoteViewsService

/**
 * 给小组件里的秒计数器提供 00~59 共 60 帧。
 * AdapterViewFlipper 每秒自动翻一帧，60 秒循环，不需要 App 逐秒唤醒。
 */
class WidgetSecondsService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory = SecondsFactory(applicationContext)
}

private class SecondsFactory(private val context: Context) : RemoteViewsService.RemoteViewsFactory {

    override fun onCreate() = Unit

    override fun onDataSetChanged() = Unit

    override fun onDestroy() = Unit

    override fun getCount(): Int = 60

    override fun getViewAt(position: Int): RemoteViews? {
        if (position !in 0..59) return null
        val rv = RemoteViews(context.packageName, R.layout.widget_second)
        rv.setTextViewText(R.id.tvSecond, String.format(java.util.Locale.CHINA, "%02d", position))
        return rv
    }

    override fun getLoadingView(): RemoteViews? = null

    override fun getViewTypeCount(): Int = 1

    override fun getItemId(position: Int): Long = position.toLong()

    override fun hasStableIds(): Boolean = true
}
