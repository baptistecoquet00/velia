package com.velia.velia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.velia.velia.core.navigation.VeliaNavHost
import com.velia.velia.core.theme.VeliaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VeliaTheme { VeliaNavHost() }
        }
    }
}
