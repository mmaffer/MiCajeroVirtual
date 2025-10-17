package com.example.micajerovirtual

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import com.example.micajerovirtual.ui.theme.MiCajeroVirtualTheme
import java.text.SimpleDateFormat
import java.util.*

data class Transaccion(
    val id: Int,
    val tipo: String,
    val monto: Double,
    val fecha: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MiCajeroVirtualTheme {
                CajeroVirtualApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CajeroVirtualApp() {
    var pantalla by remember { mutableStateOf("inicio") }
    var saldo by remember { mutableStateOf(5000.0) }
    var montoRetiro by remember { mutableStateOf("") }
    var montoDeposito by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }
    var transacciones by remember {
        mutableStateOf(listOf(Transaccion(1, "Depósito inicial", 5000.0, fechaActual())))
    }
    var mostrarMenu by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Mi Cajero Virtual",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    Box {
                        TextButton(onClick = { mostrarMenu = !mostrarMenu }) {
                            Text("⋮", color = Color.White, fontSize = 24.sp)
                        }
                        DropdownMenu(
                            expanded = mostrarMenu,
                            onDismissRequest = { mostrarMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Inicio") },
                                onClick = { pantalla = "inicio"; mostrarMenu = false }
                            )
                            DropdownMenuItem(
                                text = { Text("Operaciones") },
                                onClick = { pantalla = "operaciones"; mostrarMenu = false }
                            )
                            DropdownMenuItem(
                                text = { Text("Historial") },
                                onClick = { pantalla = "historial"; mostrarMenu = false }
                            )
                            DropdownMenuItem(
                                text = { Text("Acerca de") },
                                onClick = { pantalla = "acercade"; mostrarMenu = false }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1976D2)
                )
            )
        }
    ) { padding ->
        when (pantalla) {
            "inicio" -> PantallaInicio(
                saldo = saldo,
                onRetirar = { pantalla = "operaciones" },
                onDepositar = { pantalla = "operaciones" },
                modifier = Modifier.padding(padding)
            )

            "operaciones" -> PantallaOperaciones(
                saldo = saldo,
                montoRetiro = montoRetiro,
                montoDeposito = montoDeposito,
                mensaje = mensaje,
                onMontoRetiroChange = { montoRetiro = it },
                onMontoDepositoChange = { montoDeposito = it },
                onRetirar = {
                    val monto = montoRetiro.toDoubleOrNull()
                    if (monto == null || monto <= 0) {
                        mensaje = "Ingrese un monto válido"
                    } else if (monto > saldo) {
                        mensaje = "Saldo insuficiente"
                    } else {
                        saldo -= monto
                        transacciones = listOf(
                            Transaccion(transacciones.size + 1, "Retiro", monto, fechaActual())
                        ) + transacciones
                        mensaje = "Retiro exitoso. Nuevo saldo: S/ %.2f".format(saldo)
                        montoRetiro = ""
                    }
                },
                onDepositar = {
                    val monto = montoDeposito.toDoubleOrNull()
                    if (monto == null || monto <= 0) {
                        mensaje = "Ingrese un monto válido"
                    } else {
                        saldo += monto
                        transacciones = listOf(
                            Transaccion(transacciones.size + 1, "Depósito", monto, fechaActual())
                        ) + transacciones
                        mensaje = "Depósito exitoso. Nuevo saldo: S/ %.2f".format(saldo)
                        montoDeposito = ""
                    }
                },
                modifier = Modifier.padding(padding)
            )

            "historial" -> PantallaHistorial(
                transacciones = transacciones,
                modifier = Modifier.padding(padding)
            )

            "acercade" -> PantallaAcercaDe(
                modifier = Modifier.padding(padding)
            )
        }
    }
}

@Composable
fun PantallaInicio(
    saldo: Double,
    onRetirar: () -> Unit,
    onDepositar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Top, //
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Saldo actual", fontSize = 18.sp, fontWeight = FontWeight.Medium)
                Text("S/ %.2f".format(saldo), fontSize = 36.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        Button(onClick = onRetirar, modifier = Modifier.fillMaxWidth()) {
            Text("Retirar dinero")
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(onClick = onDepositar, modifier = Modifier.fillMaxWidth()) {
            Text("Depositar dinero")
        }
    }
}

@Composable
fun PantallaOperaciones(
    saldo: Double,
    montoRetiro: String,
    montoDeposito: String,
    mensaje: String,
    onMontoRetiroChange: (String) -> Unit,
    onMontoDepositoChange: (String) -> Unit,
    onRetirar: () -> Unit,
    onDepositar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Operaciones", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Saldo actual: S/ %.2f".format(saldo))

        // RETIROS
        Text("Retiros", fontWeight = FontWeight.Medium)
        OutlinedTextField(
            value = montoRetiro,
            onValueChange = onMontoRetiroChange,
            label = { Text("Monto a retirar") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = onRetirar, modifier = Modifier.fillMaxWidth()) {
            Text("Retirar")
        }

        // DEPÓSITOS
        Text("Depósitos", fontWeight = FontWeight.Medium)
        OutlinedTextField(
            value = montoDeposito,
            onValueChange = onMontoDepositoChange,
            label = { Text("Monto a depositar") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = onDepositar, modifier = Modifier.fillMaxWidth()) {
            Text("Depositar")
        }

        if (mensaje.isNotEmpty()) {
            Text(
                mensaje,
                color = if (mensaje.contains("✅")) Color(0xFF2E7D32) else Color.Red,
                modifier = Modifier.padding(top = 10.dp)
            )
        }
    }
}

@Composable
fun PantallaHistorial(
    transacciones: List<Transaccion>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text("Historial de transacciones", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        if (transacciones.isEmpty()) {
            Text("No hay transacciones registradas", color = Color.Gray)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(transacciones) { transaccion ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("${transaccion.tipo} - S/ %.2f".format(transaccion.monto))
                            Text(transaccion.fecha, color = Color.Gray, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PantallaAcercaDe(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Mi Cajero Virtual", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("Versión 1.0", color = Color.Gray)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "Simulador educativo desarrollado para el banco MaferBank.\nPermite aprender sobre depósitos, retiros y consultas de saldo usando Jetpack Compose.",
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

fun fechaActual(): String {
    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
    return sdf.format(Date())
}
