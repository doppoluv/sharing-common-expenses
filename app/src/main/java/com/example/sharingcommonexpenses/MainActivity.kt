package com.example.sharingcommonexpenses

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.sharingcommonexpenses.ui.SharingExpensesApp
import com.example.sharingcommonexpenses.ui.theme.SharingCommonExpensesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SharingCommonExpensesTheme {
                SharingExpensesApp()
            }
        }
    }
}
