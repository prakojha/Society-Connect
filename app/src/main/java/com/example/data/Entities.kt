package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "flats")
data class Flat(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val tower: String,
    val flatNo: String,
    val residentName: String,
    val residentType: String, // "Owner", "Tenant"
    val phoneNumber: String,
    val isMe: Boolean = false
)

@Entity(tableName = "visitors")
data class Visitor(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val visitorName: String,
    val category: String, // "Delivery", "Cab", "Guest", "Service Provider"
    val tower: String,
    val flatNo: String,
    val entryCode: String,
    val status: String, // "Pre-approved", "Inside", "Completed", "Denied"
    val timestamp: Long = System.currentTimeMillis(),
    val entryTime: Long? = null,
    val exitTime: Long? = null
)

@Entity(tableName = "staff")
data class Staff(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val staffName: String,
    val staffRole: String, // "Maid", "Driver", "Nanny", "Cook", "Plumber"
    val phoneNumber: String,
    val rating: Float = 4.5f,
    val isInside: Boolean = false,
    val entryTime: Long? = null
)

@Entity(tableName = "tickets")
data class Ticket(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String, // "Plumbing", "Electrical", "Gardening", "Cleaning", "Security", "Other"
    val description: String,
    val status: String, // "Open", "In Progress", "Resolved"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "invoices")
data class Invoice(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val amount: Double,
    val dueDate: String,
    val status: String, // "Paid", "Unpaid"
    val paymentDate: Long? = null,
    val billingPeriod: String
)

@Entity(tableName = "amenities")
data class AmenityBooking(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val amenityName: String, // "Swimming Pool", "Gym", "Tennis Court", "Clubhouse"
    val bookingDate: String,
    val timeSlot: String,
    val bookedByFlat: String,
    val timestamp: Long = System.currentTimeMillis()
)
