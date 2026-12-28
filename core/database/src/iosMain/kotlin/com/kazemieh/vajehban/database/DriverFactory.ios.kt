package com.kazemieh.vajehban.database

import app.cash.sqldelight.async.coroutines.synchronous
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import org.koin.core.scope.Scope

actual fun Scope.createVajehbanDriver(): SqlDriver = NativeSqliteDriver(
    schema = VajehbanDatabase.Schema.synchronous(),
    name = "vajehban_user.db",
)
