package com.mindmatrix.gramayatri

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.mindmatrix.gramayatri.ui.GramaYatriApp
import com.mindmatrix.gramayatri.ui.theme.GramaYatriTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GramaYatriTheme {
                GramaYatriApp()
            }
        }
    }
}
