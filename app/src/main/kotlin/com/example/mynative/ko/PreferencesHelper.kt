package com.example.mynative.ko

import android.content.Context
import android.content.SharedPreferences

class PreferencesHelper(context: Context) {
    
    private val prefs: SharedPreferences = context.getSharedPreferences(
        "clock_settings",
        Context.MODE_PRIVATE
    )
    
    companion object {
        private const val KEY_BLUR_RADIUS = "blur_radius"
        private const val KEY_CLOCK_SHAPE = "clock_shape"
        private const val KEY_FONT_TYPE = "font_type"
        private const val KEY_LAST_BACKGROUND_PATH = "last_background_path"
        private const val KEY_CUSTOM_FONT_PATH = "custom_font_path"
        
        const val SHAPE_CIRCLE = 0
        const val SHAPE_SQUARE = 1
        const val SHAPE_ROUNDED_SQUARE = 2
        const val SHAPE_HEXAGON = 3
        
        const val FONT_DEFAULT = 0
        const val FONT_SANS_SERIF = 1
        const val FONT_SERIF = 2
        const val FONT_MONOSPACE = 3
        const val FONT_SANS_LIGHT = 4
        const val FONT_SANS_CONDENSED = 5
        const val FONT_CUSTOM = 6
    }
    
    // 模糊程度
    var blurRadius: Int
        get() = prefs.getInt(KEY_BLUR_RADIUS, 50)
        set(value) = prefs.edit().putInt(KEY_BLUR_RADIUS, value).apply()
    
    // 表盘形状
    var clockShape: Int
        get() = prefs.getInt(KEY_CLOCK_SHAPE, SHAPE_CIRCLE)
        set(value) = prefs.edit().putInt(KEY_CLOCK_SHAPE, value).apply()
    
    // 字体类型
    var fontType: Int
        get() = prefs.getInt(KEY_FONT_TYPE, FONT_DEFAULT)
        set(value) = prefs.edit().putInt(KEY_FONT_TYPE, value).apply()
    
    // 自定义字体路径
    var customFontPath: String?
        get() = prefs.getString(KEY_CUSTOM_FONT_PATH, null)
        set(value) = prefs.edit().putString(KEY_CUSTOM_FONT_PATH, value).apply()
    
    // 上次背景图片路径
    var lastBackgroundPath: String?
        get() = prefs.getString(KEY_LAST_BACKGROUND_PATH, null)
        set(value) = prefs.edit().putString(KEY_LAST_BACKGROUND_PATH, value).apply()
    
    // 清除所有设置
    fun clearAll() {
        prefs.edit().clear().apply()
    }
    
    // 清除自定义设置（恢复默认）
    fun clearCustomSettings() {
        prefs.edit().apply {
            remove(KEY_CUSTOM_FONT_PATH)
            remove(KEY_CLOCK_SHAPE)
            remove(KEY_FONT_TYPE)
            apply()
        }
    }
}
