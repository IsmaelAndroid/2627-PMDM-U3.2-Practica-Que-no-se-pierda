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
 *  🔴 NIVEL ROJO · Escríbelo tú                          (20 minutos)
 * ═══════════════════════════════════════════════════════════════════
 *  Las mismas 5 cosas en una biblioteca. Ahora solo tienes PISTAS.
 *
 *  ✍️ Escribe el código a mano, letra a letra: sin copiar y pegar.
 *  Donde pone «borra esta línea», bórrala entera y escribe la tuya.
 */

// ───────────────────────────────────────────────────────────────────
//  🔴 1 · ENTIDAD
//  💡 PISTA: ¿quién tiene que poner el número: tú o la base de datos?
//  💡 PISTA: se le dice a @PrimaryKey, entre paréntesis.
// ───────────────────────────────────────────────────────────────────
@Entity(tableName = "libros")
data class Libro(
    @PrimaryKey val id: Long = 0, // ✍️ borra esta línea
    val nombre: String,
)

/** Las consultas. Tú escribes la interfaz y Room hace el resto al compilar. */
@Dao
interface LibroDao {

    // ───────────────────────────────────────────────────────────────
    //  🔴 2 · LEER
    //  💡 PISTA: es una consulta SQL: todos los libros, ordenados por id.
    //  💡 PISTA: ¿qué hace LIMIT 0?
    // ───────────────────────────────────────────────────────────────
    @Query("SELECT * FROM libros LIMIT 0") // ✍️ borra esta línea
    fun observar(): Flow<List<Libro>>

    // ───────────────────────────────────────────────────────────────
    //  🔴 3 · INSERTAR
    //  💡 PISTA: no escribas SQL: hay una anotación que lo hace por ti.
    //  💡 PISTA: Room pone el código, así que sobran las llaves.
    // ───────────────────────────────────────────────────────────────
    suspend fun insertar(libro: Libro) { } // ✍️ borra esta línea

    // Esta ya está hecha
    @Query("DELETE FROM libros")
    suspend fun borrarTodo()
}

/** La base de datos: qué tablas tiene y qué consultas. Ya está hecha. */
@Database(entities = [Libro::class], version = 1, exportSchema = false)
abstract class RojoDb : RoomDatabase() {
    abstract fun libros(): LibroDao
}

// ───────────────────────────────────────────────────────────────────
//  🔴 4 · BASE DE DATOS
//  El fichero se tiene que llamar biblioteca.db
//  💡 PISTA: ahora está «in memory». ¿Dónde tiene que estar?
//  💡 PISTA: hace falta un dato más que antes: el nombre del fichero.
// ───────────────────────────────────────────────────────────────────
fun rojoCrearDb(ctx: Context): RojoDb {
    return Room.inMemoryDatabaseBuilder(ctx, RojoDb::class.java).build() // ✍️ borra esta línea
}

// El fichero de la sesión y la clave. Ya están hechos.
val Context.sesionRojo: DataStore<Preferences> by preferencesDataStore(name = "sesion_rojo")
val claveRojo = stringPreferencesKey("usuario")

// ───────────────────────────────────────────────────────────────────
//  🔴 5 · SESIÓN CON DATASTORE
//  💡 PISTA: son dos líneas: una guarda y la otra lee.
//  💡 PISTA: para guardar se usa edit; para leer, data y map.
//  💡 PISTA: en las dos, it[ ] con la clave dentro.
// ───────────────────────────────────────────────────────────────────
suspend fun rojoEntrar(almacen: DataStore<Preferences>, usuario: String) {
    // ✍️ escribe aquí tu línea
}

fun rojoUsuario(almacen: DataStore<Preferences>): Flow<String?> {
    return flowOf(null) // ✍️ borra esta línea
}
