package es.dam.guarda

import android.app.Activity
import android.database.sqlite.SQLiteConstraintException
import android.os.Process
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.launch

/*
 * La pantalla: observa la base de datos y la sesión, y se redibuja sola cuando cambian.
 * NO hace falta tocar este fichero, pero míralo: aquí se usa tu código.
 */
@Composable
fun PantallaApp(nivel: Nivel<*>) {
    OutlinedCard(Modifier.fillMaxWidth(), colors = CardDefaults.outlinedCardColors(containerColor = Color.White)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(nivel.app, style = MaterialTheme.typography.titleLarge)
            Sesion(nivel)
            HorizontalDivider()
            Tabla(nivel)
            HorizontalDivider()
            CerrarDelTodo()
        }
    }
}

@Composable
private fun Sesion(nivel: Nivel<*>) {
    val almacen = nivel.sesion(LocalContext.current)
    val lectura = remember { nivel.usuario(almacen) }
    val usuario by lectura.collectAsState(initial = null)
    val alcance = rememberCoroutineScope()
    Text("Sesión: ${usuario ?: "sin iniciar"}", style = MaterialTheme.typography.titleMedium)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { alcance.launch { nivel.entrar(almacen, "nerea") } }) { Text("Entrar") }
        OutlinedButton(onClick = { alcance.launch { almacen.edit { it.clear() } } }) { Text("Salir") }
    }
}

@Composable
private fun <D : androidx.room.RoomDatabase> Tabla(nivel: Nivel<D>) {
    val ctx = LocalContext.current
    val base by produceState<Nivel<D>.Abierta?>(null) { value = nivel.abrir(ctx) }
    val abierta = base ?: return
    val filas by abierta.filas.collectAsState(initial = emptyList())
    var fallo by remember { mutableStateOf("") }
    val alcance = rememberCoroutineScope()

    Text("Filas en la lista: ${filas.size}", style = MaterialTheme.typography.titleMedium)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = {
            alcance.launch {
                fallo = ""
                try {
                    abierta.insertar(nivel.ejemplos[filas.size % nivel.ejemplos.size])
                } catch (e: SQLiteConstraintException) {
                    fallo = "💥 Ya hay una fila con ese id. La app se habría cerrado."
                }
            }
        }) { Text("Insertar") }
        OutlinedButton(onClick = { alcance.launch { fallo = ""; abierta.borrarTodo() } }) { Text("Borrar todo") }
    }
    if (fallo.isNotEmpty()) Text(fallo, color = MaterialTheme.colorScheme.error)
    filas.forEach { Text("${it.id} · ${it.nombre}") }
}

/** Mata la app de verdad. Al abrirla otra vez, solo queda lo que estaba en disco. */
@Composable
private fun CerrarDelTodo() {
    val actividad: Activity? = LocalActivity.current
    FilledTonalButton(
        onClick = {
            actividad?.finishAndRemoveTask()
            Process.killProcess(Process.myPid())
        },
        Modifier.fillMaxWidth(),
    ) { Text("Cerrar la app del todo") }
}
