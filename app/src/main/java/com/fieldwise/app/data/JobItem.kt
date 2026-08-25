package com.fieldwise.app.data

data class JobItem(
    val id: String,
    val title: String,
    val timestamp: String,
    val location: String = "Site A-1",
    val status: String = "Verified"
)
