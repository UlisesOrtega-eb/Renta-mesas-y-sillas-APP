package edu.itvo.rentamesasysillas.presentation.ui.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import edu.itvo.rentamesasysillas.domain.model.Mobiliario
import edu.itvo.rentamesasysillas.domain.model.Movimiento
import edu.itvo.rentamesasysillas.presentation.viewmodel.InventarioViewModel
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.launch

@Composable
fun HomeScreen() {
    val navController = rememberNavController()
    val viewModel: InventarioViewModel = hiltViewModel()

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                NavigationBarItem(
                    icon = { Icon(Icons.Default.List, contentDescription = null) },
                    label = { Text("Catálogo") },
                    selected = currentRoute == "catalogo",
                    onClick = { navController.navigate("catalogo") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.DateRange, contentDescription = null) },
                    label = { Text("Activos/Historial") },
                    selected = currentRoute == "historial",
                    onClick = { navController.navigate("historial") }
                )
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "catalogo",
            modifier = Modifier.padding(padding)
        ) {
            composable("catalogo") {
                PantallaCatalogo(navController, viewModel)
            }

            composable("rentar/{idMobiliario}") { backStackEntry ->
                val idStr = backStackEntry.arguments?.getString("idMobiliario")
                val id = idStr?.toIntOrNull() ?: 0
                val inventario by viewModel.catalogoState.collectAsStateWithLifecycle()
                val item = inventario.find { it.id == id }

                if (item != null) {
                    PantallaFormularioRenta(item, navController, viewModel)
                } else {
                    Text("Error: Producto no encontrado")
                }
            }

            composable("historial") {
                PantallaHistorial(viewModel)
            }
        }
    }
}

@Composable
fun PantallaCatalogo(navController: NavController, viewModel: InventarioViewModel) {
    val inventario by viewModel.catalogoState.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Agregar")
            }
        }
    ) { p ->
        LazyColumn(modifier = Modifier.padding(p).padding(16.dp)) {
            item {
                Text("Mis Productos", style = MaterialTheme.typography.headlineMedium)
                Text("Toca un producto para rentarlo o apartarlo", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Spacer(modifier = Modifier.height(16.dp))
            }
            items(inventario) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .clickable { navController.navigate("rentar/${item.id}") },
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(item.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Badge(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                                Text("Total Físico: ${item.cantidadTotal}")
                            }
                        }
                        Text(item.descripcion, style = MaterialTheme.typography.bodyMedium)
                        Text(item.tipo, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    }
                }
            }
        }

        if (showAddDialog) {
            DialogAgregarMobiliario(
                onDismiss = { showAddDialog = false },
                onConfirm = { nombre, tipo, desc, total ->
                    viewModel.agregarMobiliario(nombre, tipo, desc, total)
                    showAddDialog = false
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaFormularioRenta(
    mobiliario: Mobiliario,
    navController: NavController,
    viewModel: InventarioViewModel
) {
    var cliente by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var cantidadStr by remember { mutableStateOf("") }
    var esApartado by remember { mutableStateOf(false) }

    val dateRangePickerState = rememberDateRangePickerState()
    var showDatePicker by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(title = { Text("Nueva Transacción") }, navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, "Atrás")
                }
            })
        }
    ) { p ->
        Column(
            modifier = Modifier
                .padding(p)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text("Producto: ${mobiliario.nombre}", style = MaterialTheme.typography.headlineSmall)
            Text(mobiliario.descripcion, style = MaterialTheme.typography.bodyMedium)
            Divider(Modifier.padding(vertical = 8.dp))

            OutlinedTextField(
                value = cliente,
                onValueChange = { cliente = it },
                label = { Text("Nombre del Cliente") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = telefono,
                onValueChange = { telefono = it },
                label = { Text("Teléfono") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))

            Text("Período de uso:", fontWeight = FontWeight.Bold)
            OutlinedButton(
                onClick = { showDatePicker = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                val inicio = dateRangePickerState.selectedStartDateMillis
                val fin = dateRangePickerState.selectedEndDateMillis
                if (inicio != null && fin != null) {
                    Text("${formatoFecha(inicio)}  al  ${formatoFecha(fin)}")
                } else {
                    Text("Seleccionar Fechas (Toca aquí)")
                }
            }

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = cantidadStr,
                onValueChange = { if (it.all { c -> c.isDigit() }) cantidadStr = it },
                label = { Text("Cantidad a llevar") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            // Checkbox Apartado
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = esApartado, onCheckedChange = { esApartado = it })
                Text("Es solo un Apartado (Reserva)")
            }

            Spacer(Modifier.height(24.dp))

            Button(
                modifier = Modifier.fillMaxWidth().height(50.dp),
                onClick = {
                    val inicio = dateRangePickerState.selectedStartDateMillis
                    val fin = dateRangePickerState.selectedEndDateMillis
                    val cant = cantidadStr.toIntOrNull() ?: 0

                    if (inicio != null && fin != null && cant > 0 && cliente.isNotEmpty()) {
                        viewModel.registrarRentaOApartado(
                            mobiliario = mobiliario,
                            cliente = cliente,
                            telefono = telefono,
                            inicio = inicio,
                            fin = fin,
                            cantidadSolicitada = cant,
                            esApartado = esApartado,
                            onSuccess = {
                                navController.popBackStack()
                            },
                            onError = { mensajeError ->
                                scope.launch {
                                    snackbarHostState.showSnackbar(mensajeError)
                                }
                            }
                        )
                    } else {
                        scope.launch {
                            snackbarHostState.showSnackbar("Por favor llena todos los campos y selecciona fechas.")
                        }
                    }
                }
            ) {
                Text("Confirmar Transacción")
            }
        }

        if (showDatePicker) {
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = { showDatePicker = false }) { Text("Aceptar") }
                }
            ) {
                DateRangePicker(state = dateRangePickerState)
            }
        }
    }
}

@Composable
fun PantallaHistorial(viewModel: InventarioViewModel) {
    val movimientos by viewModel.movimientosActivosState.collectAsStateWithLifecycle()

    LazyColumn(modifier = Modifier.padding(16.dp)) {
        item {
            Text("Rentas y Apartados Activos", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))
        }

        if (movimientos.isEmpty()) {
            item { Text("No hay nada rentado ni apartado actualmente.") }
        }

        items(movimientos) { mov ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (mov.tipo == "RENTA") Color(0xFFFFEBEE) else Color(0xFFE3F2FD) // Rojo suave vs Azul suave
                ),
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text(mov.clienteNombre, fontWeight = FontWeight.Bold)
                        Text(mov.tipo, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                    Text("Tel: ${mov.clienteTelefono}")
                    Text("Fechas: ${formatoFecha(mov.fechaInicio)} - ${formatoFecha(mov.fechaFin)}")
                    Text("Lleva: ${mov.cantidad} unidades (ID Prod: ${mov.mobiliarioId})") // Aquí podrías mostrar nombre si ajustas la entidad

                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { viewModel.finalizarMovimiento(mov.id) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
                    ) {
                        Text("Devolver / Finalizar")
                    }
                }
            }
        }
    }
}


@Composable
fun DialogAgregarMobiliario(onDismiss: () -> Unit, onConfirm: (String, String, String, Int) -> Unit) {
    var nombre by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf("Mesa") }
    var desc by remember { mutableStateOf("") }
    var total by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nuevo Mobiliario") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre") })
                OutlinedTextField(value = tipo, onValueChange = { tipo = it }, label = { Text("Tipo") })
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Descripción") })
                OutlinedTextField(value = total, onValueChange = { if(it.all{c->c.isDigit()}) total=it }, label = { Text("Cantidad Total") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            }
        },
        confirmButton = {
            Button(onClick = { if(nombre.isNotEmpty() && total.isNotEmpty()) onConfirm(nombre, tipo, desc, total.toInt()) }) {
                Text("Guardar")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

fun formatoFecha(millis: Long): String {
    val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    return formatter.format(Date(millis))
}