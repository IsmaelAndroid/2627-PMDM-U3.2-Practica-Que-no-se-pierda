package es.dam.guarda

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File

/*
 * Prueba tu código con una base de datos y una sesión de mentira: no toca tus datos.
 * NO hace falta tocar este fichero.
 */

private data class Resultado(val nombre: String, val bien: Boolean, val detalle: String)

private fun <D : RoomDatabase> D.numero(consulta: String): Int =
    openHelper.writableDatabase.query(consulta).use { it.moveToFirst(); it.getInt(0) }

private suspend fun <D : RoomDatabase> revisarRoom(nivel: Nivel<D>, ctx: Context): List<Resultado> {
    fun nueva() = Room.inMemoryDatabaseBuilder(ctx, nivel.clase).build()

    val db = nueva()
    val autonumera = db.numero("SELECT COUNT(*) FROM sqlite_master WHERE name = '${nivel.tabla}' AND sql LIKE '%AUTOINCREMENT%'") == 1
    db.openHelper.writableDatabase.execSQL("INSERT INTO ${nivel.tabla} (id, nombre) VALUES (1, 'A'), (2, 'B')")
    val leidas = nivel.observar(db).first().map { it.nombre }
    db.close()

    val otra = nueva()
    nivel.insertar(otra, "Prueba")
    val insertadas = otra.numero("SELECT COUNT(*) FROM ${nivel.tabla} WHERE nombre = 'Prueba'")
    otra.close()

    val tuya = nivel.crearDb(ctx)
    val enDisco = tuya.openHelper.databaseName
    tuya.close()

    return listOf(
        Resultado("1 · Entidad", autonumera, "todas las filas tendrían el id 0: falta que se numeren solas"),
        Resultado("2 · Leer", leidas == listOf("A", "B"), "hay 2 filas guardadas y tu consulta devuelve ${leidas.size}"),
        Resultado("3 · Insertar", insertadas == 1, "la fila no llega a la tabla"),
        Resultado("4 · Base de datos", enDisco == nivel.fichero,
            if (enDisco == null) "está en memoria: se pierde al cerrar la app" else "el fichero se tiene que llamar ${nivel.fichero}"),
    )
}

private suspend fun revisarSesion(nivel: Nivel<*>, ctx: Context): Resultado {
    val fichero = File(ctx.cacheDir, "prueba-${System.nanoTime()}.preferences_pb")
    val alcance = CoroutineScope(Dispatchers.IO + SupervisorJob())
    val almacen = PreferenceDataStoreFactory.create(scope = alcance) { fichero }
    nivel.entrar(almacen, "prueba")
    val guardado = "prueba" in almacen.data.first().asMap().values
    val leido = nivel.usuario(almacen).first()
    alcance.cancel()
    fichero.delete()
    return Resultado("5 · Sesión", guardado && leido == "prueba",
        if (!guardado) "entrar no guarda el usuario" else "se guarda, pero no se lee")
}

@Composable
fun Comprobador(nivel: Nivel<*>) {
    val ctx = LocalContext.current.applicationContext
    val resultados by produceState<List<Resultado>?>(null) {
        value = withContext(Dispatchers.IO) { revisarRoom(nivel, ctx) + revisarSesion(nivel, ctx) }
    }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            val lista = resultados
            if (lista == null) {
                Text("Comprobador: probando…", style = MaterialTheme.typography.titleMedium)
            } else {
                Text("Comprobador: ${lista.count { it.bien }} de 5", style = MaterialTheme.typography.titleMedium)
                lista.forEach {
                    Text((if (it.bien) "✅ " else "❌ ") + it.nombre)
                    if (!it.bien) Text(it.detalle, Modifier.padding(start = 26.dp), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
