package com.example.data_store

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ThemeViewModel(application: Application) : AndroidViewModel(application) {

    // Khởi tạo ThemeSettings bằng Application context
    private val themeSettings = ThemeSettings(application)

    // Ánh xạ tên màu (String) sang đối tượng Color của Compose
    private fun mapColorName(colorName: String): Color {
        return when (colorName) {
            "Red" -> Color(0xFFEF5350)
            "Purple" -> Color(0xFFBA68C8)
            "Blue" -> Color(0xFF42A5F5)
            else -> Color.White
        }
    }

    /** StateFlow để UI (Composable) quan sát.
     * Nó tự động lấy giá trị màu đã lưu ngay khi khởi tạo.
     */
    val backgroundColor: StateFlow<Color> = themeSettings.backgroundColorNameFlow
        .map { colorName ->
            mapColorName(colorName)
        }
        .stateIn(
            scope = viewModelScope,
            // Bắt đầu thu thập Flow khi có ít nhất một người đăng ký
            started = SharingStarted.WhileSubscribed(5000),
            // Giá trị khởi tạo trước khi DataStore đọc xong
            initialValue = mapColorName(ThemeSettings.DEFAULT_COLOR_NAME)
        )

    /** Hàm xử lý khi người dùng chọn màu */
    fun onColorSelected(colorName: String) {
        viewModelScope.launch {
            themeSettings.saveBackgroundColor(colorName)
        }
    }
    fun saveSelectedColor(colorName: String) {
        viewModelScope.launch {
            themeSettings.saveBackgroundColor(colorName)
        }
    }
}