package com.modrinth.companion

import android.app.Application
import com.modrinth.companion.data.auth.TokenManager
import com.modrinth.companion.data.network.NetworkModule
import com.modrinth.companion.data.repository.ModrinthRepository

class ModrinthApplication : Application() {

    lateinit var repository: ModrinthRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val tokenManager = TokenManager(this)
        repository = ModrinthRepository(NetworkModule.api, tokenManager)
    }
}
