package com.example.profildeveloppeur

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.profildeveloppeur.ui.profile.ProfileContainer
import com.example.profildeveloppeur.ui.theme.ProfilDeveloppeurTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Le thème suit automatiquement le mode clair / sombre du système.
            ProfilDeveloppeurTheme {
                // Le container récupère le ViewModel et alimente l'écran stateless.
                ProfileContainer()
            }
        }
    }
}
