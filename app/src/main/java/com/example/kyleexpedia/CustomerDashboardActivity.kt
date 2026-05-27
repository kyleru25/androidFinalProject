package com.example.kyleexpedia

import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

class CustomerDashboardActivity : BaseActivity() {
    private lateinit var user: User
    private lateinit var flightsContainer: LinearLayout
    private lateinit var bookingsContainer: LinearLayout
    private lateinit var originSearch: EditText
    private lateinit var destinationSearch: EditText
    private lateinit var dateSearch: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_customer_dashboard)
        setupSystemBars()

        user = User(
            userId = intent.getLongExtra("userId", 0L),
            firstName = intent.getStringExtra("firstName") ?: "",
            lastName = intent.getStringExtra("lastName") ?: "",
            emailAddress = intent.getStringExtra("emailAddress") ?: "",
            phoneNumber = intent.getStringExtra("phoneNumber") ?: ""
        )

        findViewById<TextView>(R.id.tvHeaderSubtitle).text = "Hi ${user.firstName.ifBlank { "there" }}, find a trip and manage your bookings."
        originSearch = findViewById(R.id.editOriginSearch)
        destinationSearch = findViewById(R.id.editDestinationSearch)
        dateSearch = findViewById(R.id.editDateSearch)
        flightsContainer = findViewById(R.id.flightsContainer)
        bookingsContainer = findViewById(R.id.bookingsContainer)

        findViewById<Button>(R.id.btnSearchFlights).setOnClickListener { loadFlights() }
        findViewById<Button>(R.id.btnRefreshBookings).setOnClickListener { loadBookings() }

        loadFlights()
        loadBookings()
    }

    private fun loadFlights() {
        clear(flightsContainer)
        smallText(flightsContainer, "Loading flights...")
        repo.getAvailableFlights(onSuccess = { flights ->
            clear(flightsContainer)
            val origin = originSearch.text.toString().trim()
            val destination = destinationSearch.text.toString().trim()
            val date = dateSearch.text.toString().trim()

            val filtered = flights.filter { flight ->
                val originOk = origin.isBlank() || flight.origin.contains(origin, ignoreCase = true)
                val destOk = destination.isBlank() || flight.destination.contains(destination, ignoreCase = true)
                val dateOk = date.isBlank() || flight.flightDate == date
                originOk && destOk && dateOk
            }

            if (filtered.isEmpty()) {
                emptyState(flightsContainer, "No available flights found. Try another route or date.")
                return@getAvailableFlights
            }

            filtered.forEach { flight ->
                repo.getReservedSeats(flight.id, onSuccess = { usedSeats ->
                    val remaining = flight.maximumSeatCapacity - usedSeats
                    renderFlightCard(flight, remaining.coerceAtLeast(0L))
                }, onError = { renderFlightCard(flight, flight.maximumSeatCapacity) })
            }
        }, onError = { clear(flightsContainer); emptyState(flightsContainer, it) })
    }

    private fun renderFlightCard(flight: Flight, remainingSeats: Long) {
        val card = card(flightsContainer, "${flight.origin} → ${flight.destination}")

        val topRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        card.addView(topRow)

        TextView(this).apply {
            text = flight.flightProviderName.ifBlank { "Flight Provider" }
            textSize = 13f
            setTypeface(Typeface.DEFAULT_BOLD)
            setTextColor(expediaBlue)
            topRow.addView(this, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        }

        TextView(this).apply {
            text = flight.flightNumber
            textSize = 12f
            setTypeface(Typeface.DEFAULT_BOLD)
            setTextColor(expediaDarkBlue)
            setPadding(dp(10), dp(6), dp(10), dp(6))
            topRow.addView(this)
        }

        infoRow(card, "Departure", "${flight.flightDate} • ${flight.flightTime}")
        infoRow(card, "Aircraft", "${flight.airplaneName} (${flight.airplaneCode})")
        infoRow(card, "Seats left", "$remainingSeats of ${flight.maximumSeatCapacity}")
        statusPill(card, "${flight.flightStatus} • ${flight.approvalStatus}", flight.flightStatus)

        val passengers = input(card, "Passengers", number = true)
        passengers.setText("1")
        button(card, "Book flight") {
            val count = passengers.text.toString().toLongOrNull() ?: 0L
            repo.createBooking(user, flight, count, onSuccess = {
                toast("Booking submitted. Wait for staff approval.")
                loadBookings()
                loadFlights()
            }, onError = { toast(it) })
        }
    }

    private fun loadBookings() {
        clear(bookingsContainer)
        smallText(bookingsContainer, "Loading bookings...")
        repo.getBookingsByUser(user.userId, onSuccess = { bookings ->
            clear(bookingsContainer)
            if (bookings.isEmpty()) {
                emptyState(bookingsContainer, "No bookings yet. Your trips will appear here after booking.")
                return@getBookingsByUser
            }

            bookings.forEach { booking ->
                val card = card(bookingsContainer, "Trip to ${booking.destination}")
                infoRow(card, "Booking", "#${booking.bookingId}")
                infoRow(card, "Flight", booking.flightNumber)
                infoRow(card, "Route", "${booking.origin} → ${booking.destination}")
                infoRow(card, "Schedule", "${booking.flightDate} • ${booking.flightTime}")
                infoRow(card, "Passengers", booking.passengerCount.toString())
                statusPill(card, "Booking: ${booking.bookingStatus}", booking.bookingStatus)
                statusPill(card, "Payment: ${booking.paymentStatus}", booking.paymentStatus)

                if (booking.bookingStatus.equals("Approved", true) && !booking.paymentStatus.equals("Paid", true)) {
                    button(card, "Pay booking") {
                        repo.payBooking(booking, onSuccess = { paid ->
                            toast("Payment successful.")
                            showReceipt(paid)
                            loadBookings()
                        }, onError = { toast(it) })
                    }
                }

                if (booking.paymentStatus.equals("Paid", true)) {
                    secondaryButton(card, "View receipt") { showReceipt(booking) }
                }
            }
        }, onError = { clear(bookingsContainer); emptyState(bookingsContainer, it) })
    }

    private fun showReceipt(booking: Booking) {
        messageDialog(
            "Payment Receipt",
            "Receipt No: ${booking.receiptNumber}\n\nCustomer: ${booking.userFullName}\nFlight: ${booking.flightNumber}\nRoute: ${booking.origin} → ${booking.destination}\nDate/Time: ${booking.flightDate} ${booking.flightTime}\nPassengers: ${booking.passengerCount}\nProvider: ${booking.flightProviderName}\nPayment Status: ${booking.paymentStatus}\nPaid At: ${booking.paidAt}"
        )
    }
}
