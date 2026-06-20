package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        Flat::class,
        Visitor::class,
        Staff::class,
        Ticket::class,
        Invoice::class,
        AmenityBooking::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun flatDao(): FlatDao
    abstract fun visitorDao(): VisitorDao
    abstract fun staffDao(): StaffDao
    abstract fun ticketDao(): TicketDao
    abstract fun invoiceDao(): InvoiceDao
    abstract fun amenityBookingDao(): AmenityBookingDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "society_database"
                )
                    .addCallback(DatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    val flatDao = database.flatDao()
                    val staffDao = database.staffDao()
                    val invoiceDao = database.invoiceDao()
                    val visitorDao = database.visitorDao()
                    val ticketDao = database.ticketDao()

                    // 1. Populate Flats
                    flatDao.insertFlats(
                        listOf(
                            Flat(id = 1, tower = "Tower B", flatNo = "1402", residentName = "Praveen Ojha", residentType = "Owner", phoneNumber = "+91 9988776655", isMe = true),
                            Flat(id = 2, tower = "Tower A", flatNo = "101", residentName = "Aarav Sharma", residentType = "Tenant", phoneNumber = "+91 9876543210"),
                            Flat(id = 3, tower = "Tower B", flatNo = "304", residentName = "Priya Patel", residentType = "Owner", phoneNumber = "+91 9812345678"),
                            Flat(id = 4, tower = "Tower C", flatNo = "702", residentName = "Rahul Verma", residentType = "Owner", phoneNumber = "+91 9543210987"),
                            Flat(id = 5, tower = "Tower D", flatNo = "1105", residentName = "Neha Singh", residentType = "Tenant", phoneNumber = "+91 9123456789")
                        )
                    )

                    // 2. Populate Staff
                    staffDao.insertStaffList(
                        listOf(
                            Staff(id = 1, staffName = "Kamla Devi", staffRole = "Maid", phoneNumber = "+91 8877665544", rating = 4.8f, isInside = true, entryTime = System.currentTimeMillis() - 7200000),
                            Staff(id = 2, staffName = "Ramesh Prasad", staffRole = "Cook", phoneNumber = "+91 8899001122", rating = 4.6f, isInside = false),
                            Staff(id = 3, staffName = "Sunil Kumar", staffRole = "Driver", phoneNumber = "+91 7766554433", rating = 4.7f, isInside = true, entryTime = System.currentTimeMillis() - 3600000),
                            Staff(id = 4, staffName = "Bimla Bai", staffRole = "Nanny", phoneNumber = "+91 8122334455", rating = 4.5f, isInside = false),
                            Staff(id = 5, staffName = "Satish Singh", staffRole = "Plumber", phoneNumber = "+91 9345678912", rating = 4.3f, isInside = false)
                        )
                    )

                    // 3. Populate Invoices
                    invoiceDao.insertInvoices(
                        listOf(
                            Invoice(id = 1, title = "Society Maintenance Charges", amount = 150.00, dueDate = "June 30, 2026", status = "Unpaid", billingPeriod = "June 2026"),
                            Invoice(id = 2, title = "Water & Sewage Surcharge", amount = 25.50, dueDate = "June 25, 2026", status = "Unpaid", billingPeriod = "June 2026"),
                            Invoice(id = 3, title = "Society Maintenance Charges", amount = 150.00, dueDate = "May 31, 2026", status = "Paid", paymentDate = System.currentTimeMillis() - 864000000, billingPeriod = "May 2026"),
                            Invoice(id = 4, title = "Clubhouse Annual Membership", amount = 120.00, dueDate = "May 15, 2026", status = "Paid", paymentDate = System.currentTimeMillis() - 15 * 864000000, billingPeriod = "Annual 2026")
                        )
                    )

                    // 4. Populate pre-existing visitors
                    visitorDao.insertVisitor(
                        Visitor(
                            id = 1,
                            visitorName = "Amit Kumar (Zomato)",
                            category = "Delivery",
                            tower = "Tower B",
                            flatNo = "1402",
                            entryCode = "Z-5609",
                            status = "Inside",
                            timestamp = System.currentTimeMillis() - 1800000,
                            entryTime = System.currentTimeMillis() - 1500000
                        )
                    )
                    visitorDao.insertVisitor(
                        Visitor(
                            id = 2,
                            visitorName = "Rakesh Sharma (Uber)",
                            category = "Cab",
                            tower = "Tower B",
                            flatNo = "1402",
                            entryCode = "U-2134",
                            status = "Completed",
                            timestamp = System.currentTimeMillis() - 14400000,
                            entryTime = System.currentTimeMillis() - 14100000,
                            exitTime = System.currentTimeMillis() - 13200000
                        )
                    )

                    // 5. Populate some tickets
                    ticketDao.insertTicket(
                        Ticket(
                            id = 1,
                            title = "Power backup fluctuation in B-Wing",
                            category = "Electrical",
                            description = "The power backup cuts off thrice during switching. Please check default transit loads.",
                            status = "In Progress",
                            timestamp = System.currentTimeMillis() - 86400000
                        )
                    )
                }
            }
        }
    }
}
