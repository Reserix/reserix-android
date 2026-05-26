package com.athenialabs.reserix

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.athenialabs.reserix.app.AppNavigation
import com.athenialabs.reserix.ui.theme.ReserixTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            ReserixTheme {

                AppNavigation()
            }
        }
    }
}