package com.example.kutirakone.data

data class Fabric(
    val id: String = "",
    val imageUrl: String = "",
    val material: String = "",
    val size: String = "",
    val description: String = "",
    val price: String = "",
    val userId: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
