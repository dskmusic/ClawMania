package com.dskmusic.clawmania.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "owned")
data class OwnedPrize(
    @PrimaryKey val prizeId: String,
    val count: Int,
    val shiny: Int,
    val firstAt: Long,
    val lastAt: Long,
    val favorite: Boolean = false,
)

@Entity(tableName = "history")
data class HistoryEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ts: Long,
    val machineId: String,
    val mode: String,
    val prizeId: String?,
    val shiny: Boolean,
    val coins: Int,
    val custom: Boolean,
)

@Entity(tableName = "custom_prizes")
data class CustomPrize(
    @PrimaryKey val id: String,
    val name: String,
    val message: String,
    val shape: String,
    val frame: Int,
    val size: Float,
    val weight: Float,
    val photo: String,
    val color: Int,
    val createdAt: Long,
)

@Entity(tableName = "custom_machines")
data class CustomMachine(
    @PrimaryKey val id: String,
    val name: String,
    val json: String,
    val updatedAt: Long,
)

@Entity(tableName = "stats")
data class Stat(@PrimaryKey val key: String, val value: Long)

@Entity(tableName = "showcase")
data class ShowcaseSlot(@PrimaryKey val slot: Int, val prizeId: String)

@Dao
interface OwnedDao {
    @Query("SELECT * FROM owned") fun observeAll(): Flow<List<OwnedPrize>>
    @Query("SELECT * FROM owned") suspend fun all(): List<OwnedPrize>
    @Query("SELECT * FROM owned WHERE prizeId = :id") suspend fun get(id: String): OwnedPrize?
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun put(o: OwnedPrize)
    @Query("UPDATE owned SET favorite = :fav WHERE prizeId = :id") suspend fun setFavorite(id: String, fav: Boolean)
    @Query("DELETE FROM owned") suspend fun clear()
    @Query("DELETE FROM owned WHERE prizeId = :id") suspend fun delete(id: String)
}

@Dao
interface HistoryDao {
    @Insert suspend fun add(h: HistoryEntry)
    @Query("SELECT * FROM history ORDER BY ts DESC LIMIT :n") fun observeRecent(n: Int): Flow<List<HistoryEntry>>
    @Query("SELECT * FROM history ORDER BY ts DESC") suspend fun all(): List<HistoryEntry>
    @Query("DELETE FROM history") suspend fun clear()
}

@Dao
interface CustomPrizeDao {
    @Query("SELECT * FROM custom_prizes ORDER BY createdAt DESC") fun observeAll(): Flow<List<CustomPrize>>
    @Query("SELECT * FROM custom_prizes") suspend fun all(): List<CustomPrize>
    @Query("SELECT * FROM custom_prizes WHERE id = :id") suspend fun get(id: String): CustomPrize?
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun put(p: CustomPrize)
    @Query("DELETE FROM custom_prizes WHERE id = :id") suspend fun delete(id: String)
    @Query("DELETE FROM custom_prizes") suspend fun clear()
}

@Dao
interface CustomMachineDao {
    @Query("SELECT * FROM custom_machines ORDER BY updatedAt DESC") fun observeAll(): Flow<List<CustomMachine>>
    @Query("SELECT * FROM custom_machines") suspend fun all(): List<CustomMachine>
    @Query("SELECT * FROM custom_machines WHERE id = :id") suspend fun get(id: String): CustomMachine?
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun put(m: CustomMachine)
    @Query("DELETE FROM custom_machines WHERE id = :id") suspend fun delete(id: String)
    @Query("DELETE FROM custom_machines") suspend fun clear()
}

@Dao
interface StatDao {
    @Query("SELECT value FROM stats WHERE `key` = :k") suspend fun get(k: String): Long?
    @Query("SELECT value FROM stats WHERE `key` = :k") fun observe(k: String): Flow<Long?>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun put(s: Stat)
    @Query("SELECT * FROM stats") fun observeAll(): Flow<List<Stat>>
    @Query("SELECT * FROM stats") suspend fun all(): List<Stat>
    @Query("DELETE FROM stats") suspend fun clear()
}

@Dao
interface ShowcaseDao {
    @Query("SELECT * FROM showcase") fun observeAll(): Flow<List<ShowcaseSlot>>
    @Query("SELECT * FROM showcase") suspend fun all(): List<ShowcaseSlot>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun put(s: ShowcaseSlot)
    @Query("DELETE FROM showcase WHERE slot = :slot") suspend fun delete(slot: Int)
    @Query("DELETE FROM showcase WHERE prizeId = :id") suspend fun deletePrize(id: String)
    @Query("DELETE FROM showcase") suspend fun clear()
}

/** Migraciones futuras: añadir aqui un Migration(1, 2) por cada cambio de esquema (los esquemas se exportan a app/schemas). */
object Migrations {
    val ALL: Array<Migration> = arrayOf()
}

@Database(
    entities = [OwnedPrize::class, HistoryEntry::class, CustomPrize::class, CustomMachine::class, Stat::class, ShowcaseSlot::class],
    version = 1,
    exportSchema = true,
)
abstract class AppDb : RoomDatabase() {
    abstract fun owned(): OwnedDao
    abstract fun history(): HistoryDao
    abstract fun customPrizes(): CustomPrizeDao
    abstract fun customMachines(): CustomMachineDao
    abstract fun stats(): StatDao
    abstract fun showcase(): ShowcaseDao

    companion object {
        fun create(ctx: Context): AppDb =
            Room.databaseBuilder(ctx.applicationContext, AppDb::class.java, "clawmania.db")
                .addMigrations(*Migrations.ALL)
                .build()
    }
}
