package com.goldmarket.app.ui.screens.settings

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Restoratio\n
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
    val message by viewModel.message.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    // ایجاد فایل پشتیبان
    val createBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let { viewModel.createBackup(it) }
    }

    // انتخاب فایل برای بازیابی
    val restoreBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let { viewModel.restoreBackup(it) }
    }

    // نمایش پیام
    message?.let { msg ->
        LaunchedEffect(msg) {
            // می‌توانی از Snackbar استفاده کنی
            viewModel.clearMessage()
        }
    }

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
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // بخش تاریخ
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
                        .padding(vertical = 6.dp),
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

            // بخش پشتیبان‌گیری
            Text("پشتیبان‌گیری و بازیابی", fontWeight = FontWeight.Bold)

            Button(
                onClick = {
                    val fileName = "GoldMarket_Backup_${System.currentTimeMillis()}.json"
                    createBackupLauncher.launch(fileName)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldPrimary,
                    contentColor = Color.Black
                ),
                enabled = !isLoading
            ) {
                Icon(Icons.Default.Backup, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("ایجاد فایل پشتیبان")
            }

            OutlinedButton(
                onClick = {
                    restoreBackupLauncher.launch(arrayOf("application/json", "*/*"))
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                enabled = !isLoading
            ) {
                Icon(Icons.Default.Restore, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("بازیابی از فایل")
            }

            if (isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Text("در حال پردازش...", color = Color.Gray)
            }

            message?.let {
                Text(it, color = if (it.contains("موفقیت")) Color(0xFF2E7D32) else Color.Red)
            }

            Divider()

            // پاک کردن اعلان قیمت
            Button(
                onClick = { viewModel.clearPriceUpdatedFlags() },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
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
