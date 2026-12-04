package com.yohai.mycoffee.database

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.Update
import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

enum class ProcessMethod {
    WASHED,
    NATURAL,
    HONEY,
    WET_HONEY,
    ANAEROBIC,
    OTHER,
}

@Entity
data class CoffeeStock(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val roaster: String,
    val roastDate: LocalDate,
    val openDate: LocalDate?,
    val finishDate: LocalDate?,
    val state: CoffeeState,
    val size: Double,
    val remainingWeight: Double? = null,
    val rating: Int? = null,
    val origin: String? = null,
    val process: ProcessMethod? = null,
    val tastingNotes: String? = null,
    val height: Int? = null,
    val species: String? = null,
)

enum class CoffeeState {
    NEW,
    OPEN,
    FINISHED,
}

enum class BrewMethod {
    POUR_OVER,
    ESPRESSO,
    FRENCH_PRESS,
    AEROPRESS,
    MOKA_POT,
    COLD_BREW,
    DRIP,
    OTHER,
}

@Entity
data class BrewRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val coffeeStockId: Long,
    val date: LocalDate,
    val method: BrewMethod,
    val dose: Double,
    val brewTime: Int, // in seconds
    val yield: Double?, // in grams
    val notes: String?,
    val tastingNotes: String? = null,
    val tastingTags: String? = null,
    val whatWentWell: String? = null,
    val whatToImprove: String? = null,
    val wouldMakeAgain: Boolean? = null,
)

@Entity
data class BrewRecipe(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val method: BrewMethod,
    val dose: Double,
    val yield: Double?,
    val brewTime: Int,
    val waterTemperature: Double?,
    val notes: String?,
)

@Entity
data class Settings(
    @PrimaryKey val id: Int = 1,
    val useGrams: Boolean = true,
    val defaultBagSize: Double = 340.0,
    val darkMode: Boolean? = null,
    val defaultBrewMethod: BrewMethod = BrewMethod.ESPRESSO,
    val defaultBrewDose: Double = 18.0,
    val defaultBrewYield: Double = 36.0,
) {
    companion object {
        val DEFAULT = Settings()
    }
}

@Dao
interface BrewDao {
    @Query("SELECT * FROM BrewRecord ORDER BY date DESC")
    fun getAllBrews(): Flow<List<BrewRecord>>

    @Query("SELECT * FROM BrewRecord WHERE coffeeStockId = :coffeeStockId ORDER BY date DESC")
    fun getBrewsForCoffee(coffeeStockId: Long): Flow<List<BrewRecord>>

    @Query("SELECT * FROM BrewRecord ORDER BY id")
    suspend fun getAllBrewsOnce(): List<BrewRecord>

    @Query("SELECT * FROM BrewRecord WHERE id = :id")
    suspend fun getBrewById(id: Long): BrewRecord?

    @Insert
    suspend fun insertBrew(brew: BrewRecord): Long

    @Update
    suspend fun updateBrew(brew: BrewRecord)

    @Delete
    suspend fun deleteBrew(brew: BrewRecord)

    @Query("DELETE FROM BrewRecord WHERE id = :id")
    suspend fun deleteBrewById(id: Long)

    @Query("DELETE FROM BrewRecord WHERE coffeeStockId = :coffeeStockId")
    suspend fun deleteBrewsForCoffee(coffeeStockId: Long)

    @Query("DELETE FROM BrewRecord")
    suspend fun deleteAllBrews()
}

@Dao
interface CoffeeDao {
    @Query("SELECT * FROM CoffeeStock")
    fun getAllStock(): Flow<List<CoffeeStock>>

    @Query("SELECT * FROM CoffeeStock ORDER BY id")
    suspend fun getAllStockOnce(): List<CoffeeStock>

    @Query("SELECT * FROM CoffeeStock WHERE id = :id")
    suspend fun getStockById(id: Long): CoffeeStock?

    @Insert
    suspend fun insertStock(stock: CoffeeStock): Long

    @Update
    suspend fun updateStock(stock: CoffeeStock)

    @Delete
    suspend fun deleteStock(stock: CoffeeStock)

    @Query("DELETE FROM CoffeeStock WHERE id = :id")
    suspend fun deleteStockById(id: Long)

    @Query("DELETE FROM CoffeeStock")
    suspend fun deleteAllStock()
}

@Dao
interface SettingsDao {
    @Query("SELECT * FROM Settings WHERE id = 1")
    fun getSettings(): Flow<Settings?>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSettings(settings: Settings)

    // Settings always has one row; replace also handles the first-save startup race.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateSettings(settings: Settings)
}

@Dao
interface RecipeDao {
    @Query("SELECT * FROM BrewRecipe ORDER BY name COLLATE NOCASE")
    fun getAllRecipes(): Flow<List<BrewRecipe>>

    @Insert suspend fun insertRecipe(recipe: BrewRecipe)

    @Update suspend fun updateRecipe(recipe: BrewRecipe)

    @Delete suspend fun deleteRecipe(recipe: BrewRecipe)
}

@Database(entities = [CoffeeStock::class, BrewRecord::class, BrewRecipe::class, Settings::class], version = 7)
@TypeConverters(Converters::class)
abstract class CoffeeDatabase : RoomDatabase() {
    abstract fun coffeeDao(): CoffeeDao

    abstract fun brewDao(): BrewDao

    abstract fun settingsDao(): SettingsDao

    abstract fun recipeDao(): RecipeDao
}

class Converters {
    @TypeConverter
    fun fromTimestamp(value: String?): LocalDate? = value?.let { LocalDate.parse(it) }

    @TypeConverter
    fun dateToTimestamp(date: LocalDate?): String? = date?.toString()

    @TypeConverter
    fun fromBrewMethod(value: BrewMethod?): String? = value?.name

    @TypeConverter
    fun toBrewMethod(value: String?): BrewMethod? = value?.let { BrewMethod.valueOf(it) }

    @TypeConverter
    fun fromProcessMethod(value: String?): ProcessMethod? = value?.let { ProcessMethod.valueOf(it) }

    @TypeConverter
    fun toProcessMethod(value: ProcessMethod?): String? = value?.name
}

private val MIGRATION_3_4 =
    object : Migration(3, 4) {
        override fun migrate(connection: SQLiteConnection) {
            for (sql in listOf(
                "ALTER TABLE CoffeeStock ADD COLUMN height INTEGER DEFAULT NULL",
                "ALTER TABLE CoffeeStock ADD COLUMN species TEXT DEFAULT NULL",
            )) {
                val stmt = connection.prepare(sql)
                try {
                    stmt.step()
                } finally {
                    stmt.close()
                }
            }
        }
    }

private val MIGRATION_4_5 =
    object : Migration(4, 5) {
        override fun migrate(connection: SQLiteConnection) {
            val stmt =
                connection.prepare(
                    """CREATE TABLE IF NOT EXISTS Settings (
                id INTEGER NOT NULL PRIMARY KEY,
                useGrams INTEGER NOT NULL,
                defaultBagSize REAL NOT NULL,
                darkMode INTEGER NOT NULL,
                defaultBrewMethod TEXT NOT NULL,
                defaultBrewDose REAL NOT NULL,
                defaultBrewYield REAL NOT NULL
            )""",
                )
            try {
                stmt.step()
            } finally {
                stmt.close()
            }
        }
    }

private val MIGRATION_5_6 =
    object : Migration(5, 6) {
        override fun migrate(connection: SQLiteConnection) {
            listOf("tastingNotes", "tastingTags", "whatWentWell", "whatToImprove").forEach { column ->
                val stmt = connection.prepare("ALTER TABLE BrewRecord ADD COLUMN $column TEXT DEFAULT NULL")
                try {
                    stmt.step()
                } finally {
                    stmt.close()
                }
            }
            val stmt = connection.prepare("ALTER TABLE BrewRecord ADD COLUMN wouldMakeAgain INTEGER DEFAULT NULL")
            try {
                stmt.step()
            } finally {
                stmt.close()
            }
            val recipeStmt =
                connection.prepare(
                    "CREATE TABLE IF NOT EXISTS BrewRecipe (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL, method TEXT NOT NULL, dose REAL NOT NULL, yield REAL, brewTime INTEGER NOT NULL, waterTemperature REAL, notes TEXT)",
                )
            try {
                recipeStmt.step()
            } finally {
                recipeStmt.close()
            }
        }
    }

private val MIGRATION_6_7 =
    object : Migration(6, 7) {
        override fun migrate(connection: SQLiteConnection) {
            val create =
                connection.prepare(
                    """CREATE TABLE Settings_new (
                id INTEGER NOT NULL PRIMARY KEY,
                useGrams INTEGER NOT NULL,
                defaultBagSize REAL NOT NULL,
                darkMode INTEGER,
                defaultBrewMethod TEXT NOT NULL,
                defaultBrewDose REAL NOT NULL,
                defaultBrewYield REAL NOT NULL
            )""",
                )
            try {
                create.step()
            } finally {
                create.close()
            }

            val copy =
                connection.prepare(
                    """INSERT INTO Settings_new
                SELECT id, useGrams, defaultBagSize, darkMode,
                    defaultBrewMethod, defaultBrewDose, defaultBrewYield
                FROM Settings""",
                )
            try {
                copy.step()
            } finally {
                copy.close()
            }

            for (sql in listOf("DROP TABLE Settings", "ALTER TABLE Settings_new RENAME TO Settings")) {
                val stmt = connection.prepare(sql)
                try {
                    stmt.step()
                } finally {
                    stmt.close()
                }
            }
        }
    }

fun getRoomDatabase(builder: RoomDatabase.Builder<CoffeeDatabase>): CoffeeDatabase = builder
    .addMigrations(MIGRATION_3_4)
    .addMigrations(MIGRATION_4_5)
    .addMigrations(MIGRATION_5_6)
    .addMigrations(MIGRATION_6_7)
    .setDriver(BundledSQLiteDriver())
    .build()
