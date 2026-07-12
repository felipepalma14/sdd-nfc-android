package com.felipepalma14.tap2transfer

import android.util.Log
import io.mockk.every
import io.mockk.mockkStatic

fun mockLog() {
    mockkStatic(Log::class)

    every { Log.v(any(), any()) } returns 0
    every { Log.d(any(), any()) } returns 0
    every { Log.i(any(), any()) } returns 0

    every { Log.w(any(), any<String>()) } returns 0
    every { Log.e(any(), any<String>()) } returns 0
    every { Log.e(any(), any<String>(), any()) } returns 0
}
