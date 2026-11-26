package com.example.profildeveloppeur

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.profildeveloppeur.data.SampleProfiles
import com.example.profildeveloppeur.ui.profile.ProfileScreen
import com.example.profildeveloppeur.ui.theme.ProfilDeveloppeurTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Le thème suit automatiquement le mode clair / sombre du système.
            ProfilDeveloppeurTheme {
                ProfileScreen(
                    profile = SampleProfiles.fullStack,
                    onContactClick = {
                        // Pas de vraie action : on pourrait ouvrir l'application mail ici.
                    },
                    onPortfolioClick = {
                        // Pas de vraie action : on pourrait ouvrir le portfolio dans le navigateur.
                    },
                    onDownloadCvClick = {
                        // Pas de vraie action : on pourrait télécharger le CV en PDF.
                    }
                )
            }
        }
    }
}
