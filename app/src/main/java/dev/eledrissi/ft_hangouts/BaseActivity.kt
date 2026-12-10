package dev.eledrissi.ft_hangouts

import android.content.Context
import android.graphics.drawable.ColorDrawable
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.drawable.toDrawable
import androidx.core.graphics.toColor
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import dev.eledrissi.ft_hangouts.utils.ColorHelper
import dev.eledrissi.ft_hangouts.utils.LocaleHelper

open class BaseActivity :   AppCompatActivity() {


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
    }
}