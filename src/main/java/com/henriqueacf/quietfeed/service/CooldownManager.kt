package com.henriqueacf.quietfeed.service

import android.os.SystemClock

class CooldownManager(private val windowMs: Long) {
    // Long.MIN_VALUE/2 em vez de 0L: uptime baixo logo após o boot daria "não pronto".
    private var last = Long.MIN_VALUE / 2

    fun ready(): Boolean = SystemClock.uptimeMillis() - last >= windowMs

    fun mark() {
        last = SystemClock.uptimeMillis()
    }
}
