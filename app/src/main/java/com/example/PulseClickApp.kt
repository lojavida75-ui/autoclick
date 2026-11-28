package com.example

import android.app.Application
import com.example.data.local.PulseDatabase
import com.example.data.preferences.SettingsDataStore
import com.example.data.repository.ProfileRepository
import com.example.engine.OverlayEngineBridge

class PulseClickApp : Application() {

    val database: PulseDatabase by lazy { PulseDatabase.getInstance(this) }
    val profileRepository: ProfileRepository by lazy { ProfileRepository(database.profileDao()) }
    val settingsDataStore: SettingsDataStore by lazy { SettingsDataStore(this) }
    val engineBridge: OverlayEngineBridge by lazy { OverlayEngineBridge }

    override fun onCreate() {
        super.onCreate()
        OverlayEngineBridge.initializeDefaults()
    }
}
