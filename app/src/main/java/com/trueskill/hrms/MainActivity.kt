package com.trueskill.hrms

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trueskill.hrms.core.navigation.AppNavGraph
import com.trueskill.hrms.core.navigation.RootViewModel
import com.trueskill.hrms.core.navigation.StartState
import com.trueskill.hrms.core.ui.theme.TrueSkillTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            TrueSkillTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val rootViewModel: RootViewModel = hiltViewModel()
                    val start by rootViewModel.startState.collectAsStateWithLifecycle()
                    when (start) {
                        StartState.LOADING -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
                        else -> AppNavGraph(startState = start)
                    }
                }
            }
        }
    }
}
