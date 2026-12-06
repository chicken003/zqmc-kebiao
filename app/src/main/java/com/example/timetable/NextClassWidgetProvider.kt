package com.example.timetable

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.RemoteViews
import androidx.core.content.ContextCompat

/**
 * 桌面小组件：
 * - 可缩放，按 2×2 / 2×3 / 2×4 / 4×4 自动切换显示行数；
 * - 上半部分：最近的一节课，字号最大；
 * - 下半部分：今天课程的小字列表（2×2 不显示列表）；
 * - 倒计时用“X 小时 Y 分” + 60 帧秒计数器，秒数由桌面进程自己翻，不逐秒唤醒 App；
 * - 读取失败/没有缓存时，小组件内会直接显示异常原因，不再是一块空白。
 */
class NextClassWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { update(context, manager, it) }
        scheduleTick(context)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle?
    ) {
        update(context, appWidgetManager, appWidgetId)
        scheduleTick(context)
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        scheduleTick(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        cancelTick(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_REFRESH, ACTION_TICK -> {
                val manager = AppWidgetManager.getInstance(context)
                val ids = manager.getAppWidgetIds(ComponentName(context, NextClassWidgetProvider::class.java))
                if (ids.isEmpty()) {
                    cancelTick(context)
                    return
                }
                ids.forEach { update(context, manager, it) }
                scheduleTick(context)
            }
        }
    }

    companion object {
        private const val ACTION_REFRESH = "com.example.timetable.widget.REFRESH"
        private const val ACTION_TICK = "com.example.timetable.widget.TICK"

        /** App 内课表有更新时调用，刷新所有小组件 */
        fun refresh(context: Context) {
            runCatching {
                context.sendBroadcast(
                    Intent(ACTION_REFRESH).setClass(context, NextClassWidgetProvider::class.java)
                )
            }
        }

        private fun update(context: Context, manager: AppWidgetManager, id: Int) {
            try {
                updateInner(context, manager, id)
            } catch (t: Throwable) {
                showError(context, manager, id)
            }
        }

        private fun updateInner(context: Context, manager: AppWidgetManager, id: Int) {
            val options = manager.getAppWidgetOptions(id)
            val width = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250)
            val height = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 260)
            // 2 列窄组件用竖排倒计时，避免“X 小时 Y 分 + 秒”挤成一行被裁掉
            val layout = if (width < 180) R.layout.widget_next_narrow else R.layout.widget_next_class
            val views = RemoteViews(context.packageName, layout)
            val accent = ContextCompat.getColor(context, R.color.accent)
            val dim = ContextCompat.getColor(context, R.color.text_dim)
            val faint = ContextCompat.getColor(context, R.color.text_faint)

            bindBase(context, views)
            bindSecondsAdapter(context, views, id)

            val next = NextClass.find(context)
            val today = NextClass.today(context)
            val now = System.currentTimeMillis()

            val maxRows = when {
                height < 150 -> 0   // 2×2 / 4×2：只保留下一节课
                height < 200 -> 2   // 2×3 / 4×3
                height < 240 -> 5   // 2×4
                else -> 8           // 4×4
            }

            // ---------- 最近的一节课（大字） ----------
            if (next == null) {
                if (today == null) {
                    views.setTextViewText(R.id.tvWidgetTitle, "小组件暂无数据")
                    views.setTextColor(R.id.tvWidgetTitle, ContextCompat.getColor(context, R.color.danger))
                    views.setTextViewText(R.id.tvWidgetName, "本地课表还没缓存")
                    views.setTextViewText(R.id.tvWidgetTime, "打开 App 登录并同步一次")
                    views.setTextViewText(R.id.tvWidgetPlace, "同步后小组件可离线显示")
                    views.setViewVisibility(R.id.tvWidgetPlace, View.VISIBLE)
                } else {
                    views.setTextViewText(R.id.tvWidgetTitle, "下一节课")
                    views.setTextColor(R.id.tvWidgetTitle, dim)
                    views.setTextViewText(
                        R.id.tvWidgetName,
                        if (today.isEmpty()) "近期没有课" else "今天的课已结束"
                    )
                    views.setTextViewText(R.id.tvWidgetTime, "点右上角刷新，或打开 App 查看完整课表")
                    views.setTextViewText(R.id.tvWidgetPlace, "")
                    views.setViewVisibility(R.id.tvWidgetPlace, View.GONE)
                }
                views.setViewVisibility(R.id.countdownRow, View.GONE)
            } else {
                val ongoing = now in next.startMillis until next.endMillis
                val (from, to) = TimetableSpec.span(next.course.startTime, next.course.endTime)

                views.setTextViewText(R.id.tvWidgetTitle, if (ongoing) "正在上课" else "下一节课")
                views.setTextColor(R.id.tvWidgetTitle, if (ongoing) accent else dim)
                views.setTextViewText(R.id.tvWidgetName, next.course.name.ifBlank { "未命名课程" })
                views.setTextViewText(
                    R.id.tvWidgetTime,
                    "${NextClass.relativeDay(next.date)} ${NextClass.weekdayLabel(next.date)} · " +
                            "${next.course.startTime}–${next.course.endTime} · ${TimetableSpec.labelFor(from, to)}"
                )
                val place = listOfNotNull(
                    next.course.location.ifBlank { null },
                    next.course.teacher.ifBlank { null }
                ).joinToString(" · ")
                views.setTextViewText(R.id.tvWidgetPlace, place)
                // 2×2 高度不够，隐藏教室/教师行；2×3 以上显示
                views.setViewVisibility(
                    R.id.tvWidgetPlace,
                    if (place.isNotBlank() && maxRows > 0) View.VISIBLE else View.GONE
                )

                val target = if (ongoing) next.endMillis else next.startMillis
                val remain = (target - now).coerceAtLeast(0L)
                views.setViewVisibility(R.id.countdownRow, View.VISIBLE)
                views.setTextViewText(
                    R.id.tvWidgetCountdown,
                    NextClass.wordsPrefix(remain, ongoing)
                )
                // 秒计数器从当前秒开始；之后由桌面进程里的 AdapterViewFlipper 每秒翻一页
                runCatching {
                    views.setDisplayedChild(R.id.flipSeconds, NextClass.secondsOf(remain))
                }
            }

            // ---------- 今天全部课程（小字） ----------
            val rowIds = intArrayOf(
                R.id.tvCourse1, R.id.tvCourse2, R.id.tvCourse3, R.id.tvCourse4,
                R.id.tvCourse5, R.id.tvCourse6, R.id.tvCourse7, R.id.tvCourse8
            )

            if (maxRows == 0) {
                views.setViewVisibility(R.id.tvTodayHead, View.GONE)
                rowIds.forEach { views.setViewVisibility(it, View.GONE) }
            } else if (today == null) {
                views.setTextViewText(R.id.tvTodayHead, "本地缓存未加载")
                views.setViewVisibility(R.id.tvTodayHead, View.VISIBLE)
                rowIds.forEach { views.setViewVisibility(it, View.GONE) }
            } else if (today.isEmpty()) {
                views.setTextViewText(R.id.tvTodayHead, "今日课程 · 今天没有课")
                views.setViewVisibility(R.id.tvTodayHead, View.VISIBLE)
                rowIds.forEach { views.setViewVisibility(it, View.GONE) }
            } else {
                views.setTextViewText(R.id.tvTodayHead, "今日课程")
                views.setViewVisibility(R.id.tvTodayHead, View.VISIBLE)
                var show = minOf(today.size, maxRows)
                var more = false
                if (today.size > maxRows && maxRows >= 4) {
                    // 空间够时留最后一行提示还有多少节
                    show = maxRows - 1
                    more = true
                }
                for (i in rowIds.indices) {
                    if (i < show) {
                        val o = today[i]
                        val marker = when {
                            now in o.startMillis until o.endMillis -> "▶ "
                            next != null && o.startMillis == next.startMillis -> "▶ "
                            else -> ""
                        }
                        val loc = o.course.location.trim()
                        val line = "$marker${o.course.startTime}  ${o.course.name}" +
                                if (loc.isEmpty()) "" else " · $loc"
                        views.setTextViewText(rowIds[i], line)
                        views.setTextColor(
                            rowIds[i],
                            when {
                                now in o.startMillis until o.endMillis -> accent
                                next != null && o.startMillis == next.startMillis -> accent
                                o.endMillis < now -> faint
                                else -> dim
                            }
                        )
                        views.setViewVisibility(rowIds[i], View.VISIBLE)
                    } else if (more && i == rowIds.size - 1) {
                        views.setTextViewText(rowIds[i], "还有 ${today.size - show} 节 · 打开 App 查看")
                        views.setTextColor(rowIds[i], dim)
                        views.setViewVisibility(rowIds[i], View.VISIBLE)
                    } else {
                        views.setViewVisibility(rowIds[i], View.GONE)
                    }
                }
            }

            manager.updateAppWidget(id, views)
        }

        private fun showError(context: Context, manager: AppWidgetManager, id: Int) {
            runCatching {
                val options = manager.getAppWidgetOptions(id)
                val width = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250)
                val layout = if (width < 180) R.layout.widget_next_narrow else R.layout.widget_next_class
                val views = RemoteViews(context.packageName, layout)
                bindBase(context, views)
                views.setTextViewText(R.id.tvWidgetTitle, "小组件异常")
                views.setTextColor(R.id.tvWidgetTitle, ContextCompat.getColor(context, R.color.danger))
                views.setTextViewText(R.id.tvWidgetName, "读取本地课表失败")
                views.setTextViewText(R.id.tvWidgetTime, "点右上角刷新；仍失败请打开 App 检查")
                views.setTextViewText(R.id.tvWidgetPlace, "可能是缓存损坏、未登录或系统限制")
                views.setViewVisibility(R.id.tvWidgetPlace, View.VISIBLE)
                views.setViewVisibility(R.id.countdownRow, View.GONE)
                views.setViewVisibility(R.id.tvTodayHead, View.GONE)
                intArrayOf(
                    R.id.tvCourse1, R.id.tvCourse2, R.id.tvCourse3, R.id.tvCourse4,
                    R.id.tvCourse5, R.id.tvCourse6, R.id.tvCourse7, R.id.tvCourse8
                ).forEach { views.setViewVisibility(it, View.GONE) }
                manager.updateAppWidget(id, views)
            }
        }

        private fun bindBase(context: Context, views: RemoteViews) {
            val open = PendingIntent.getActivity(
                context, 0,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widgetRoot, open)

            val refreshPi = PendingIntent.getBroadcast(
                context, 1,
                Intent(ACTION_REFRESH).setClass(context, NextClassWidgetProvider::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.btnWidgetRefresh, refreshPi)
        }

        private fun bindSecondsAdapter(context: Context, views: RemoteViews, id: Int) {
            val secondsIntent = Intent(context, WidgetSecondsService::class.java).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                data = Uri.parse("widget://seconds/$id")
            }
            views.setRemoteAdapter(R.id.flipSeconds, secondsIntent)
        }

        /**
         * 每分钟对齐一次：更新“X 小时 Y 分”并校正秒计数器。
         * 秒的逐秒跳动由 AdapterViewFlipper 在桌面进程完成。
         */
        private fun scheduleTick(context: Context) {
            val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val now = System.currentTimeMillis()
            val next = (now / 60_000 + 1) * 60_000 + 800
            val pi = tickIntent(context)
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
                    am.set(AlarmManager.RTC, next, pi)
                } else {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC, next, pi)
                }
            }
        }

        private fun cancelTick(context: Context) {
            val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            runCatching { am.cancel(tickIntent(context)) }
        }

        private fun tickIntent(context: Context): PendingIntent =
            PendingIntent.getBroadcast(
                context, 2,
                Intent(ACTION_TICK).setClass(context, NextClassWidgetProvider::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
    }
}
