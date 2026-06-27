package com.example.homeworkapp

import android.app.Application
import com.example.homeworkapp.data.api.ServiceCreator

class HomeworkApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        ServiceCreator.init("https://api.example.com/")
    }
}
