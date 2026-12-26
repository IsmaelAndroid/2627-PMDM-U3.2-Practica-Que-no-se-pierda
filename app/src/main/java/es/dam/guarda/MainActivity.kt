package es.dam.guarda

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.map

/*
 * Las tres pestañas de la práctica. NO hace falta tocar este fichero.
 * Tu trabajo está en Nivel1Verde.kt, Nivel2Amarillo.kt y Nivel3Rojo.kt.
 */
private val niveles = listOf(
    Nivel(
        "🟢 Verde", "Notas", listOf("Llamar al dentista", "Regar las plantas", "Estudiar Room"),
        "notas", "notas.db", VerdeDb::class.java, ::verdeCrearDb,
        observar = { db -> db.notas().observar().map { filas -> filas.map { Fila(it.id, it.nombre) } } },
        insertar = { db, nombre -> db.notas().insertar(Nota(nombre = nombre)) },
        borrarTodo = { db -> db.notas().borrarTodo() },
        sesion = { it.sesionVerde }, entrar = ::verdeEntrar, usuario = ::verdeUsuario,
    ),
    Nivel(
        "🟡 Amarillo", "Lista de la compra", listOf("Pan", "Leche", "Tomates"),
        "productos", "compra.db", AmarilloDb::class.java, ::amarilloCrearDb,
        observar = { db -> db.productos().observar().map { filas -> filas.map { Fila(it.id, it.nombre) } } },
        insertar = { db, nombre -> db.productos().insertar(Producto(nombre = nombre)) },
        borrarTodo = { db -> db.productos().borrarTodo() },
        sesion = { it.sesionAmarillo }, entrar = ::amarilloEntrar, usuario = ::amarilloUsuario,
    ),
    Nivel(
        "🔴 Rojo", "Biblioteca", listOf("Don Quijote", "La Celestina", "Platero y yo"),
        "libros", "biblioteca.db", RojoDb::class.java, ::rojoCrearDb,
        observar = { db -> db.libros().observar().map { filas -> filas.map { Fila(it.id, it.nombre) } } },
        insertar = { db, nombre -> db.libros().insertar(Libro(nombre = nombre)) },
        borrarTodo = { db -> db.libros().borrarTodo() },
        sesion = { it.sesionRojo }, entrar = ::rojoEntrar, usuario = ::rojoUsuario,
    ),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { MaterialTheme { AppGuarda() } }
    }
}

@Composable
fun AppGuarda() {
    var elegido by rememberSaveable { mutableIntStateOf(0) }
    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.safeDrawingPadding()) {
            PrimaryTabRow(selectedTabIndex = elegido) {
                niveles.forEachIndexed { i, nivel ->
                    Tab(selected = elegido == i, onClick = { elegido = i }, text = { Text(nivel.nombre) })
                }
            }
            key(elegido) {
                Column(
                    Modifier.verticalScroll(rememberScrollState()).padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Comprobador(niveles[elegido])
                    PantallaApp(niveles[elegido])
                }
            }
        }
    }
}
