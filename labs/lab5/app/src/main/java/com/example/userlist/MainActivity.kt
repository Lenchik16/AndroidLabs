package com.example.userlist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.userlist.ui.UsersScreen
import com.example.userlist.ui.UsersViewModel
import com.example.userlist.ui.theme.UserListTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UserListTheme {
                val viewModel: UsersViewModel = viewModel()
                UsersScreen(viewModel = viewModel)
            }
        }
    }
}
