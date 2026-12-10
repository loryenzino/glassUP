package it.loren.didupglass

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import it.loren.didupglass.core.AppViewModel
import it.loren.didupglass.core.Notifiche
import it.loren.didupglass.ui.AppRoot

class MainActivity : ComponentActivity() {

    private val permessoNotifiche = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* qualunque sia l'esito, l'app funziona lo stesso */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Notifiche.creaCanale(this)
        chiediPermessoNotifiche()
        setContent {
            val vm: AppViewModel = viewModel()
            AppRoot(vm = vm, systemDark = isSystemInDarkTheme())
        }
    }

    private fun chiediPermessoNotifiche() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val concesso = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
        if (!concesso) permessoNotifiche.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
}
