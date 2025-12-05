package com.example.data_store

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data_store.ui.theme.Data_storeTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect // Dùng cho lỗi LaunchedEffect
import androidx.compose.foundation.BorderStroke
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Data_storeTheme { // Sử dụng Theme mặc định của project
                ColorChangingScreen()
            }
        }
    }
}

// Danh sách các màu để hiển thị
val colorOptions = listOf(
    "Red" to Color(0xFFEF5350),
    "Purple" to Color(0xFFBA68C8),
    "Blue" to Color(0xFF42A5F5)
)

@Composable
fun ColorChangingScreen(
    viewModel: ThemeViewModel = viewModel()
) {
    // 1. Lấy màu HIỆN TẠI (đã lưu trong DataStore)
    val savedColor by viewModel.backgroundColor.collectAsState()

    // 2. Tạo trạng thái TẠM THỜI cho màu đang được chọn
    // Khởi tạo màu tạm thời bằng màu đã lưu để đồng bộ
    val (selectedColorName, setSelectedColorName) = remember {
        mutableStateOf(colorOptions.find { it.second == savedColor }?.first ?: ThemeSettings.DEFAULT_COLOR_NAME)
    }

    // Cập nhật màu tạm thời khi màu đã lưu thay đổi (ví dụ: lần đầu load app)
    LaunchedEffect(savedColor) {
        setSelectedColorName(colorOptions.find { it.second == savedColor }?.first ?: ThemeSettings.DEFAULT_COLOR_NAME)
    }

    // Ánh xạ tên màu tạm thời thành đối tượng Color
    val tempSelectedColor = colorOptions.find { it.first == selectedColorName }?.second ?: Color.White
    // Áp dụng màu nền (sử dụng màu đang được chọn tạm thời)
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = savedColor
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Màu Bạn Thích?",
                style = MaterialTheme.typography.headlineMedium,
                color = if (savedColor == Color.White) Color.Black else Color.White,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            // Hàng chứa các nút màu
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            ) {
                colorOptions.forEach { (name, color) ->
                    ColorSelectionButton(
                        name = name,
                        buttonColor = color,
                        isSelected = name == selectedColorName, // Đánh dấu nút đang được chọn
                        onClick = {
                            // CHỈ CẬP NHẬT TRẠNG THÁI TẠM THỜI
                            setSelectedColorName(name)
                        }
                    )
                }
            }

            Spacer(Modifier.height(32.dp))

            // NÚT APPLY MỚI
            Button(
                onClick = {
                    // CHỈ LƯU VÀO DATASTORE KHI NÚT APPLY ĐƯỢC NHẤN
                    viewModel.saveSelectedColor(selectedColorName)
                },
                modifier = Modifier.padding(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text("Chọn<3", color = Color.White)
            }
        }
    }
}

// Chỉnh sửa Composable Button để có thể hiển thị trạng thái đã chọn
@Composable
fun ColorSelectionButton(name: String, buttonColor: Color, isSelected: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = buttonColor),
        // Thêm đường viền nếu nút đang được chọn tạm thời
        border = if (isSelected) BorderStroke(4.dp, Color.Black) else null,
        modifier = Modifier.size(100.dp, 50.dp)
    ) {
        Text(text = name, color = Color.White)
    }
}

@Composable
fun ColorButton(name: String, buttonColor: Color, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = buttonColor),
        modifier = Modifier.size(100.dp, 50.dp)
    ) {
        Text(text = name, color = Color.White)
    }
}