package com.allahhafiz.quran
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.allahhafiz.quran.ui.navigation.AllahHafizNavHost
import com.allahhafiz.quran.ui.theme.AllahHafizTheme
import dagger.hilt.android.AndroidEntryPoint
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { AllahHafizTheme { AllahHafizNavHost() } }
    }
}
