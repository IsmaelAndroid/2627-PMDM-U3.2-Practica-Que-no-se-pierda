package es.dam.guarda

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.room.RoomDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

/*
 * Piezas comunes a los tres niveles. NO hace falta tocar este fichero.
 */

/** Una fila de la tabla, para pintarla. */
data class Fila(val id: Long, val nombre: String)

/** Un nivel de la práctica: una app pequeña y las cinco cosas que escribes tú. */
class Nivel<D : RoomDatabase>(
    val nombre: String,
    val app: String,
    val ejemplos: List<String>,
    val tabla: String,
    val fichero: String,
    val clase: Class<D>,
    val crearDb: (Context) -> D,
    val observar: (D) -> Flow<List<Fila>>,
    val insertar: suspend (D, String) -> Unit,
    val borrarTodo: suspend (D) -> Unit,
    val sesion: (Context) -> DataStore<Preferences>,
    val entrar: suspend (DataStore<Preferences>, String) -> Unit,
    val usuario: (DataStore<Preferences>) -> Flow<String?>,
) {
    /** La base de datos ya abierta, con lo que puede hacer la pantalla. */
    inner class Abierta(private val db: D) {
        val filas: Flow<List<Fila>> = observar(db)
        suspend fun insertar(nombre: String) = insertar(db, nombre)
        suspend fun borrarTodo() = borrarTodo(db)
    }

    @Volatile private var instancia: Abierta? = null

    /** Una sola instancia en toda la app (singleton): se crea la primera vez y se reutiliza. */
    suspend fun abrir(ctx: Context): Abierta = withContext(Dispatchers.IO) {
        instancia ?: synchronized(this@Nivel) {
            instancia ?: Abierta(crearYProbar(ctx.applicationContext)).also { instancia = it }
        }
    }

    private fun crearYProbar(ctx: Context): D {
        val db = crearDb(ctx)
        try {
            db.openHelper.writableDatabase
            return db
        } catch (e: IllegalStateException) {
            // Has cambiado la tabla y la base guardada es de antes. Aquí se borra y se empieza de cero.
            // En una app de verdad, NUNCA: se sube la versión y se escribe una migración.
            db.close()
            ctx.deleteDatabase(fichero)
            return crearDb(ctx)
        }
    }
}
