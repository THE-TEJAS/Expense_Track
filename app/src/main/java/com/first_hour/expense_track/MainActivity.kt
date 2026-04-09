package com.first_hour.expense_track

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.first_hour.expense_track.ui.theme.Expense_TrackTheme
import com.first_hour.expense_track.viewmodel.AppViewModel
import com.google.firebase.FirebaseApp

class MainActivity : ComponentActivity() {
    private val viewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)
        enableEdgeToEdge()
        setContent {
            Expense_TrackTheme {
                AppRoot(viewModel = viewModel)
            }
        }
    }
}
