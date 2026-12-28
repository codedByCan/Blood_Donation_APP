package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.ViewModelProvider
import com.example.ui.MainApp
import com.example.ui.theme.KanBagisiTheme
import com.example.ui.viewmodel.BloodDonationViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
            navigationBarStyle = SystemBarStyle.light(Color.White.toArgb(), Color.White.toArgb())
        )
        val appContainer = AppContainer(applicationContext)
        val viewModel = ViewModelProvider(
            this,
            BloodDonationViewModel.factory(appContainer.repository)
        )[BloodDonationViewModel::class.java]

        setContent {
            KanBagisiTheme(darkTheme = false) {
                MainApp(viewModel = viewModel)
            }
        }
    }
}
