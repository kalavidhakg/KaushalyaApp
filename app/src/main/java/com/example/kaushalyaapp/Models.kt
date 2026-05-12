package com.example.kaushalyaapp

// 1. Basic User Profile
data class UserProfile(
    val uid: String = "",
    val email: String = "",
    val role: String = "",
    val name: String = "",
    val phone: String = ""
)

// 2. The Worker Profile
data class WorkerProfile(
    val uid: String = "",
    val name: String = "",
    val category: String = "",
    val phone: String = "",
    val address: String = "",
    val services: List<WorkerService> = emptyList(),
    val imageUrls: List<String> = emptyList(),
    val averageRating: Double = 0.0,
    val totalReviews: Int = 0
)

// 3. Individual Service Item
data class WorkerService(
    val serviceName: String = "",
    val price: String = ""
)

// 4. Review Data Class
data class Review(
    val customerId: String = "",
    val customerName: String = "", // Used to show name in Worker Dashboard
    val rating: Float = 0f,
    val feedback: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

// 5. Notification / Hire Request
data class HireRequest(
    val requestId: String = "",
    val workerId: String = "",
    val workerName: String = "", // NEW: Added to show worker name to customer
    val customerId: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val status: String = "Pending",
    val timestamp: Long = System.currentTimeMillis()
)