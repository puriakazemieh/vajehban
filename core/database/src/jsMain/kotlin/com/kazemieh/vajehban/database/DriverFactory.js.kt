package com.kazemieh.vajehban.database

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.worker.WebWorkerDriver
import org.koin.core.scope.Scope
import org.w3c.dom.Worker

private lateinit var initializedDriver: SqlDriver

suspend fun prepareWebDatabase() {
    if (::initializedDriver.isInitialized) return
    val worker = Worker(js("""new URL("./webdb.js", import.meta.url)"""))
    val driver = WebWorkerDriver(worker)
    try {
        val version = driver.executeQuery(null, "PRAGMA user_version", { cursor ->
            QueryResult.AsyncValue {
                check(cursor.next().await())
                requireNotNull(cursor.getLong(0))
            }
        }, 0).await()
        val schema = VajehbanDatabase.Schema
        check(version <= schema.version)
        if (version < schema.version) {
            driver.execute(null, "BEGIN TRANSACTION", 0).await()
            if (version == 0L) schema.create(driver).await()
            else schema.migrate(driver, version, schema.version).await()
            driver.execute(null, "PRAGMA user_version = ${schema.version}", 0).await()
            driver.execute(null, "COMMIT", 0).await()
        }
        initializedDriver = driver
    } catch (failure: Throwable) {
        worker.terminate()
        throw failure
    }
}

actual fun Scope.createVajehbanDriver(): SqlDriver = initializedDriver
