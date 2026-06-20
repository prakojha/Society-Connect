package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.data.gemini.GeminiRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

data class Notice(
    val id: Int,
    val title: String,
    val content: String,
    val isUrgent: Boolean,
    val postedBy: String = "Management Committee",
    val timestamp: Long = System.currentTimeMillis()
)

class SocietyViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application, viewModelScope)
    private val repository = SocietyRepository(
        flatDao = database.flatDao(),
        visitorDao = database.visitorDao(),
        staffDao = database.staffDao(),
        ticketDao = database.ticketDao(),
        invoiceDao = database.invoiceDao(),
        amenityBookingDao = database.amenityBookingDao()
    )

    private val geminiRepository = GeminiRepository()

    // Persistent Theme Storage
    private val sharedPrefs = application.getSharedPreferences("society_connect_prefs", Context.MODE_PRIVATE)
    private val _themeSelection = MutableStateFlow(sharedPrefs.getString("app_theme", "classic_teal") ?: "classic_teal")
    val themeSelection: StateFlow<String> = _themeSelection.asStateFlow()

    fun updateThemeSelection(newTheme: String) {
        viewModelScope.launch {
            sharedPrefs.edit().putString("app_theme", newTheme).apply()
            _themeSelection.value = newTheme
        }
    }

    // Dynamic Notices State
    private val _notices = MutableStateFlow<List<Notice>>(
        listOf(
            Notice(
                id = 1,
                title = "Monthly Lift Maintenance",
                content = "Lift inspection in Tower B scheduled from 2 PM to 5 PM today. Please use the cargo/goods lift during this period.",
                isUrgent = true
            ),
            Notice(
                id = 2,
                title = "Annual General Body Meeting (AGM)",
                content = "Our annual AGM will take place this Sunday at 10:00 AM in the Central Clubhouse Ballroom. High tea and refreshments will be served.",
                isUrgent = false
            ),
            Notice(
                id = 3,
                title = "Water Pump System Backwash",
                content = "The central drinking water purifier system is undergoing quarterly maintenance this Friday from 10 AM to 12 PM. Water supply won't be interrupted.",
                isUrgent = false
            )
        )
    )
    val notices: StateFlow<List<Notice>> = _notices.asStateFlow()

    fun postNotice(title: String, content: String, isUrgent: Boolean) {
        viewModelScope.launch {
            val newId = (_notices.value.maxOfOrNull { it.id } ?: 0) + 1
            val newNotice = Notice(id = newId, title = title, content = content, isUrgent = isUrgent)
            _notices.value = listOf(newNotice) + _notices.value
        }
    }

    // Exposed DB States
    val myFlat: StateFlow<Flat?> = repository.myFlat
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allFlats: StateFlow<List<Flat>> = repository.allFlats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val visitors: StateFlow<List<Visitor>> = repository.allVisitors
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val staff: StateFlow<List<Staff>> = repository.allStaff
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tickets: StateFlow<List<Ticket>> = repository.allTickets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val invoices: StateFlow<List<Invoice>> = repository.allInvoices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookings: StateFlow<List<AmenityBooking>> = repository.allBookings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI Feedback & Interactive States
    private val _chatHistory = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                text = "Welcome to your smart Society Assistant! 🏡 Feel free to raise issues or query community rules (e.g., quiet hours, billing, parking, plumbers). How can I assist you today?",
                isUser = false
            )
        )
    )
    val chatHistory: StateFlow<List<ChatMessage>> = _chatHistory.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    // Visitor Operations
    fun preApproveVisitor(name: String, category: String, tower: String, flatNo: String) {
        viewModelScope.launch {
            val shortCategory = category.take(1).uppercase()
            val code = "$shortCategory-${Random.nextInt(1000, 9999)}"
            val visitor = Visitor(
                visitorName = name,
                category = category,
                tower = tower,
                flatNo = flatNo,
                entryCode = code,
                status = "Pre-approved",
                timestamp = System.currentTimeMillis()
            )
            repository.addVisitor(visitor)
        }
    }

    fun toggleVisitorStatus(visitor: Visitor) {
        viewModelScope.launch {
            val updated = when (visitor.status) {
                "Pre-approved" -> visitor.copy(
                    status = "Inside",
                    entryTime = System.currentTimeMillis()
                )
                "Inside" -> visitor.copy(
                    status = "Completed",
                    exitTime = System.currentTimeMillis()
                )
                "Completed" -> visitor.copy(
                    status = "Denied"
                )
                else -> visitor.copy(
                    status = "Pre-approved",
                    entryTime = null,
                    exitTime = null
                )
            }
            repository.updateVisitor(updated)
        }
    }

    fun deleteVisitor(id: Int) {
        viewModelScope.launch {
            repository.deleteVisitor(id)
        }
    }

    // Staff Operations
    fun toggleStaffStatus(staffMember: Staff) {
        viewModelScope.launch {
            val updated = staffMember.copy(
                isInside = !staffMember.isInside,
                entryTime = if (!staffMember.isInside) System.currentTimeMillis() else null
            )
            repository.updateStaff(updated)
        }
    }

    fun addStaffMember(name: String, role: String, phone: String) {
        viewModelScope.launch {
            val newStaff = Staff(
                staffName = name,
                staffRole = role,
                phoneNumber = phone,
                isInside = false
            )
            repository.addStaff(newStaff)
        }
    }

    // Maintenance Tickets
    fun raiseTicket(title: String, category: String, description: String) {
        viewModelScope.launch {
            val ticket = Ticket(
                title = title,
                category = category,
                description = description,
                status = "Open",
                timestamp = System.currentTimeMillis()
            )
            repository.addTicket(ticket)
        }
    }

    fun updateTicketStatus(ticket: Ticket, newStatus: String) {
        viewModelScope.launch {
            repository.updateTicket(ticket.copy(status = newStatus))
        }
    }

    fun deleteTicket(id: Int) {
        viewModelScope.launch {
            repository.deleteTicket(id)
        }
    }

    // Invoices / Bills
    fun payInvoice(invoice: Invoice) {
        viewModelScope.launch {
            val paid = invoice.copy(
                status = "Paid",
                paymentDate = System.currentTimeMillis()
            )
            repository.updateInvoice(paid)
        }
    }

    // Amenities Bookings
    fun bookAmenity(amenity: String, date: String, slot: String, currentFlatName: String) {
        viewModelScope.launch {
            val booking = AmenityBooking(
                amenityName = amenity,
                bookingDate = date,
                timeSlot = slot,
                bookedByFlat = currentFlatName,
                timestamp = System.currentTimeMillis()
            )
            repository.addBooking(booking)
        }
    }

    fun cancelBooking(id: Int) {
        viewModelScope.launch {
            repository.deleteBooking(id)
        }
    }

    // Directory
    fun selectActiveFlat(targetFlat: Flat) {
        viewModelScope.launch {
            try {
                val currentFlats = repository.allFlats.first()
                for (flat in currentFlats) {
                    if (flat.id == targetFlat.id && !flat.isMe) {
                        repository.insertFlat(flat.copy(isMe = true))
                    } else if (flat.isMe && flat.id != targetFlat.id) {
                        repository.insertFlat(flat.copy(isMe = false))
                    }
                }
            } catch (e: Exception) {
                // Ignore empty lists
            }
        }
    }

    fun addDirectoryFlat(tower: String, flatNo: String, name: String, type: String, phone: String) {
        viewModelScope.launch {
            repository.insertFlat(
                Flat(
                    tower = tower,
                    flatNo = flatNo,
                    residentName = name,
                    residentType = type,
                    phoneNumber = phone,
                    isMe = false
                )
            )
        }
    }

    // Chat Assistant Integration
    fun askAssistant(messageText: String) {
        if (messageText.isBlank()) return
        val userMsg = ChatMessage(text = messageText, isUser = true)
        _chatHistory.update { it + userMsg }

        viewModelScope.launch {
            _isChatLoading.value = true
            val replyText = geminiRepository.askAssistant(messageText)
            _isChatLoading.value = false

            val botMsg = ChatMessage(text = replyText, isUser = false)
            _chatHistory.update { it + botMsg }
        }
    }

    fun clearChat() {
        _chatHistory.value = listOf(
            ChatMessage(
                text = "Welcome to your smart Society Assistant! 🏡 Feel free to raise issues or query community rules (e.g., quiet hours, billing, parking, plumbers). How can I assist you today?",
                isUser = false
            )
        )
    }
}
