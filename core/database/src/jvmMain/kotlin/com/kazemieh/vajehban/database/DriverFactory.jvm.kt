package com.kazemieh.vajehban.database

import app.cash.sqldelight.async.coroutines.synchronous
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import org.koin.core.scope.Scope
import java.io.File

actual fun Scope.createVajehbanDriver(): SqlDriver {
    val dbFile = File(System.getProperty("user.home"), ".vajehban/vajehban_user.db")
    dbFile.parentFile?.mkdirs()
    return JdbcSqliteDriver("jdbc:sqlite:${dbFile.absolutePath}").also { driver ->
        val schema = VajehbanDatabase.Schema.synchronous()
        val hasWordTable = driver.executeQuery(
            identifier = null,
            sql = "SELECT COUNT(*) FROM sqlite_master WHERE type='table' AND name='word'",
            mapper = { cursor ->
                val count = if (cursor.next().value) cursor.getLong(0) ?: 0L else 0L
                QueryResult.Value(count > 0L)
            },
            parameters = 0,
        ).value
        if (!hasWordTable) {
            schema.create(driver)
            driver.execute(null, "PRAGMA user_version = ${schema.version}", 0)
        }
    }
}
