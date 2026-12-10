package dev.eledrissi.ft_hangouts.utils

import android.content.Context
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import dev.eledrissi.ft_hangouts.R

object ColorHelper {
    fun getCurrentHomeColor(context: Context): Int {
        val sharedPrefs = context.getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)
        val color = sharedPrefs.getInt("header_color", ContextCompat.getColor(context, R.color.cream_yellow))
        return color
    }

    fun saveCurrentHomeColor(context: Context, color: Int) {
        val sharedPrefs = context.getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)
        sharedPrefs.edit { putInt("header_color", color).apply() }
    }
}