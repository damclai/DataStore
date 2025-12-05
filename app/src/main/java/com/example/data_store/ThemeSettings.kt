package com.example.data_store
import android.annotation.SuppressLint
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Khai báo DataStore Singleton ở cấp độ Context
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

// Thêm annotation @SuppressLint("StaticFieldLeak") ở đây
@SuppressLint("StaticFieldLeak")
class ThemeSettings(private val context: Context) {
// ... phần còn lại của class giữ nguyên

    // Key để lưu giá trị màu (dưới dạng String)
    companion object {
        val BACKGROUND_COLOR_KEY = stringPreferencesKey("background_color")
        const val DEFAULT_COLOR_NAME = "White"
    }

    // 1. Đọc giá trị màu từ DataStore (trả về Flow)
    val backgroundColorNameFlow: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[BACKGROUND_COLOR_KEY] ?: DEFAULT_COLOR_NAME
        }

    // 2. Lưu giá trị màu vào DataStore (là một suspend function)
    suspend fun saveBackgroundColor(colorName: String) {
        context.dataStore.edit { preferences ->
            preferences[BACKGROUND_COLOR_KEY] = colorName
        }
    }
}