package com.akane.avmoney

import android.app.Application
import com.akane.avmoney.service.WaitingRoomNotifier

class AvMoneyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        WaitingRoomNotifier.ensureChannel(this)
    }
}
