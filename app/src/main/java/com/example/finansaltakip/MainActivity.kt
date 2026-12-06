package com.example.finansaltakip

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.finansaltakip.ui.theme.FinansalTakipTheme
import com.example.finansaltakip.uix.Acilis
import com.example.finansaltakip.viewmodel.FinansViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: FinansViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FinansalTakipTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Acilis(viewModel=viewModel,modifier= Modifier.padding(innerPadding))

                }
            }
        }
    }
}




