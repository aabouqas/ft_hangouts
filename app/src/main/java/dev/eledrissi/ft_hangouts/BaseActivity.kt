package dev.eledrissi.ft_hangouts

import android.content.Context
import android.content.SharedPreferences
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.PersistableBundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.drawable.toDrawable
import androidx.core.graphics.toColor
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import dev.eledrissi.ft_hangouts.utils.ColorHelper
import dev.eledrissi.ft_hangouts.utils.DatabaseHelper
import dev.eledrissi.ft_hangouts.utils.LocaleHelper

open class BaseActivity : AppCompatActivity() {

    protected val dbHelper = DatabaseHelper(this)

    override fun setContentView(layoutResID: Int) {
        super.setContentView(layoutResID)
        applyEdgeToEdgeWithPadding()
    }

    private fun applyEdgeToEdgeWithPadding() {
        val mainView = findViewById<View>(R.id.main) ?: return
        val defaultPadding = (16 * resources.displayMetrics.density).toInt() // 16dp
        ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                systemBars.left + defaultPadding,
                systemBars.top,
                systemBars.right + defaultPadding,
                systemBars.bottom + defaultPadding
            )
            insets
        }
    }


    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    override fun onContextItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finish()
                true
            }
            else -> {
                super.onContextItemSelected(item)
            }
        }
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applySavedLocale(newBase))
    }

    override fun onResume() {
        super.onResume()
        val savedColor = ColorHelper.getCurrentHomeColor(this)
        supportActionBar?.setBackgroundDrawable(savedColor.toDrawable())
        window.statusBarColor = savedColor
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val sharedPrefs: SharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE)
        val themeRes = when (sharedPrefs.getInt("header_color_index", 0)) {
            0 -> R.style.ThemeOverlay_FtHangouts_Amber
            1 -> R.style.ThemeOverlay_FtHangouts_SoftBlue
            2 -> R.style.ThemeOverlay_FtHangouts_SageGreen
            else -> R.style.ThemeOverlay_FtHangouts_Amber
        }
        theme.applyStyle(themeRes, true)
        super.onCreate(savedInstanceState)
    }

    override fun onPrepareOptionsMenu(menu: Menu?): Boolean {
        val typedValue = android.util.TypedValue()
        theme.resolveAttribute(com.google.android.material.R.attr.colorOnPrimary, typedValue, true)
        val onPrimaryColor = typedValue.data

        // Tint the overflow icon (3 dots) if it exists in the toolbar/actionbar
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(androidx.appcompat.R.id.action_bar)
        toolbar?.overflowIcon?.setTint(onPrimaryColor)
        toolbar?.setTitleTextColor(onPrimaryColor)
        toolbar?.navigationIcon?.setTint(onPrimaryColor)
        toolbar?.setSubtitleTextColor(onPrimaryColor)
        return super.onPrepareOptionsMenu(menu)
    }
}