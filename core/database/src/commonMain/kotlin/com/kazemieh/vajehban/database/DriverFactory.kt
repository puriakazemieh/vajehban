package com.kazemieh.vajehban.database

import app.cash.sqldelight.db.SqlDriver
import org.koin.core.scope.Scope

expect fun Scope.createVajehbanDriver(): SqlDriver
