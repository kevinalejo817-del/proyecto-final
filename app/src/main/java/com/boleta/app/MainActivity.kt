package com.boleta.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.boleta.app.ui.common.ViewModelFactory
import com.boleta.app.ui.navigation.BoletaNavGraph
import com.boleta.app.ui.theme.BoletaEscolarTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as BoletaApplication).container
        val factory = ViewModelFactory(container)

        // Si ya hay un token guardado, la app arranca directo en la boleta;
        // si no, arranca en el login. El interceptor se encarga de invalidar
        // la sesión automáticamente si el token ya no es válido (401).
        val startAtLogin = !container.tokenManager.isLoggedIn.value

        setContent {
            BoletaEscolarTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    BoletaApp(factory = factory, startAtLogin = startAtLogin)
                }
            }
        }
    }
}

@Composable
fun BoletaApp(factory: ViewModelFactory, startAtLogin: Boolean) {
    BoletaNavGraph(factory = factory, startAtLogin = startAtLogin)
}
