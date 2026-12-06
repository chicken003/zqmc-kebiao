package com.example.timetable

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews

/**
 * 三个尺寸小组件共用的一点小工具：点击跳转、手动刷新、每分钟对齐刷新、取一份本地课表快照。
 * 只读取本地缓存，不发网络请求。
 */
object WidgetCommon {
    const val ACTION_REFRESH = "com.example.timetable.widget.REFRESH"
    const val ACTION_TICK = "com.example.timetable.widget.TICK"

    /** 一次计算，三种尺寸各自取用，保证三个组件的口径完全一致 */
    class Snap(
        val next: Occurrence?,
        val today: List<Occurrence>?,
        val tomorrow: List<Occurrence>?,
        val list: List<Occurrence>,
        val head: String,
        val now: Long
    )

    fun snap(ctx: Context): Snap {
        val next = NextClass.find(ctx)
        val today = NextClass.day(ctx, 0)
        val tomorrow = NextClass.day(ctx, 1)
        val list: List<Occurrence>
        val head: String
        if (!today.isNullOrEmpty()) {
            list = today
            head = "今日课程"
        } else if (!tomorrow.isNullOrEmpty()) {
            list = tomorrow
            head = "明日课程"
        } else {
            list = emptyList()
            head = "今日课程"
        }
        return Snap(next, today, tomorrow, list, head, System.currentTimeMillis())
    }

    fun bindClicks(ctx: Context, views: RemoteViews, rootId: Int, refreshId: Int, cls: Class<*>) {
        val open = PendingIntent.getActivity(
            ctx, 0,
            Intent(ctx, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(rootId, open)

        val refresh = PendingIntent.getBroadcast(
            ctx, 1,
            Intent(ACTION_REFRESH).setClass(ctx, cls),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(refreshId, refresh)
    }

    /** 每分钟对齐一次：跨节次、跨天时自动换行 */
    fun scheduleTick(ctx: Context, cls: Class<*>) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val next = (System.currentTimeMillis() / 60_000 + 1) * 60_000 + 800
        val pi = tickIntent(ctx, cls)
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
                am.set(AlarmManager.RTC, next, pi)
            } else {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC, next, pi)
            }
        }
    }

    fun cancelTick(ctx: Context, cls: Class<*>) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        runCatching { am.cancel(tickIntent(ctx, cls)) }
    }

    private fun tickIntent(ctx: Context, cls: Class<*>): PendingIntent =
        PendingIntent.getBroadcast(
            ctx, 2,
            Intent(ACTION_TICK).setClass(ctx, cls),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
}
