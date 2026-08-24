package com.ejemplo.leerqragenda.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ejemplo.leerqragenda.R
import com.ejemplo.leerqragenda.data.ContactInfo

@Composable
fun DetalleContactoScreen(contacto: ContactInfo, onPagarClick: (String) -> Unit = { _ -> }) {
    var montoTexto by remember { mutableStateOf("") }
    var isEditing by remember { mutableStateOf(false) }
    var montoInput by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(isEditing) {
        if (!isEditing && montoInput.isNotEmpty()) {
            montoTexto = montoInput
        }
    }

    if (isEditing) {
        LaunchedEffect(Unit) {
            focusRequester.requestFocus()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val screenWidth = maxWidth
        val screenHeight = maxHeight

        Image(
            painter = painterResource(id = R.drawable.pre_pago),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )

        Text(
            text = contacto.name.take(2).uppercase(),
            fontSize = 12.sp,
            fontWeight = FontWeight.W400,
            color = Color.White,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = screenHeight * 0.105f)
        )

        Text(
            text = contacto.name,
            fontSize = 16.sp,
            fontWeight = FontWeight.W400,
            color = Color.Black,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = screenHeight * 0.165f)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .align(Alignment.TopStart)
                    .offset(x = screenWidth * 0.04f, y = screenHeight * 0.355f)
        ) {
                Text(
                    text = "S/ ",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.W400,
                    color = Color(0xFF002A8D)
                )
                if (isEditing) {
                    OutlinedTextField(
                        value = montoInput,
                        onValueChange = { montoInput = it },
                        placeholder = { Text("0.00", color = Color.Gray, fontSize = 36.sp) },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                montoTexto = montoInput
                                isEditing = false
                                focusManager.clearFocus()
                            }
                        ),
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(
                            fontSize = 36.sp,
                            fontWeight = FontWeight.W400,
                            color = Color(0xFF002A8D)
                        ),
                        modifier = Modifier
                            .width(screenWidth * 0.50f)
                            .focusRequester(focusRequester),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = Color.Transparent,
                            focusedBorderColor = Color.Transparent,
                            cursorColor = Color(0xFF002A8D)
                        )
                    )
                } else {
                    Text(
                        text = if (montoTexto.isNotEmpty()) montoTexto else "0.00",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.W400,
                        color = if (montoTexto.isNotEmpty()) Color(0xFF002A8D) else Color.Gray,
                    modifier = Modifier.clickable {
                        montoInput = montoTexto
                        isEditing = true
                    }
                )
            }
        }

        Button(
            onClick = {
                if (montoTexto.isNotEmpty()) {
                    onPagarClick(montoTexto)
                }
            },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = screenHeight * 0.88f)
                .width(screenWidth * 0.55f)
                .height(screenHeight * 0.06f),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent
            ),
            shape = RoundedCornerShape(25.dp)
        ) {}
    }
}
