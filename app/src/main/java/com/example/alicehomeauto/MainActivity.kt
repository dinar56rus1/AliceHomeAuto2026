package com.example.alicehomeauto

import android.R
import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.drawable.GradientDrawable
import android.content.res.ColorStateList
import android.view.Gravity
import android.view.View
import android.view.animation.OvershootInterpolator
import android.widget.*

class MainActivity : Activity() {

    private val bg = Color.rgb(7, 14, 29)
    private val card = Color.rgb(20, 33, 59)
    private val blue = Color.rgb(40, 125, 255)
    private val white = Color.WHITE
    private val muted = Color.rgb(151, 172, 207)

    private lateinit var root: LinearLayout
    private lateinit var content: LinearLayout
    private lateinit var nav: LinearLayout

    private var page = 0

    private val devices = linkedMapOf(
        "Свет в гостиной" to true,
        "Свет на кухне" to false,
        "Телевизор" to false,
        "Кондиционер" to true,
        "Умная розетка" to false
    )

    private val selected = devices.keys.toMutableSet()

    private val scenarios = linkedMapOf(
        "Доброе утро" to "☀️",
        "Выключить всё" to "🌙",
        "Ушёл из дома" to "🚪",
        "Вечер" to "🌆",
        "Ночной режим" to "🌙"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = bg
        window.navigationBarColor = Color.rgb(4, 8, 17)

        showApp()
    }

    private fun showApp() {

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(dp(18), dp(12), dp(18), dp(8))
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(2), dp(8), dp(2), dp(20))
        }

        val logo = TextView(this).apply {
            text = "⌂"
            textSize = 34f
            gravity = Gravity.CENTER
            setTextColor(blue)
            background = gradient(
                Color.rgb(29, 51, 91),
                Color.rgb(15, 29, 54),
                22
            )
        }

        header.addView(logo, LinearLayout.LayoutParams(dp(62), dp(62)))

        val brand = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(13), 0, 0, 0)
        }

        brand.addView(label("ALICE HOME", 20f, white, true))
        brand.addView(label("SMART CONTROL SYSTEM", 11f, muted))

        header.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))

        header.addView(label("● ONLINE", 13f, Color.rgb(48, 220, 151), true))

        root.addView(header)

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
            addView(content)
        }

        root.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = gradient(
                Color.rgb(24, 42, 75),
                Color.rgb(14, 26, 49),
                25
            )
            setPadding(dp(4), dp(5), dp(4), dp(5))
            elevation = dp(8).toFloat()
        }

        root.addView(
            nav,
            LinearLayout.LayoutParams(-1, dp(78)).apply {
                topMargin = dp(8)
            }
        )

        setContentView(root)

        root.setOnApplyWindowInsetsListener { view, insets ->
            view.setPadding(
                dp(18),
                dp(12) + insets.systemWindowInsetTop,
                dp(18),
                dp(8) + insets.systemWindowInsetBottom
            )
            insets
        }

        root.requestApplyInsets()
        render()
    }

    private fun render() {

        content.removeAllViews()
        nav.removeAllViews()

        when (page) {
            0 -> home()
            1 -> scenariosPage()
            2 -> settingsPage()
        }

        addNav("⌂", "Дом", 0)
        addNav("⚡", "Сценарии", 1)
        addNav("⚙", "Настройки", 2)
    }

    private fun home() {

        content.addView(label("МОЙ УМНЫЙ ДОМ", 12f, muted))
        space(4)

        content.addView(label("Добрый вечер 👋", 30f, white, true))
        space(3)

        content.addView(label(
            "Управляй своим домом в одно касание",
            13f, muted
        ))

        space(22)

        val stats = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        stats.addView(
            statCard("ϟ", "Устройства", "${selected.size}", "Выбрано"),
            LinearLayout.LayoutParams(0, dp(145), 1f).apply {
                marginEnd = dp(10)
            }
        )

        stats.addView(
            statCard("⚡", "Сценарии", "${scenarios.size}", "Доступно"),
            LinearLayout.LayoutParams(0, dp(145), 1f)
        )

        content.addView(stats)

        space(25)

        content.addView(label("⚡  БЫСТРЫЙ ДОСТУП", 14f, muted, true))
        space(12)

        if (selected.isEmpty()) {
            content.addView(label(
                "Устройства пока не выбраны. Открой настройки.",
                14f, muted
            ))
        }

        selected.toList().forEach { name ->
            deviceCard(name)
        }

        space(15)

        content.addView(label("ИЗБРАННЫЕ СЦЕНАРИИ", 13f, muted, true))
        space(12)

        scenarios.entries.take(3).forEach {
            scenarioCard(it.key, it.value)
        }

        space(15)
    }

    private fun scenariosPage() {

        content.addView(label("АВТОМАТИЗАЦИЯ", 12f, muted))
        space(4)

        content.addView(label("Сценарии", 30f, white, true))

        content.addView(label(
            "Запускай готовые сценарии одним нажатием",
            13f, muted
        ))

        space(22)

        scenarios.forEach { (name, icon) ->
            scenarioCard(name, icon)
        }
    }

    private fun settingsPage() {

        content.addView(label("ПЕРСОНАЛИЗАЦИЯ", 12f, muted))
        space(4)

        content.addView(label("Настройки", 30f, white, true))

        content.addView(label(
            "Выбери, что будет отображаться в машине",
            13f, muted
        ))

        space(22)

        content.addView(label("МОИ УСТРОЙСТВА", 13f, muted, true))
        space(12)

        devices.keys.forEach { name ->

            val check = CheckBox(this).apply {
                text = name
                textSize = 15f
                setTextColor(white)
                buttonTintList = ColorStateList.valueOf(blue)
                isChecked = name in selected

                setOnCheckedChangeListener { _, checked ->
                    if (checked) selected.add(name)
                    else selected.remove(name)
                }
            }

            val row = LinearLayout(this).apply {
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(14), 0, dp(12), 0)
                background = borderedCard(16)
                addView(check)
            }

            content.addView(
                row,
                LinearLayout.LayoutParams(-1, dp(58)).apply {
                    bottomMargin = dp(9)
                }
            )
        }

        space(20)

        content.addView(label("ИНФОРМАЦИЯ", 13f, muted, true))
        space(12)

        content.addView(infoCard(
            "Версия приложения",
            "Alice Home Auto 1.0"
        ))

        content.addView(infoCard("Платформа", "Android"))

        content.addView(infoCard(
            "Интеграция",
            "Яндекс Smart Home — в разработке"
        ))
    }

    private fun deviceColor(name: String): Int {
        return when (name) {
            "Свет в гостиной" -> Color.rgb(30, 100, 255)
            "Свет на кухне" -> Color.rgb(153, 65, 225)
            "Телевизор" -> Color.rgb(15, 185, 125)
            "Кондиционер" -> Color.rgb(0, 165, 225)
            "Умная розетка" -> Color.rgb(230, 150, 25)
            else -> blue
        }
    }

    private fun deviceCardBackground(
        accent: Int,
        enabled: Boolean
    ): GradientDrawable {

        val fill = if (enabled) {
            Color.rgb(
                24 + Color.red(accent) / 12,
                35 + Color.green(accent) / 12,
                57 + Color.blue(accent) / 12
            )
        } else card

        val stroke = if (enabled) {
            Color.argb(
                150,
                Color.red(accent),
                Color.green(accent),
                Color.blue(accent)
            )
        } else Color.rgb(39, 57, 91)

        return GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(fill, card)
        ).apply {
            cornerRadius = dp(23).toFloat()
            setStroke(dp(if (enabled) 2 else 1), stroke)
        }
    }

    private fun deviceCard(name: String) {

        val enabled = devices[name] == true
        val accent = deviceColor(name)

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(13), dp(12), dp(13), dp(12))
            background = deviceCardBackground(accent, enabled)
            elevation = dp(if (enabled) 5 else 2).toFloat()
        }

        val icon = DeviceIconView(this, name, accent).apply {
            background = gradient(
                Color.argb(
                    75,
                    Color.red(accent),
                    Color.green(accent),
                    Color.blue(accent)
                ),
                Color.rgb(24, 39, 68),
                50
            )
        }

        row.addView(
            icon,
            LinearLayout.LayoutParams(dp(60), dp(60))
        )

        val info = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), 0, dp(4), 0)
        }

        info.addView(label(name, 16f, white, true))

        info.addView(label(
            if (enabled) "Включено" else "Выключено",
            13f,
            if (enabled) accent else muted
        ))

        row.addView(
            info,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        val toggle = Switch(this).apply {

            isChecked = enabled

            thumbTintList = ColorStateList(
                arrayOf(
                    intArrayOf(android.R.attr.state_checked),
                    intArrayOf()
                ),
                intArrayOf(
                    Color.WHITE,
                    Color.rgb(205, 215, 232)
                )
            )

            trackTintList = ColorStateList(
                arrayOf(
                    intArrayOf(android.R.attr.state_checked),
                    intArrayOf()
                ),
                intArrayOf(
                    blue,
                    Color.rgb(66, 81, 106)
                )
            )

            scaleX = 1.12f
            scaleY = 1.12f

            setOnCheckedChangeListener { _, checked ->

                devices[name] = checked

                row.background = deviceCardBackground(accent, checked)

                row.animate().cancel()
                row.scaleX = 1f
                row.scaleY = 1f

                row.animate()
                    .scaleX(1.015f)
                    .scaleY(1.015f)
                    .setDuration(130)
                    .setInterpolator(OvershootInterpolator())
                    .withEndAction {
                        row.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(150)
                            .start()
                    }
                    .start()

                row.elevation = dp(if (checked) 7 else 2).toFloat()

                info.removeAllViews()

                info.addView(label(name, 16f, white, true))

                info.addView(label(
                    if (checked) "Включено" else "Выключено",
                    13f,
                    if (checked) accent else muted
                ))
            }
        }

        row.addView(toggle)

        content.addView(
            row,
            LinearLayout.LayoutParams(-1, dp(88)).apply {
                bottomMargin = dp(11)
            }
        )
    }

    private fun scenarioCard(name: String, icon: String) {

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(17), 0, dp(17), 0)
            background = borderedCard(19)
            isClickable = true
            isFocusable = true

            setOnClickListener {
                Toast.makeText(
                    this@MainActivity,
                    "Сценарий будет подключён к Яндексу: $name",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        row.addView(label(icon, 25f, blue))

        row.addView(
            label(name, 15f, white, true),
            LinearLayout.LayoutParams(0, -2, 1f).apply {
                marginStart = dp(15)
            }
        )

        row.addView(label("›", 28f, muted))

        content.addView(
            row,
            LinearLayout.LayoutParams(-1, dp(66)).apply {
                bottomMargin = dp(10)
            }
        )
    }

    private fun statCard(
        icon: String,
        title: String,
        value: String,
        subtitle: String
    ): View {

        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(13), dp(12), dp(12))
            background = gradient(
                Color.rgb(34, 55, 94),
                Color.rgb(20, 33, 59),
                23
            )
            elevation = dp(3).toFloat()
        }

        box.addView(label(icon, 27f, blue, true))
        spaceIn(box, 2)
        box.addView(label(title, 14f, muted, true))
        box.addView(label(value, 34f, white, true))
        box.addView(label(subtitle, 12f, muted))

        return box
    }

    private fun infoCard(title: String, value: String): View {

        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(13), dp(16), dp(13))
            background = borderedCard(17)
        }

        box.addView(label(title, 14f, white, true))
        box.addView(label(value, 12f, muted))

        box.layoutParams = LinearLayout.LayoutParams(-1, -2).apply {
            bottomMargin = dp(9)
        }

        return box
    }

    private fun addNav(icon: String, title: String, index: Int) {

        val active = page == index
        val accent = if (active) blue else muted

        val item = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            isClickable = true
            isFocusable = true

            setOnClickListener {
                if (page != index) {
                    page = index
                    render()
                }
            }
        }

        val iconView = TextView(this).apply {
            text = icon
            textSize = 27f
            gravity = Gravity.CENTER
            setTextColor(accent)
        }

        item.addView(
            iconView,
            LinearLayout.LayoutParams(-1, dp(37))
        )

        val titleView = TextView(this).apply {
            text = title
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(accent)
            setTypeface(null, Typeface.BOLD)
        }

        item.addView(
            titleView,
            LinearLayout.LayoutParams(-1, dp(22))
        )

        val indicator = View(this).apply {
            background = shape(blue, 10)
            visibility = if (active) View.VISIBLE else View.INVISIBLE
        }

        item.addView(
            indicator,
            LinearLayout.LayoutParams(dp(48), dp(3)).apply {
                topMargin = dp(3)
            }
        )

        nav.addView(
            item,
            LinearLayout.LayoutParams(0, -1, 1f)
        )
    }

    private inner class DeviceIconView(
        context: android.content.Context,
        private val device: String,
        private val accent: Int
    ) : View(context) {

        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            style = Paint.Style.STROKE
            strokeWidth = 6f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            val save = canvas.save()
            val size = minOf(width, height) * 0.62f

            canvas.translate(
                (width - size) / 2f,
                (height - size) / 2f
            )

            canvas.scale(size / 100f, size / 100f)

            when (device) {

                "Свет в гостиной" -> {
                    canvas.drawCircle(50f, 38f, 23f, paint)
                    canvas.drawLine(40f, 65f, 60f, 65f, paint)
                    canvas.drawLine(42f, 74f, 58f, 74f, paint)
                    canvas.drawLine(45f, 82f, 55f, 82f, paint)
                }

                "Свет на кухне" -> {
                    canvas.drawLine(50f, 5f, 50f, 22f, paint)

                    val path = Path().apply {
                        moveTo(18f, 55f)
                        quadTo(50f, 85f, 82f, 55f)
                        lineTo(72f, 34f)
                        lineTo(28f, 34f)
                        close()
                    }

                    canvas.drawPath(path, paint)
                    canvas.drawLine(50f, 22f, 50f, 34f, paint)
                    canvas.drawLine(42f, 66f, 58f, 66f, paint)
                }

                "Телевизор" -> {
                    canvas.drawRoundRect(
                        RectF(10f, 15f, 90f, 70f),
                        9f, 9f, paint
                    )

                    canvas.drawLine(40f, 80f, 60f, 80f, paint)
                    canvas.drawLine(50f, 70f, 50f, 80f, paint)
                }

                "Кондиционер" -> {
                    canvas.drawLine(50f, 12f, 50f, 88f, paint)
                    canvas.drawLine(17f, 31f, 83f, 69f, paint)
                    canvas.drawLine(17f, 69f, 83f, 31f, paint)

                    for (angle in 0..5) {
                        val a = Math.toRadians(angle * 60.0)
                        val x = 50f + 32f * kotlin.math.cos(a).toFloat()
                        val y = 50f + 32f * kotlin.math.sin(a).toFloat()

                        canvas.drawCircle(x, y, 3f, paint)
                    }
                }

                "Умная розетка" -> {
                    canvas.drawLine(35f, 12f, 35f, 35f, paint)
                    canvas.drawLine(65f, 12f, 65f, 35f, paint)

                    canvas.drawRoundRect(
                        RectF(22f, 30f, 78f, 70f),
                        9f, 9f, paint
                    )

                    canvas.drawLine(50f, 70f, 50f, 90f, paint)
                    canvas.drawLine(50f, 90f, 62f, 90f, paint)
                }
            }

            canvas.restoreToCount(save)
        }
    }

    private fun label(
        value: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ): TextView {

        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)

            if (bold) {
                setTypeface(null, Typeface.BOLD)
            }
        }
    }

    private fun gradient(
        top: Int,
        bottom: Int,
        radius: Int
    ): GradientDrawable {

        return GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(top, bottom)
        ).apply {
            cornerRadius = dp(radius).toFloat()
            setStroke(dp(1), Color.rgb(40, 62, 103))
        }
    }

    private fun borderedCard(radius: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(card)
            cornerRadius = dp(radius).toFloat()
            setStroke(dp(1), Color.rgb(39, 57, 91))
        }
    }

    private fun shape(color: Int, radius: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun space(height: Int) {
        content.addView(
            View(this),
            LinearLayout.LayoutParams(1, dp(height))
        )
    }

    private fun spaceIn(layout: LinearLayout, height: Int) {
        layout.addView(
            View(this),
            LinearLayout.LayoutParams(1, dp(height))
        )
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}

class MainActivity : Activity() {

    private val bg = Color.rgb(7, 14, 29)
    private val card = Color.rgb(20, 33, 59)
    private val blue = Color.rgb(40, 125, 255)
    private val white = Color.WHITE
    private val muted = Color.rgb(151, 172, 207)

    private lateinit var root: LinearLayout
    private lateinit var content: LinearLayout
    private lateinit var nav: LinearLayout

    private val executor = Executors.newSingleThreadExecutor()
    private val prefs by lazy {
        getSharedPreferences("alice_home_auto", MODE_PRIVATE)
    }

    private var page = 0
    private var loading = false

    private var token: String
        get() = prefs.getString("oauth_token", "") ?: ""
        set(value) {
            prefs.edit().putString("oauth_token", value).apply()
        }

    data class SmartDevice(
        val name: String,
        val id: String,
        var enabled: Boolean = false,
        var supported: Boolean = true,
        var busy: Boolean = false
    )

    private val devices = mutableListOf(
        SmartDevice("Свет комната Динар", "29308ff5-047c-42e8-8dc3-c2ea7b7f2573"),
        SmartDevice("Ворота", "35e9c2b0-a34d-492a-a888-142ce211db67"),
        SmartDevice("Свет под навесом", "703c832b-82fc-49a3-ba5c-6708a22b3022"),
        SmartDevice("Станция Мини new", "97390383-ebf8-4c7d-a290-a72370a0942b", supported = false),
        SmartDevice("Колонка Elari", "e9737e73-a4af-412b-86c6-64b9d0fec5be", supported = false),
        SmartDevice("Свет", "f271d205-56ce-4175-a20a-00a941b400d2"),
        SmartDevice("Калитка", "febedb63-8135-44ca-8f7e-cc825f0f6647")
    )

    private val selected = devices.map { it.id }.toMutableSet()

    private val scenarios = linkedMapOf(
        "Доброе утро" to "☀️",
        "Выключить всё" to "🌙",
        "Ушёл из дома" to "🚪",
        "Вечер" to "🌆",
        "Ночной режим" to "🌙"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = Color.rgb(4, 8, 17)
        showApp()

        if (token.isBlank()) showTokenDialog() else refreshDevices()
    }

    override fun onDestroy() {
        executor.shutdown()
        super.onDestroy()
    }

    // ---------------- UI ----------------

    private fun showApp() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(dp(18), dp(12), dp(18), dp(8))
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(2), dp(8), dp(2), dp(20))
        }

        val logo = TextView(this).apply {
            text = "⌂"
            textSize = 34f
            gravity = Gravity.CENTER
            setTextColor(blue)
            background = gradient(Color.rgb(29, 51, 91), Color.rgb(15, 29, 54), 22)
        }
        header.addView(logo, LinearLayout.LayoutParams(dp(62), dp(62)))

        val brand = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(13), 0, 0, 0)
        }
        brand.addView(label("ALICE HOME", 20f, white, true))
        brand.addView(label("SMART CONTROL SYSTEM", 11f, muted))
        header.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))

        val online = label("● ONLINE", 13f, Color.rgb(48, 220, 151), true)
        online.setOnClickListener { refreshDevices() }
        header.addView(online)
        root.addView(header)

        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
            addView(content)
        }
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = gradient(Color.rgb(24, 42, 75), Color.rgb(14, 26, 49), 25)
            setPadding(dp(4), dp(5), dp(4), dp(5))
            elevation = dp(8).toFloat()
        }
        root.addView(nav, LinearLayout.LayoutParams(-1, dp(78)).apply {
            topMargin = dp(8)
        })

        setContentView(root)
        root.setOnApplyWindowInsetsListener { view, insets ->
            view.setPadding(
                dp(18),
                dp(12) + insets.systemWindowInsetTop,
                dp(18),
                dp(8) + insets.systemWindowInsetBottom
            )
            insets
        }
        root.requestApplyInsets()
        render()
    }

    private fun render() {
        content.removeAllViews()
        nav.removeAllViews()
        when (page) {
            0 -> home()
            1 -> scenariosPage()
            2 -> settingsPage()
        }
        addNav("⌂", "Дом", 0)
        addNav("⚡", "Сценарии", 1)
        addNav("⚙", "Настройки", 2)
    }

    private fun home() {
        content.addView(label("МОЙ УМНЫЙ ДОМ", 12f, muted))
        space(4)
        content.addView(label("Добрый вечер 👋", 30f, white, true))
        space(3)
        content.addView(label("Управляй своим домом в одно касание", 13f, muted))
        space(22)

        val stats = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        stats.addView(
            statCard("ϟ", "Устройства", "${selected.size}", "Выбрано"),
            LinearLayout.LayoutParams(0, dp(145), 1f).apply { marginEnd = dp(10) }
        )
        stats.addView(
            statCard("⚡", "Сценарии", "${scenarios.size}", "Доступно"),
            LinearLayout.LayoutParams(0, dp(145), 1f)
        )
        content.addView(stats)

        space(25)
        content.addView(label("⚡  МОИ УСТРОЙСТВА", 14f, muted, true))
        space(12)

        if (selected.isEmpty()) {
            content.addView(label("Устройства пока не выбраны. Открой настройки.", 14f, muted))
        }
        devices.filter { it.id in selected }.forEach { deviceCard(it) }

        space(15)
        content.addView(label("ИЗБРАННЫЕ СЦЕНАРИИ", 13f, muted, true))
        space(12)
        scenarios.entries.take(3).forEach { scenarioCard(it.key, it.value) }
        space(15)
    }

    private fun scenariosPage() {
        content.addView(label("АВТОМАТИЗАЦИЯ", 12f, muted))
        space(4)
        content.addView(label("Сценарии", 30f, white, true))
        content.addView(label("Запускай готовые сценарии одним нажатием", 13f, muted))
        space(22)
        scenarios.forEach { (name, icon) -> scenarioCard(name, icon) }
    }

    private fun settingsPage() {
        content.addView(label("ПЕРСОНАЛИЗАЦИЯ", 12f, muted))
        space(4)
        content.addView(label("Настройки", 30f, white, true))
        content.addView(label("Выбери устройства для быстрого доступа", 13f, muted))
        space(22)
        content.addView(label("МОИ УСТРОЙСТВА", 13f, muted, true))
        space(12)

        devices.forEach { device ->
            val check = CheckBox(this).apply {
                text = device.name
                textSize = 15f
                setTextColor(white)
                buttonTintList = ColorStateList.valueOf(blue)
                isChecked = device.id in selected
                setOnCheckedChangeListener { _, checked ->
                    if (checked) selected.add(device.id) else selected.remove(device.id)
                }
            }
            val row = LinearLayout(this).apply {
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(14), 0, dp(12), 0)
                background = borderedCard(16)
                addView(check)
            }
            content.addView(row, LinearLayout.LayoutParams(-1, dp(58)).apply {
                bottomMargin = dp(9)
            })
        }

        space(20)
        content.addView(label("ПОДКЛЮЧЕНИЕ", 13f, muted, true))
        space(12)

        val tokenButton = Button(this).apply {
            text = "Настроить OAuth-токен"
            setOnClickListener { showTokenDialog() }
        }
        content.addView(tokenButton, LinearLayout.LayoutParams(-1, -2))

        val refreshButton = Button(this).apply {
            text = "Обновить устройства"
            setOnClickListener { refreshDevices() }
        }
        content.addView(refreshButton, LinearLayout.LayoutParams(-1, -2))

        space(20)
        content.addView(label("ИНФОРМАЦИЯ", 13f, muted, true))
        space(12)
        content.addView(infoCard("Версия приложения", "Alice Home Auto 1.0"))
        content.addView(infoCard("Платформа", "Android"))
        content.addView(infoCard("Интеграция", "Яндекс Smart Home API"))
    }

    // ---------------- DEVICE CARDS ----------------

    private fun deviceColor(device: SmartDevice): Int {
        return when {
            device.name.contains("Свет") -> Color.rgb(40, 125, 255)
            device.name.contains("Ворота") || device.name.contains("Калитка") ->
                Color.rgb(153, 100, 225)
            device.name.contains("Станция") -> Color.rgb(15, 185, 125)
            device.name.contains("Колонка") -> Color.rgb(0, 165, 225)
            else -> blue
        }
    }

    private fun deviceCardBackground(accent: Int, enabled: Boolean): GradientDrawable {
        val fill = if (enabled) {
            Color.rgb(
                24 + Color.red(accent) / 12,
                35 + Color.green(accent) / 12,
                57 + Color.blue(accent) / 12
            )
        } else card

        val stroke = if (enabled) {
            Color.argb(150, Color.red(accent), Color.green(accent), Color.blue(accent))
        } else Color.rgb(39, 57, 91)

        return GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(fill, card)
        ).apply {
            cornerRadius = dp(23).toFloat()
            setStroke(dp(if (enabled) 2 else 1), stroke)
        }
    }

    private fun deviceCard(device: SmartDevice) {
        val accent = deviceColor(device)
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(13), dp(12), dp(13), dp(12))
            background = deviceCardBackground(accent, device.enabled)
            elevation = dp(if (device.enabled) 5 else 2).toFloat()
        }

        val icon = TextView(this).apply {
            text = when {
                device.name.contains("Свет") -> "💡"
                device.name.contains("Ворота") -> "🚪"
                device.name.contains("Калитка") -> "🚧"
                device.name.contains("Станция") -> "🔊"
                device.name.contains("Колонка") -> "🎵"
                else -> "⌂"
            }
            textSize = 27f
            gravity = Gravity.CENTER
            background = gradient(Color.rgb(35, 57, 91), Color.rgb(24, 39, 68), 50)
        }
        row.addView(icon, LinearLayout.LayoutParams(dp(60), dp(60)))

        val info = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), 0, dp(4), 0)
        }
        info.addView(label(device.name, 15f, white, true))

        val status = when {
            device.busy -> "Выполняется команда..."
            !device.supported -> "Нет поддержки переключателя"
            device.enabled -> "Включено"
            else -> "Выключено"
        }
        info.addView(label(status, 12f, if (device.enabled) accent else muted))
        row.addView(info, LinearLayout.LayoutParams(0, -2, 1f))

        if (device.supported) {
            val toggle = Switch(this).apply {
                isChecked = device.enabled
                isEnabled = !device.busy
                thumbTintList = ColorStateList(
                    arrayOf(intArrayOf(R.attr.state_checked), intArrayOf()),
                    intArrayOf(Color.WHITE, Color.rgb(205, 215, 232))
                )
                trackTintList = ColorStateList(
                    arrayOf(intArrayOf(R.attr.state_checked), intArrayOf()),
                    intArrayOf(blue, Color.rgb(66, 81, 106))
                )
                scaleX = 1.12f
                scaleY = 1.12f
                setOnCheckedChangeListener { _, checked ->
                    controlDevice(device, checked)
                }
            }
            row.addView(toggle)
        }

        content.addView(row, LinearLayout.LayoutParams(-1, dp(88)).apply {
            bottomMargin = dp(11)
        })
    }

    // ---------------- YANDEX API ----------------

    private fun apiRequest(method: String, path: String, body: JSONObject? = null): JSONObject {
        val connection = URL("https://api.iot.yandex.net/v1.0$path")
            .openConnection() as HttpURLConnection

        try {
            connection.requestMethod = method
            connection.connectTimeout = 15000
            connection.readTimeout = 15000
            connection.setRequestProperty("Authorization", "Bearer $token")
            connection.setRequestProperty("Content-Type", "application/json")

            if (body != null) {
                connection.doOutput = true
                OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use {
                    it.write(body.toString())
                }
            }

            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val response = stream?.bufferedReader()?.use { it.readText() } ?: "{}"

            if (code !in 200..299) throw Exception("HTTP $code: $response")
            return JSONObject(response)
        } finally {
            connection.disconnect()
        }
    }

    private fun refreshDevices() {
        if (token.isBlank()) {
            showTokenDialog()
            return
        }
        if (loading) return
        loading = true

        Toast.makeText(this, "Обновляем устройства...", Toast.LENGTH_SHORT).show()

        executor.execute {
            try {
                devices.forEach { device ->
                    val response = apiRequest("GET", "/devices/${device.id}")
                    val capabilities = response.optJSONArray("capabilities") ?: JSONArray()
                    var found = false

                    for (i in 0 until capabilities.length()) {
                        val capability = capabilities.getJSONObject(i)
                        if (capability.optString("type") == "devices.capabilities.on_off") {
                            val state = capability.optJSONObject("state")
                            if (state != null && state.optString("instance") == "on") {
                                device.enabled = state.optBoolean("value", false)
                                device.supported = true
                                found = true
                                break
                            }
                        }
                    }
                    if (!found) device.supported = false
                }

                runOnUiThread {
                    loading = false
                    render()
                    Toast.makeText(this, "Состояние устройств обновлено", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                runOnUiThread {
                    loading = false
                    Toast.makeText(this, "Ошибка Яндекса: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun controlDevice(device: SmartDevice, enabled: Boolean) {
        if (token.isBlank()) {
            showTokenDialog()
            return
        }
        if (device.busy) return

        val previous = device.enabled
        device.busy = true
        render()

        executor.execute {
            try {
                val action = JSONObject().apply {
                    put("type", "devices.capabilities.on_off")
                    put("state", JSONObject().apply {
                        put("instance", "on")
                        put("value", enabled)
                    })
                }
                val deviceJson = JSONObject().apply {
                    put("id", device.id)
                    put("actions", JSONArray().put(action))
                }
                val body = JSONObject().apply {
                    put("devices", JSONArray().put(deviceJson))
                }

                val result = apiRequest("POST", "/devices/actions", body)
                val resultDevices = result.optJSONArray("devices")
                if (result.optString("status") != "ok" ||
                    resultDevices == null || resultDevices.length() == 0
                ) {
                    throw Exception("Яндекс не подтвердил команду")
                }

                val capabilities = resultDevices.getJSONObject(0).optJSONArray("capabilities")
                var done = false
                if (capabilities != null) {
                    for (i in 0 until capabilities.length()) {
                        val item = capabilities.getJSONObject(i)
                        val actionResult = item.optJSONObject("state")?.optJSONObject("action_result")
                        if (actionResult?.optString("status") == "DONE") done = true
                    }
                }
                if (!done) throw Exception("Команда не выполнена")

                device.enabled = enabled
                runOnUiThread {
                    device.busy = false
                    render()
                    Toast.makeText(
                        this,
                        "${device.name}: ${if (enabled) "включено" else "выключено"}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                device.enabled = previous
                runOnUiThread {
                    device.busy = false
                    render()
                    Toast.makeText(this, "Ошибка управления: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    // ---------------- TOKEN ----------------

    private fun showTokenDialog() {
        val input = EditText(this).apply {
            hint = "Вставь OAuth-токен"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            setText(token)
            setTextColor(white)
            setHintTextColor(muted)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = borderedCard(12)
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(10), dp(20), 0)
            addView(input, LinearLayout.LayoutParams(-1, dp(55)))
            addView(
                label(
                    "Токен используется приложением для доступа к Яндексу. Не передавай его другим.",
                    12f, muted
                ),
                LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) }
            )
        }

        android.app.AlertDialog.Builder(this)
            .setTitle("Подключение Яндекса")
            .setMessage("Введи OAuth-токен с разрешениями iot:view и iot:control.")
            .setView(container)
            .setPositiveButton("Сохранить") { _, _ ->
                val value = input.text.toString().trim()
                if (value.isNotBlank()) {
                    token = value
                    refreshDevices()
                } else {
                    Toast.makeText(this, "Токен не введён", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    // ---------------- SCENARIOS ----------------

    private fun scenarioCard(name: String, icon: String) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(17), 0, dp(17), 0)
            background = borderedCard(19)
            isClickable = true
            isFocusable = true
            setOnClickListener {
                Toast.makeText(
                    this@MainActivity,
                    "Сценарии подключим следующим этапом: $name",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
        row.addView(label(icon, 25f, blue))
        row.addView(
            label(name, 15f, white, true),
            LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = dp(15) }
        )
        row.addView(label("›", 28f, muted))
        content.addView(row, LinearLayout.LayoutParams(-1, dp(66)).apply {
            bottomMargin = dp(10)
        })
    }

    // ---------------- COMMON UI ----------------

    private fun statCard(icon: String, title: String, value: String, subtitle: String): View {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(13), dp(12), dp(12))
            background = gradient(Color.rgb(34, 55, 94), Color.rgb(20, 33, 59), 23)
            elevation = dp(3).toFloat()
        }
        box.addView(label(icon, 27f, blue, true))
        spaceIn(box, 2)
        box.addView(label(title, 14f, muted, true))
        box.addView(label(value, 34f, white, true))
        box.addView(label(subtitle, 12f, muted))
        return box
    }

    private fun infoCard(title: String, value: String): View {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(13), dp(16), dp(13))
            background = borderedCard(17)
        }
        box.addView(label(title, 14f, white, true))
        box.addView(label(value, 12f, muted))
        box.layoutParams = LinearLayout.LayoutParams(-1, -2).apply {
            bottomMargin = dp(9)
        }
        return box
    }

    private fun addNav(icon: String, title: String, index: Int) {
        val active = page == index
        val accent = if (active) blue else muted

        val item = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            isClickable = true
            isFocusable = true
            setOnClickListener {
                if (page != index) {
                    page = index
                    render()
                }
            }
        }

        val iconView = TextView(this).apply {
            text = icon
            textSize = 27f
            gravity = Gravity.CENTER
            setTextColor(accent)
        }
        item.addView(iconView, LinearLayout.LayoutParams(-1, dp(37)))

        val titleView = TextView(this).apply {
            text = title
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(accent)
            setTypeface(null, Typeface.BOLD)
        }
        item.addView(titleView, LinearLayout.LayoutParams(-1, dp(22)))

        val indicator = View(this).apply {
            background = shape(blue, 10)
            visibility = if (active) View.VISIBLE else View.INVISIBLE
        }
        item.addView(indicator, LinearLayout.LayoutParams(dp(48), dp(3)).apply {
            topMargin = dp(3)
        })

        nav.addView(item, LinearLayout.LayoutParams(0, -1, 1f))
    }

    private fun label(value: String, size: Float, color: Int, bold: Boolean = false): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
        }
    }

    private fun gradient(top: Int, bottom: Int, radius: Int): GradientDrawable {
        return GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(top, bottom)
        ).apply {
            cornerRadius = dp(radius).toFloat()
            setStroke(dp(1), Color.rgb(40, 62, 103))
        }
    }

    private fun borderedCard(radius: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(card)
            cornerRadius = dp(radius).toFloat()
            setStroke(dp(1), Color.rgb(39, 57, 91))
        }
    }

    private fun shape(color: Int, radius: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun space(height: Int) {
        content.addView(View(this), LinearLayout.LayoutParams(1, dp(height)))
    }

    private fun spaceIn(layout: LinearLayout, height: Int) {
        layout.addView(View(this), LinearLayout.LayoutParams(1, dp(height)))
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}