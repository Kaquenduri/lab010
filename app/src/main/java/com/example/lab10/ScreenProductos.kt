package com.example.lab10

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.lab10.data.PlantaApiService
import com.example.lab10.data.PlantaModel
import kotlinx.coroutines.delay
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// -----------------------------------------------------------------------------
// LISTADO DE PLANTAS
// -----------------------------------------------------------------------------
@Composable
fun ContenidoPlantasListado(navController: NavHostController, servicio: PlantaApiService) {
    var listaPlantas: SnapshotStateList<PlantaModel> = remember { mutableStateListOf() }

    LaunchedEffect(Unit) {
        val listado = servicio.selectPlantas()
        listado.forEach { listaPlantas.add(it) }
    }

    LazyColumn {
        item {
            Row(
                modifier = Modifier.fillParentMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Nombre", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.weight(0.3f))
                Text("Tipo", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.weight(0.2f))
                Text("Familia", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.weight(0.2f))
                Text("Acción", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.weight(0.3f))
            }
        }

        items(listaPlantas) { item ->
            Row(
                modifier = Modifier
                    .padding(start = 8.dp, top = 4.dp, bottom = 4.dp)
                    .fillParentMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(item.nombreCientifico, modifier = Modifier.weight(0.3f))
                Text(item.tipo, modifier = Modifier.weight(0.2f))
                Text(item.familia, modifier = Modifier.weight(0.2f))
                Row(modifier = Modifier.weight(0.3f)) {
                    IconButton(onClick = {
                        navController.navigate("plantaVer/${item.id}")
                    }) {
                        Icon(Icons.Outlined.Edit, contentDescription = "Editar")
                    }
                    IconButton(onClick = {
                        navController.navigate("plantaDel/${item.id}")
                    }) {
                        Icon(Icons.Outlined.Delete, contentDescription = "Eliminar")
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// FORMULARIO NUEVO / EDITAR PLANTA
// -----------------------------------------------------------------------------
@Composable
fun ContenidoPlantaEditar(
    navController: NavHostController,
    servicio: PlantaApiService,
    idPlanta: Int? = null
) {
    var id by remember { mutableIntStateOf(0) }
    var nombreCientifico by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf("") }
    var familia by remember { mutableStateOf("") }
    var grabar by remember { mutableStateOf(false) }


    LaunchedEffect(Unit) {
        val objPlanta = servicio.selectPlantas(idPlanta.toString())
        delay(100)
        id = (objPlanta.body()?.id ?: "") as Int
        nombreCientifico = objPlanta.body()?.nombreCientifico ?: ""
        nombre = objPlanta.body()?.nombre ?: ""
        descripcion = objPlanta.body()?.descripcion ?: ""
        tipo = objPlanta.body()?.tipo ?: ""
        familia = objPlanta.body()?.familia ?: ""
    }


    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        TextField(
            value = id.toString(),
            onValueChange = { },
            label = { Text("ID (solo lectura)") },
            readOnly = true,
            singleLine = true
        )
        TextField(value = nombreCientifico, onValueChange = { nombreCientifico = it }, label = { Text("Nombre científico") })
        TextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre común") })
        TextField(value = descripcion, onValueChange = { descripcion = it }, label = { Text("Descripción") })
        TextField(value = tipo, onValueChange = { tipo = it }, label = { Text("Tipo") })
        TextField(value = familia, onValueChange = { familia = it }, label = { Text("Familia") })
        Button(onClick = { grabar = true }, modifier = Modifier.padding(top = 10.dp)) {
            Text("Guardar", fontSize = 16.sp)
        }
    }

    if (grabar) {
        val planta = PlantaModel(
            nombreCientifico = nombreCientifico,
            nombre = nombre,
            descripcion = descripcion,
            tipo = tipo,
            familia = familia,
            id = id
        )

        LaunchedEffect(Unit) {
            if (idPlanta == 0)
                servicio.insertPlantas(planta)
            else
                servicio.updatePlantas(idPlanta.toString(), planta)
        }
        grabar = false
        navController.navigate("plantas")
    }
}

// -----------------------------------------------------------------------------
// CONFIRMAR ELIMINACIÓN
// -----------------------------------------------------------------------------
@Composable
fun ContenidoPlantaEliminar(navController: NavHostController, servicio: PlantaApiService, nombreCientifico: Int) {
    var showDialog by remember { mutableStateOf(true) }
    var borrar by remember { mutableStateOf(false) }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Confirmar eliminación") },
            text = { Text("¿Está seguro de eliminar esta planta?") },
            confirmButton = {
                Button(onClick = {
                    showDialog = false
                    borrar = true
                }) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                Button(onClick = {
                    showDialog = false
                    navController.navigate("plantas")
                }) { Text("Cancelar") }
            }
        )
    }

    if (borrar) {
        LaunchedEffect(Unit) {
            servicio.deletePlantas(nombreCientifico.toString())
            borrar = false
            navController.navigate("plantas")
        }
    }
}

// -----------------------------------------------------------------------------
// ESTRUCTURA PRINCIPAL DE LA APP
// -----------------------------------------------------------------------------
@Composable
fun PlantasApp(navController: NavHostController) {
    val urlBase = "http://10.0.2.2:8000/"
    val retrofit = Retrofit.Builder().baseUrl(urlBase)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val servicio = retrofit.create(PlantaApiService::class.java)

    Scaffold(
        modifier = Modifier.padding(top = 40.dp),
        topBar = { BarraSuperiorPlantas() },
        bottomBar = { BarraInferiorPlantas(navController) },
        floatingActionButton = { BotonFABPlanta(navController) },
        content = { pv -> ContenidoPlanta(pv, navController, servicio) }
    )
}

// -----------------------------------------------------------------------------
// BOTÓN FLOTANTE
// -----------------------------------------------------------------------------
@Composable
fun BotonFABPlanta(navController: NavHostController) {
    val cbeState by navController.currentBackStackEntryAsState()
    val rutaActual = cbeState?.destination?.route
    if (rutaActual == "plantas") {
        FloatingActionButton(
            containerColor = Color(0xFF4CAF50),
            contentColor = Color.White,
            onClick = { navController.navigate("plantaNueva") }
        ) { Icon(Icons.Filled.Add, contentDescription = "Añadir planta") }
    }
}

// -----------------------------------------------------------------------------
// BARRA SUPERIOR / INFERIOR
// -----------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraSuperiorPlantas() {
    CenterAlignedTopAppBar(
        title = { Text("APP DE PLANTAS", color = Color.White, fontWeight = FontWeight.Bold) },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color(0xFF388E3C))
    )
}

@Composable
fun BarraInferiorPlantas(navController: NavHostController) {
    NavigationBar(containerColor = Color.LightGray) {
        NavigationBarItem(
            icon = { Icon(Icons.Outlined.Home, contentDescription = "Inicio") },
            label = { Text("Inicio") },
            selected = navController.currentDestination?.route == "inicio",
            onClick = { navController.navigate("inicio") }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Outlined.Favorite, contentDescription = "Plantas") },
            label = { Text("Plantas") },
            selected = navController.currentDestination?.route == "plantas",
            onClick = { navController.navigate("plantas") }
        )
    }
}

// -----------------------------------------------------------------------------
// NAVEGACIÓN PRINCIPAL
// -----------------------------------------------------------------------------
@Composable
fun ContenidoPlanta(
    pv: PaddingValues,
    navController: NavHostController,
    servicio: PlantaApiService
) {
    Box(modifier = Modifier.fillMaxSize().padding(pv)) {
        NavHost(navController = navController, startDestination = "plantas") {
            composable("plantas") { ContenidoPlantasListado(navController, servicio) }
            composable("plantaNueva") { ContenidoPlantaEditar(navController, servicio, null) }
            composable("plantaVer/{nombre}", arguments = listOf(navArgument("nombre") { type = NavType.IntType })) {
                ContenidoPlantaEditar(navController, servicio, it.arguments!!.getInt("nombre"))
            }
            composable("plantaDel/{nombre}", arguments = listOf(navArgument("nombre") { type = NavType.IntType })) {
                ContenidoPlantaEliminar(navController, servicio, it.arguments!!.getInt("nombre")!!)
            }
        }
    }
}
