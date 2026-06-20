package com.example.data

import kotlinx.coroutines.flow.Flow

class SocietyRepository(
    private val flatDao: FlatDao,
    private val visitorDao: VisitorDao,
    private val staffDao: StaffDao,
    private val ticketDao: TicketDao,
    private val invoiceDao: InvoiceDao,
    private val amenityBookingDao: AmenityBookingDao
) {
    val allFlats: Flow<List<Flat>> = flatDao.getAllFlats()
    val myFlat: Flow<Flat?> = flatDao.getMyFlat()

    val allVisitors: Flow<List<Visitor>> = visitorDao.getAllVisitors()
    val allStaff: Flow<List<Staff>> = staffDao.getAllStaff()
    val allTickets: Flow<List<Ticket>> = ticketDao.getAllTickets()
    val allInvoices: Flow<List<Invoice>> = invoiceDao.getAllInvoices()
    val allBookings: Flow<List<AmenityBooking>> = amenityBookingDao.getAllBookings()

    // Flat Operations
    suspend fun insertFlat(flat: Flat) {
        flatDao.insertFlat(flat)
    }

    // Visitor Operations
    suspend fun addVisitor(visitor: Visitor) {
        visitorDao.insertVisitor(visitor)
    }

    suspend fun updateVisitor(visitor: Visitor) {
        visitorDao.updateVisitor(visitor)
    }

    suspend fun deleteVisitor(id: Int) {
        visitorDao.deleteVisitor(id)
    }

    // Staff Operations
    suspend fun addStaff(staff: Staff) {
        staffDao.insertStaff(staff)
    }

    suspend fun updateStaff(staff: Staff) {
        staffDao.updateStaff(staff)
    }

    // Tickets Operations
    suspend fun addTicket(ticket: Ticket) {
        ticketDao.insertTicket(ticket)
    }

    suspend fun updateTicket(ticket: Ticket) {
        ticketDao.updateTicket(ticket)
    }

    suspend fun deleteTicket(id: Int) {
        ticketDao.deleteTicket(id)
    }

    // Invoices Operations
    suspend fun addInvoice(invoice: Invoice) {
        invoiceDao.insertInvoice(invoice)
    }

    suspend fun updateInvoice(invoice: Invoice) {
        invoiceDao.updateInvoice(invoice)
    }

    // Booking Operations
    suspend fun addBooking(booking: AmenityBooking) {
        amenityBookingDao.insertBooking(booking)
    }

    suspend fun deleteBooking(id: Int) {
        amenityBookingDao.deleteBooking(id)
    }
}
