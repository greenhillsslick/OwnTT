package com.owntt.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.owntt.app.ui.feed.FeedScreen
import com.owntt.app.ui.feed.FeedViewModel
import com.owntt.app.ui.theme.OwnTTTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            OwnTTTheme {
                FeedScreen(
                    viewModel = viewModel<FeedViewModel>(),
                )
            }
        }
    }
}
