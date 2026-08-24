package com.ejemplo.leerqragenda.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import com.ejemplo.leerqragenda.R
import com.ejemplo.leerqragenda.data.ContactInfo
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun PostPagoScreen(contacto: ContactInfo, monto: String) {
    val fechaHora = remember {
        val calendario = Calendar.getInstance()
        val dias = arrayOf("domingo", "lunes", "martes", "miércoles", "jueves", "viernes", "sábado")
        val meses = arrayOf("enero", "febrero", "marzo", "abril", "mayo", "junio",
            "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre")

        val diaSemana = dias[calendario.get(Calendar.DAY_OF_WEEK) - 1]
        val dia = calendario.get(Calendar.DAY_OF_MONTH)
        val mes = meses[calendario.get(Calendar.MONTH)]
        val anio = calendario.get(Calendar.YEAR)

        val horaFormato = SimpleDateFormat("hh:mm a", Locale("es"))
        val hora = horaFormato.format(calendario.time).lowercase()

        "$diaSemana $dia de $mes $anio - $hora"
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val screenWidth = maxWidth
        val screenHeight = maxHeight

        Image(
            painter = painterResource(id = R.drawable.post_pago),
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
                .align(Alignment.TopEnd)
                .offset(x = -screenWidth * 0.04f, y = screenHeight * 0.38f)
        )

        Text(
            text = contacto.name,
            fontSize = 16.sp,
            fontWeight = FontWeight.W400,
            color = Color(0xFF3d6178),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = -screenWidth * 0.04f, y = screenHeight * 0.38f)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = screenHeight * 0.20f)
        ) {
            Text(
                text = "S/ ",
                fontSize = 40.sp,
                fontWeight = FontWeight.W400,
                color = Color(0xFF002A8D)
            )
            Text(
                text = if (monto.isNotEmpty()) monto else "0.00",
                fontSize = 40.sp,
                fontWeight = FontWeight.W400,
                color = if (monto.isNotEmpty()) Color(0xFF002A8D) else Color.Gray
            )
        }

        Text(
            text = fechaHora,
            fontSize = 14.sp,
            fontWeight = FontWeight.W400,
            color = Color.Black,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = screenHeight * 0.26f)
        )
    }
}
