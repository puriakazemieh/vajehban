package com.kazemieh.vajehban.audio

import org.koin.core.scope.Scope

actual fun Scope.createLessonAudioPlayer(): LessonAudioPlayer = UnavailableLessonAudioPlayer
