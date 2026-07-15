package com.ejemplo.leerqragenda

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ejemplo.leerqragenda.ui.BcpHomeScreen
import com.ejemplo.leerqragenda.ui.ContactosScreen
import com.ejemplo.leerqragenda.ui.DetalleContactoScreen
import com.ejemplo.leerqragenda.ui.ScannerScreen
import com.ejemplo.leerqragenda.data.ContactInfo
import com.ejemplo.leerqragenda.viewmodel.ContactosViewModel

class MainActivity : ComponentActivity() {

    private var screen by mutableStateOf("home")
    private var selectedContacto by mutableStateOf<ContactInfo?>(null)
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
                        screen = "detalle"
                    }
                )
                "detalle" -> {
                    selectedContacto?.let { contacto ->
                        DetalleContactoScreen(contacto = contacto)
                    }
                }
                "scanner" -> ScannerScreen(
                    onQrScanned = { text ->
                        contactosViewModel.buscarPorQr(text)
                        screen = "contactos"
                    },
                    onBack = { screen = "contactos" }
                )
            }
        }
    }
}
