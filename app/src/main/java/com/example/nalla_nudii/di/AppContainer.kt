package com.example.nalla_nudii.di

import android.content.Context
import com.example.nalla_nudii.data.AppDatabase
import com.example.nalla_nudii.data.NallaNudiRepository
import com.example.nalla_nudii.data.SettingsStore
import com.example.nalla_nudii.network.ClaudeApiClient
import com.example.nalla_nudii.network.NetworkMonitor

class AppContainer(context: Context) {
    private val db = AppDatabase.getInstance(context)
    private val monitor = NetworkMonitor(context)
    private val claude = ClaudeApiClient()
    val repository = NallaNudiRepository(db.termDao(), db.savedTermDao(), claude, monitor)
    val settingsStore = SettingsStore(context)
}
