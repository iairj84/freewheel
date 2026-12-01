package app.freewheel.home

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.content.pm.ResolveInfo
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.BaseAdapter
import android.widget.GridView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * The bike's home screen: a clock, and every app on the bike as a tile. Nothing to learn,
 * no drawer to discover, and its own paper background so it can never be mistaken for a
 * black screen that has stopped working.
 */
class LauncherActivity : Activity() {

    private lateinit var grid: GridView
    private lateinit var clock: TextView
    private lateinit var date: TextView
    private lateinit var count: TextView
    private var apps: List<ResolveInfo> = emptyList()

    private val ticker = Handler(Looper.getMainLooper())
    private val everyMinute = object : Runnable {
        override fun run() {
            showTime()
            ticker.postDelayed(this, 20_000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Before Compose-free drawing starts, the window itself is paper rather than the
        // default black, so there is not one black frame on the way in.
        window.setBackgroundDrawableResource(R.color.paper)
        setContentView(buildLayout())
        showTime()
    }

    override fun onResume() {
        super.onResume()
        loadApps()
        showTime()
        ticker.removeCallbacks(everyMinute)
        ticker.post(everyMinute)
    }

    override fun onPause() {
        ticker.removeCallbacks(everyMinute)
        super.onPause()
    }

    /** There is nowhere to go back to from Home, so nothing happens. */
    @Deprecated("Home has no back stack")
    override fun onBackPressed() = Unit

    private fun buildLayout(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(getColor(R.color.paper))
            setPadding(dp(40), dp(30), dp(40), dp(20))
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.BOTTOM
        }
        val times = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        clock = TextView(this).apply {
            setTextColor(getColor(R.color.ink))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 46f)
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
        }
        date = TextView(this).apply {
            setTextColor(getColor(R.color.ink_soft))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
        }
        times.addView(clock)
        times.addView(date)
        header.addView(
            times,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        count = TextView(this).apply {
            setTextColor(getColor(R.color.ink_soft))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            gravity = Gravity.END
        }
        header.addView(count)
        root.addView(header)

        grid = GridView(this).apply {
            numColumns = 3
            horizontalSpacing = dp(16)
            verticalSpacing = dp(16)
            isVerticalScrollBarEnabled = false
            clipToPadding = false
            setPadding(0, dp(26), 0, 0)
            adapter = AppsAdapter()
        }
        grid.onItemClickListener = AdapterView.OnItemClickListener { _, _, position, _ ->
            apps.getOrNull(position)?.let(::open)
        }
        root.addView(grid, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))

        return root
    }

    private fun showTime() {
        val now = Date()
        clock.text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
        date.text = SimpleDateFormat("EEEE d MMMM", Locale.getDefault()).format(now)
    }

    private fun loadApps() {
        val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val found = runCatching {
            packageManager.queryIntentActivities(launcher, 0)
        }.getOrDefault(emptyList())
            .filter { info ->
                val id = info.activityInfo?.packageName ?: return@filter false
                id != packageName && id != "app.freewheel"
            }

        apps = found.sortedWith(
            compareBy(
                { info -> PREFERRED.indexOf(info.activityInfo.packageName).let { if (it < 0) PREFERRED.size else it } },
                { info -> info.loadLabel(packageManager).toString().lowercase(Locale.getDefault()) }
            )
        )
        (grid.adapter as? AppsAdapter)?.notifyDataSetChanged()
        count.text = when (apps.size) {
            0 -> "No apps yet"
            1 -> "1 app"
            else -> "${apps.size} apps"
        }
    }

    private fun open(info: ResolveInfo) {
        val activity = info.activityInfo ?: return
        val component = ComponentName(activity.packageName, activity.name)
        val launch = packageManager.getLaunchIntentForPackage(activity.packageName)
            ?: Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_LAUNCHER)
                .setComponent(component)
        launch.addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
        )
        runCatching { startActivity(launch) }
    }

    private inner class AppsAdapter : BaseAdapter() {
        override fun getCount(): Int = apps.size
        override fun getItem(position: Int): Any? = apps.getOrNull(position)
        override fun getItemId(position: Int): Long = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val tile = (convertView as? LinearLayout) ?: LinearLayout(this@LauncherActivity).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setBackgroundResource(R.drawable.tile)
                setPadding(dp(8), dp(16), dp(8), dp(14))
            }

            val icon: ImageView
            val label: TextView
            if (tile.childCount == 0) {
                icon = ImageView(this@LauncherActivity).apply {
                    layoutParams = LinearLayout.LayoutParams(dp(54), dp(54))
                }
                label = TextView(this@LauncherActivity).apply {
                    setTextColor(getColor(R.color.ink))
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                    gravity = Gravity.CENTER
                    maxLines = 1
                    ellipsize = TextUtils.TruncateAt.END
                    setPadding(0, dp(9), 0, 0)
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                }
                tile.addView(icon)
                tile.addView(label)
            } else {
                icon = tile.getChildAt(0) as ImageView
                label = tile.getChildAt(1) as TextView
            }

            val info = apps.getOrNull(position)
            icon.setImageDrawable(
                info?.let { runCatching { it.loadIcon(packageManager) }.getOrNull() }
            )
            label.text = info?.let { runCatching { it.loadLabel(packageManager) }.getOrNull() }
                ?.toString()
                .orEmpty()
            return tile
        }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private companion object {
        /**
         * The order a rider reaches for these in. Everything else follows alphabetically,
         * because a bike with eight apps should not need a second page.
         */
        val PREFERRED = listOf(
            "dev.digitalducktape.openride.real",
            "com.spop.poverlay",
            "org.schabi.newpipe",
            "com.duckduckgo.mobile.android",
            "com.maxrave.simpmusic",
            "org.fdroid.fdroid",
            "com.aurora.store",
            "app.lawnchair"
        )
    }
}
