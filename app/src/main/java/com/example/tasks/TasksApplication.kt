package com.example.tasks

import android.app.Application
import com.example.tasks.data.AppContainer
import com.example.tasks.data.DefaultAppContainer

class TasksApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}