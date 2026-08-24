package com.ejemplo.leerqragenda

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ejemplo.leerqragenda.ui.BcpHomeScreen
import com.ejemplo.leerqragenda.ui.ContactosScreen
import com.ejemplo.leerqragenda.ui.CasiPagoScreen
import com.ejemplo.leerqragenda.ui.DetalleContactoScreen
import com.ejemplo.leerqragenda.ui.LoadingScreen
import com.ejemplo.leerqragenda.ui.PostPagoScreen
import com.ejemplo.leerqragenda.ui.ScannerScreen
import com.ejemplo.leerqragenda.data.ContactInfo
import com.ejemplo.leerqragenda.viewmodel.ContactosViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private var screen by mutableStateOf("home")
    private var selectedContacto by mutableStateOf<ContactInfo?>(null)
    private var montoSeleccionado by mutableStateOf("")
    private var permissionsGranted by mutableStateOf(false)

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        permissionsGranted = permissions.values.all { it }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val cameraGranted = ContextCompat.checkSelfPermission(
            this, Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        val contactsGranted = ContextCompat.checkSelfPermission(
            this, Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED

        permissionsGranted = cameraGranted && contactsGranted

        if (!permissionsGranted) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.CAMERA,
                    Manifest.permission.READ_CONTACTS
                )
            )
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                when (screen) {
                    "scanner" -> screen = "contactos"
                    "detalle" -> screen = "contactos"
                    "procesando" -> screen = "detalle"
                    "post_pago" -> screen = "detalle"
                    "casi_pago" -> screen = "contactos"
                    "contactos" -> screen = "home"
                }
            }
        })

        setContent {
            val contactosViewModel: ContactosViewModel = viewModel()

            when (screen) {
                "home" -> BcpHomeScreen(
                    onYapearClick = {
                        if (permissionsGranted) {
                            screen = "contactos"
                        } else {
                            permissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.CAMERA,
                                    Manifest.permission.READ_CONTACTS
                                )
                            )
                        }
                    }
                )
                "contactos" -> ContactosScreen(
                    viewModel = contactosViewModel,
                    onBack = { screen = "home" },
                    onQrScan = { screen = "scanner" },
                    onContactoClick = { contacto ->
                        selectedContacto = contacto
                        screen = "casi_pago"
                    }
                )
                "casi_pago" -> {
                    CasiPagoScreen(
                        onTap = { screen = "detalle" }
                    )
                }
                "detalle" -> {
                    selectedContacto?.let { contacto ->
                        DetalleContactoScreen(
                            contacto = contacto,
                            onPagarClick = { monto ->
                                montoSeleccionado = monto
                                screen = "procesando"
                            }
                        )
                    }
                }
                "procesando" -> {
                    LoadingScreen()
                    LaunchedEffect(Unit) {
                        delay(2000)
                        screen = "post_pago"
                    }
                }
                "post_pago" -> {
                    selectedContacto?.let { contacto ->
                        PostPagoScreen(contacto = contacto, monto = montoSeleccionado)
                    }
                }
                "scanner" -> ScannerScreen(
                    onQrScanned = { text ->
                        val resultados = contactosViewModel.buscarPorQrSync(text)
                        if (resultados.isNotEmpty()) {
                            selectedContacto = resultados.first()
                        } else {
                            selectedContacto = ContactInfo(name = text, phone = "", note = "")
                        }
                        screen = "detalle"
                    },
                    onBack = { screen = "contactos" }
                )
            }
        }
    }
}
