package com.goldmarket.app.ui.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.goldmarket.app.ui.theme.GoldPrimary
import com.goldmarket.app.util.DateType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavController,
    viewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory)
) {
    val dateType by viewModel.dateType.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("تنظیمات", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "بازگشت")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Text("نوع نمایش تاریخ", fontWeight = FontWeight.Bold)

            val options = listOf(
                DateType.SHAMSI to "شمسی (هجری شمسی)",
                DateType.MILADI to "میلادی",
                DateType.QAMARI to "قمری (تقریبی)"
            )

            options.forEach { (type, label) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = dateType == type,
                            onClick = { viewModel.setDateType(type) },
                            role = Role.RadioButton
                        )
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = dateType == type,
                        onClick = { viewModel.setDateType(type) }
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(label)
                }
            }

            Divider()

            Button(
                onClick = { viewModel.clearPriceUpdatedFlags() },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color.Black)
            ) {
                Text("پاک کردن اعلان قیمت‌های جدید")
            }

            Text(
                text = "این دکمه اعلان‌های «قیمت جدید» را از صفحه اصلی پاک می‌کند.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }
    }
}
// نیاز به ActivityResultLauncher برای انتخاب فایل دارد
// برای نسخه کامل‌تر بعداً می‌توانیم اضافه کنیم
