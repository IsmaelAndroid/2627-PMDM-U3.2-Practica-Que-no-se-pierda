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
 *  🟢 NIVEL VERDE · Copia, pega y mira qué cambia        (10 minutos)
 * ═══════════════════════════════════════════════════════════════════
 *  Una app de notas que no guarda nada. Hay que arreglar 5 cosas:
 *  cuatro de Room (la lista) y una de DataStore (la sesión).
 *
 *    1. Lee qué falla y ejecuta la app para verlo.
 *    2. Copia el código de la SOLUCIÓN (sin las barras //).
 *    3. Pégalo donde te dice, ejecuta y mira el Comprobador.
 */

// ───────────────────────────────────────────────────────────────────
//  🟢 1 · ENTIDAD (una clase = una tabla)
//  QUÉ FALLA: todas las notas tienen el id 0. La segunda choca con la
//             primera y la app se cerraría.
//  LA REGLA:  toda tabla necesita una clave que no se repita. Lo más
//             cómodo es que la numere la base de datos: 1, 2, 3…
//
//  ✅ SOLUCIÓN · cambia la línea del id por esta:
//
//    @PrimaryKey(autoGenerate = true) val id: Long = 0,
// ───────────────────────────────────────────────────────────────────
@Entity(tableName = "notas")
data class Nota(
    @PrimaryKey val id: Long = 0,
    val nombre: String,
)

/** Las consultas. Tú escribes la interfaz y Room hace el resto al compilar. */
@Dao
interface NotaDao {

    // ───────────────────────────────────────────────────────────────
    //  🟢 2 · LEER
    //  QUÉ FALLA: LIMIT 0 significa «ninguna fila»: la lista sale vacía.
    //  LA REGLA:  las lecturas devuelven un Flow, que avisa a la pantalla
    //             cada vez que cambia la tabla.
    //
    //  ✅ SOLUCIÓN · cambia la línea de @Query por esta:
    //
    //    @Query("SELECT * FROM notas ORDER BY id")
    // ───────────────────────────────────────────────────────────────
    @Query("SELECT * FROM notas LIMIT 0")
    fun observar(): Flow<List<Nota>>

    // ───────────────────────────────────────────────────────────────
    //  🟢 3 · INSERTAR
    //  QUÉ FALLA: insertar tiene las llaves vacías: no hace nada.
    //  LA REGLA:  con @Insert, Room escribe el código por ti. Es suspend
    //             para no bloquear la pantalla.
    //
    //  ✅ SOLUCIÓN · cambia la línea por estas dos (sin llaves al final):
    //
    //    @Insert
    //    suspend fun insertar(nota: Nota)
    // ───────────────────────────────────────────────────────────────
    suspend fun insertar(nota: Nota) { }

    // Esta ya está hecha
    @Query("DELETE FROM notas")
    suspend fun borrarTodo()
}

/** La base de datos: qué tablas tiene y qué consultas. Ya está hecha. */
@Database(entities = [Nota::class], version = 1, exportSchema = false)
abstract class VerdeDb : RoomDatabase() {
    abstract fun notas(): NotaDao
}

// ───────────────────────────────────────────────────────────────────
//  🟢 4 · BASE DE DATOS
//  QUÉ FALLA: está en memoria. Al cerrar la app, se pierde todo.
//  LA REGLA:  para que los datos duren, tienen que estar en un fichero
//             del móvil.
//
//  ✅ SOLUCIÓN · cambia la línea del return por esta:
//
//    return Room.databaseBuilder(ctx, VerdeDb::class.java, "notas.db").build()
//
//  Después inserta notas, pulsa «Cerrar la app del todo» y ábrela
//  otra vez: siguen ahí.
// ───────────────────────────────────────────────────────────────────
fun verdeCrearDb(ctx: Context): VerdeDb {
    return Room.inMemoryDatabaseBuilder(ctx, VerdeDb::class.java).build()
}

// El fichero de la sesión y la clave. Ya están hechos.
val Context.sesionVerde: DataStore<Preferences> by preferencesDataStore(name = "sesion_verde")
val claveVerde = stringPreferencesKey("usuario")

// ───────────────────────────────────────────────────────────────────
//  🟢 5 · SESIÓN CON DATASTORE
//  QUÉ FALLA: pulsas «Entrar» y sigue saliendo «sin iniciar».
//  LA REGLA:  Room es para muchas filas. Para un valor suelto se usa
//             DataStore, que guarda pares: clave y valor.
//
//  ✅ SOLUCIÓN · son dos cambios. Pega esta línea dentro de verdeEntrar:
//
//    almacen.edit { it[claveVerde] = usuario }
//
//  Y en verdeUsuario, cambia la línea del return por esta:
//
//    return almacen.data.map { it[claveVerde] }
// ───────────────────────────────────────────────────────────────────
suspend fun verdeEntrar(almacen: DataStore<Preferences>, usuario: String) {
    // pega aquí la línea
}

fun verdeUsuario(almacen: DataStore<Preferences>): Flow<String?> {
    return flowOf(null)
}
