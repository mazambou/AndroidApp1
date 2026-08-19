package com.example.androidapp1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.androidapp1.screens.HomeScreen
import com.example.androidapp1.ui.theme.AndroidApp1Theme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            AndroidApp1Theme {
                HomeScreen()
            }
        }
    }
}