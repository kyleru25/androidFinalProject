package com.example.kyleexpedia

import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class StaffDashboardActivity : BaseActivity() {
    private var staffId: Long = 0L
    private var staffName: String = ""
    private var providerId: Long = 0L
    private var providerName: String = ""
    private lateinit var bookingsList: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_staff_dashboard)
        setupSystemBars()

        staffId = intent.getLongExtra("staffId", 0L)
        staffName = intent.getStringExtra("staffName") ?: ""
        providerId = intent.getLongExtra("providerId", 0L)
        providerName = intent.getStringExtra("providerName") ?: ""

        findViewById<TextView>(R.id.tvStaffSubtitle).text = "${staffName.ifBlank { "Staff" }} • ${providerName.ifBlank { "Flight Provider" }}"
        bookingsList = findViewById(R.id.bookingsList)
        findViewById<Button>(R.id.btnRefreshBookings).setOnClickListener { loadBookings() }
        loadBookings()
    }

    private fun loadBookings() {
        clear(bookingsList)
        smallText(bookingsList, "Loading bookings...")
        repo.getBookingsByProvider(providerId, onSuccess = { bookings ->
            clear(bookingsList)
            if (bookings.isEmpty()) {
                emptyState(bookingsList, "No bookings yet.")
                return@getBookingsByProvider
            }

            bookings.forEach { booking ->
                val card = card(bookingsList, "Booking #${booking.bookingId}")
                infoRow(card, "Customer", booking.userFullName)
                infoRow(card, "Email", booking.userEmailAddress)
                infoRow(card, "Flight", booking.flightNumber)
                infoRow(card, "Route", "${booking.origin} → ${booking.destination}")
                infoRow(card, "Schedule", "${booking.flightDate} • ${booking.flightTime}")
                infoRow(card, "Passengers", booking.passengerCount.toString())
                statusPill(card, "Booking: ${booking.bookingStatus}", booking.bookingStatus)
                statusPill(card, "Payment: ${booking.paymentStatus}", booking.paymentStatus)

                if (booking.bookingStatus.equals("Pending", true)) {
                    rowButtons(card, "Approve", "Reject", left = {
                        approveBooking(booking)
                    }, right = {
                        repo.updateBookingStatus(booking, "Rejected", { toast("Booking rejected."); loadBookings() }, { toast(it) })
                    })
                }
            }
        }, onError = { clear(bookingsList); emptyState(bookingsList, it) })
    }

    private fun approveBooking(booking: Booking) {
        repo.approveBooking(booking, onSuccess = {
            toast("Booking approved.")
            loadBookings()
        }, onError = {
            toast(it)
            loadBookings()
        })
    }
}
