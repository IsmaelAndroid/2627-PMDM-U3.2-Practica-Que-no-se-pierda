package es.dam.guarda

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/* ═══════════════════════════════════════════════════════════════════
 *  🟡 NIVEL AMARILLO · Sigue los pasos                   (15 minutos)
 * ═══════════════════════════════════════════════════════════════════
 *  Las mismas 5 cosas en una lista de la compra.
 *  Ahora no tienes la solución, sino LOS PASOS para llegar a ella.
 *  Si te atascas, mira cómo quedó el mismo número en el nivel verde.
 */

// ───────────────────────────────────────────────────────────────────
//  🟡 1 · ENTIDAD
//  PASOS:
//    1. Detrás de @PrimaryKey, abre un paréntesis.
//    2. Dentro, escribe autoGenerate = true
// ───────────────────────────────────────────────────────────────────
@Entity(tableName = "productos")
data class Producto(
    @PrimaryKey val id: Long = 0,
    val nombre: String,
)

/** Las consultas. Tú escribes la interfaz y Room hace el resto al compilar. */
@Dao
interface ProductoDao {

    // ───────────────────────────────────────────────────────────────
    //  🟡 2 · LEER
    //  PASOS:
    //    1. En la consulta, borra LIMIT 0
    //    2. En su sitio, pide que salgan ordenados por id: ORDER BY id
    // ───────────────────────────────────────────────────────────────
    @Query("SELECT * FROM productos LIMIT 0")
    fun observar(): Flow<List<Producto>>

    // ───────────────────────────────────────────────────────────────
    //  🟡 3 · INSERTAR
    //  PASOS:
    //    1. Borra las llaves { } del final.
    //    2. En la línea de encima, escribe @Insert
    // ───────────────────────────────────────────────────────────────
    suspend fun insertar(producto: Producto) { }

    // Esta ya está hecha
    @Query("DELETE FROM productos")
    suspend fun borrarTodo()
}

/** La base de datos: qué tablas tiene y qué consultas. Ya está hecha. */
@Database(entities = [Producto::class], version = 1, exportSchema = false)
abstract class AmarilloDb : RoomDatabase() {
    abstract fun productos(): ProductoDao
}

// ───────────────────────────────────────────────────────────────────
//  🟡 4 · BASE DE DATOS
//  PASOS:
//    1. Cambia inMemoryDatabaseBuilder por databaseBuilder
//    2. Dentro del paréntesis, detrás de ::class.java, pon una coma y el
//       nombre del fichero entre comillas: compra.db
//    Pruébalo: inserta, cierra la app del todo y ábrela otra vez.
// ───────────────────────────────────────────────────────────────────
fun amarilloCrearDb(ctx: Context): AmarilloDb {
    return Room.inMemoryDatabaseBuilder(ctx, AmarilloDb::class.java).build()
}

// El fichero de la sesión y la clave. Ya están hechos.
val Context.sesionAmarillo: DataStore<Preferences> by preferencesDataStore(name = "sesion_amarillo")
val claveAmarillo = stringPreferencesKey("usuario")

// ───────────────────────────────────────────────────────────────────
//  🟡 5 · SESIÓN CON DATASTORE
//  PASOS:
//    1. En amarilloEntrar, escribe almacen.edit { }
//    2. Entre las llaves, guarda el valor: it[claveAmarillo] = usuario
//    3. En amarilloUsuario, borra flowOf(null) y escribe
//       almacen.data.map { }
//    4. Entre las llaves, lee el valor: it[claveAmarillo]
// ───────────────────────────────────────────────────────────────────
suspend fun amarilloEntrar(almacen: DataStore<Preferences>, usuario: String) {
    // ✍️ escribe aquí tu línea
}

fun amarilloUsuario(almacen: DataStore<Preferences>): Flow<String?> {
    return flowOf(null)
}
