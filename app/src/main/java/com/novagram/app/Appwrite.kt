package com.novagram.app

import android.content.Context
import io.appwrite.Client

object Appwrite {
    const val PROJECT_ID = "6b34dc88001e3db49000"
    const val ENDPOINT = "https://fra.cloud.appwrite.io/v1"

    lateinit var client: Client
        private set

    fun init(context: Context) {
        client = Client(context.applicationContext)
            .setEndpoint(ENDPOINT)
            .setProject(PROJECT_ID)
    }
}