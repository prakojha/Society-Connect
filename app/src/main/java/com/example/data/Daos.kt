package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FlatDao {
    @Query("SELECT * FROM flats ORDER BY tower ASC, flatNo ASC")
    fun getAllFlats(): Flow<List<Flat>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlat(flat: Flat)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlats(flats: List<Flat>)

    @Query("SELECT * FROM flats WHERE isMe = 1 LIMIT 1")
    fun getMyFlat(): Flow<Flat?>

    @Query("DELETE FROM flats")
    suspend fun clearFlats()
}

@Dao
interface VisitorDao {
    @Query("SELECT * FROM visitors ORDER BY timestamp DESC")
    fun getAllVisitors(): Flow<List<Visitor>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVisitor(visitor: Visitor)

    @Update
    suspend fun updateVisitor(visitor: Visitor)

    @Query("DELETE FROM visitors WHERE id = :id")
    suspend fun deleteVisitor(id: Int)
}

@Dao
interface StaffDao {
    @Query("SELECT * FROM staff ORDER BY staffName ASC")
    fun getAllStaff(): Flow<List<Staff>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStaff(staff: Staff)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStaffList(staffList: List<Staff>)

    @Update
    suspend fun updateStaff(staff: Staff)
}

@Dao
interface TicketDao {
    @Query("SELECT * FROM tickets ORDER BY timestamp DESC")
    fun getAllTickets(): Flow<List<Ticket>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTicket(ticket: Ticket)

    @Update
    suspend fun updateTicket(ticket: Ticket)

    @Query("DELETE FROM tickets WHERE id = :id")
    suspend fun deleteTicket(id: Int)
}

@Dao
interface InvoiceDao {
    @Query("SELECT * FROM invoices ORDER BY dueDate DESC")
    fun getAllInvoices(): Flow<List<Invoice>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoice(invoice: Invoice)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoices(invoices: List<Invoice>)

    @Update
    suspend fun updateInvoice(invoice: Invoice)
}

@Dao
interface AmenityBookingDao {
    @Query("SELECT * FROM amenities ORDER BY timestamp DESC")
    fun getAllBookings(): Flow<List<AmenityBooking>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: AmenityBooking)

    @Query("DELETE FROM amenities WHERE id = :id")
    suspend fun deleteBooking(id: Int)
}
