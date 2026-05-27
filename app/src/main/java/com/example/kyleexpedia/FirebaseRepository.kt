package com.example.kyleexpedia

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FirebaseRepository {
    private val db: FirebaseFirestore = Firebase.firestore

    companion object {
        const val ADMIN_EMAIL = "admin@expedia.com"
        const val ADMIN_PASSWORD = "admin123"
    }

    private fun nowId(): Long = System.currentTimeMillis()

    private fun nowText(): String {
        return SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
    }

    private fun cleanEmail(email: String): String = email.trim().lowercase(Locale.getDefault())

    fun login(
        emailAddress: String,
        password: String,
        onSuccess: (LoginResult) -> Unit,
        onError: (String) -> Unit
    ) {
        val email = cleanEmail(emailAddress)
        if (email.isBlank() || password.isBlank()) {
            onError("Please enter email address and password.")
            return
        }

        if (email.equals(ADMIN_EMAIL, ignoreCase = true) && password == ADMIN_PASSWORD) {
            onSuccess(LoginResult.Admin)
            return
        }

        db.collection("users")
            .whereEqualTo("emailAddress", email)
            .limit(1)
            .get()
            .addOnSuccessListener { users ->
                val userDoc = users.documents.firstOrNull()
                if (userDoc != null) {
                    val user = userDoc.toUser()
                    if (user.password == password) {
                        onSuccess(LoginResult.Customer(user))
                    } else {
                        onError("Invalid email address or password.")
                    }
                    return@addOnSuccessListener
                }

                loginStaff(email, password, onSuccess, onError)
            }
            .addOnFailureListener { onError(it.message ?: "Login failed.") }
    }

    private fun loginStaff(
        email: String,
        password: String,
        onSuccess: (LoginResult) -> Unit,
        onError: (String) -> Unit
    ) {
        db.collection("staff")
            .whereEqualTo("emailAddress", email)
            .limit(1)
            .get()
            .addOnSuccessListener { staffDocs ->
                val staffDoc = staffDocs.documents.firstOrNull()
                if (staffDoc != null) {
                    val staff = staffDoc.toStaff()
                    if (staff.password != password) {
                        onError("Invalid email address or password.")
                        return@addOnSuccessListener
                    }
                    when {
                        staff.staffStatus.equals("Active", true) -> onSuccess(LoginResult.StaffMember(staff))
                        staff.staffStatus.equals("Rejected", true) -> onError("This staff account was rejected by the flight provider.")
                        else -> onError("This staff account is still waiting for flight provider approval.")
                    }
                    return@addOnSuccessListener
                }

                loginProvider(email, password, onSuccess, onError)
            }
            .addOnFailureListener { onError(it.message ?: "Login failed.") }
    }

    private fun loginProvider(
        email: String,
        password: String,
        onSuccess: (LoginResult) -> Unit,
        onError: (String) -> Unit
    ) {
        db.collection("flightProviders")
            .whereEqualTo("emailAddress", email)
            .limit(1)
            .get()
            .addOnSuccessListener { providers ->
                val doc = providers.documents.firstOrNull()
                if (doc == null) {
                    onError("Invalid email address or password.")
                    return@addOnSuccessListener
                }

                val provider = doc.toFlightProvider()
                if (provider.password != password) {
                    onError("Invalid email address or password.")
                    return@addOnSuccessListener
                }

                when {
                    provider.approvalStatus.equals("Approved", true) -> onSuccess(LoginResult.Provider(provider))
                    provider.approvalStatus.equals("Rejected", true) -> onError("Your flight provider account was rejected by the admin.")
                    else -> onError("Your flight provider account is still waiting for admin approval.")
                }
            }
            .addOnFailureListener { onError(it.message ?: "Login failed.") }
    }

    fun registerCustomer(
        firstName: String,
        lastName: String,
        emailAddress: String,
        phoneNumber: String,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val email = cleanEmail(emailAddress)
        if (firstName.isBlank() || lastName.isBlank() || email.isBlank() || password.isBlank()) {
            onError("Please complete all required fields.")
            return
        }

        checkEmailExists(email, onAvailable = {
            val id = nowId()
            val user = User(
                userId = id,
                firstName = firstName.trim(),
                lastName = lastName.trim(),
                emailAddress = email,
                phoneNumber = phoneNumber.trim(),
                password = password,
                role = "Customer"
            )
            db.collection("users").document(id.toString()).set(user)
                .addOnSuccessListener { onSuccess() }
                .addOnFailureListener { onError(it.message ?: "Registration failed.") }
        }, onTaken = { onError("Email address is already registered.") }, onError = onError)
    }

    fun registerProvider(
        companyName: String,
        representativeFirstName: String,
        representativeLastName: String,
        emailAddress: String,
        contactNumber: String,
        businessPermitNumber: String,
        providerType: String,
        password: String,
        companyAddress: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val email = cleanEmail(emailAddress)
        if (companyName.isBlank() || representativeFirstName.isBlank() || representativeLastName.isBlank() || email.isBlank() || password.isBlank()) {
            onError("Please complete all required fields.")
            return
        }

        checkEmailExists(email, onAvailable = {
            val id = nowId()
            val provider = FlightProvider(
                flightProviderId = id,
                companyName = companyName.trim(),
                representativeFirstName = representativeFirstName.trim(),
                representativeLastName = representativeLastName.trim(),
                emailAddress = email,
                contactNumber = contactNumber.trim(),
                businessPermitNumber = businessPermitNumber.trim(),
                providerType = if (providerType.isBlank()) "Airline" else providerType.trim(),
                password = password,
                companyAddress = companyAddress.trim(),
                approvalStatus = "Pending"
            )
            db.collection("flightProviders").document(id.toString()).set(provider)
                .addOnSuccessListener { onSuccess() }
                .addOnFailureListener { onError(it.message ?: "Registration failed.") }
        }, onTaken = { onError("Email address is already registered.") }, onError = onError)
    }

    fun registerStaff(
        firstName: String,
        lastName: String,
        emailAddress: String,
        contactNumber: String,
        staffRole: String,
        password: String,
        provider: FlightProvider,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val email = cleanEmail(emailAddress)
        if (firstName.isBlank() || lastName.isBlank() || email.isBlank() || password.isBlank() || provider.flightProviderId == 0L) {
            onError("Please complete all required fields.")
            return
        }

        checkEmailExists(email, onAvailable = {
            val id = nowId()
            val staff = Staff(
                id = id,
                firstName = firstName.trim(),
                lastName = lastName.trim(),
                emailAddress = email,
                contactNumber = contactNumber.trim(),
                staffRole = if (staffRole.isBlank()) "Booking Staff" else staffRole.trim(),
                password = password,
                staffStatus = "Pending",
                flightProviderId = provider.flightProviderId,
                flightProviderName = provider.companyName
            )
            db.collection("staff").document(id.toString()).set(staff)
                .addOnSuccessListener { onSuccess() }
                .addOnFailureListener { onError(it.message ?: "Staff registration failed.") }
        }, onTaken = { onError("Email address is already registered.") }, onError = onError)
    }

    private fun checkEmailExists(
        email: String,
        onAvailable: () -> Unit,
        onTaken: () -> Unit,
        onError: (String) -> Unit
    ) {
        db.collection("users").whereEqualTo("emailAddress", email).limit(1).get()
            .addOnSuccessListener { users ->
                if (!users.isEmpty) {
                    onTaken()
                    return@addOnSuccessListener
                }
                db.collection("staff").whereEqualTo("emailAddress", email).limit(1).get()
                    .addOnSuccessListener { staff ->
                        if (!staff.isEmpty) {
                            onTaken()
                            return@addOnSuccessListener
                        }
                        db.collection("flightProviders").whereEqualTo("emailAddress", email).limit(1).get()
                            .addOnSuccessListener { providers ->
                                if (providers.isEmpty) onAvailable() else onTaken()
                            }
                            .addOnFailureListener { onError(it.message ?: "Email check failed.") }
                    }
                    .addOnFailureListener { onError(it.message ?: "Email check failed.") }
            }
            .addOnFailureListener { onError(it.message ?: "Email check failed.") }
    }

    fun getApprovedProviders(onSuccess: (List<FlightProvider>) -> Unit, onError: (String) -> Unit) {
        db.collection("flightProviders")
            .whereEqualTo("approvalStatus", "Approved")
            .get()
            .addOnSuccessListener { docs -> onSuccess(docs.documents.map { it.toFlightProvider() }.sortedBy { it.companyName.lowercase() }) }
            .addOnFailureListener { onError(it.message ?: "Could not load providers.") }
    }

    fun getPendingProviders(onSuccess: (List<FlightProvider>) -> Unit, onError: (String) -> Unit) {
        db.collection("flightProviders").get()
            .addOnSuccessListener { docs ->
                onSuccess(docs.documents.map { it.toFlightProvider() }.filter { it.approvalStatus.isBlank() || it.approvalStatus.equals("Pending", true) }.sortedBy { it.companyName.lowercase() })
            }
            .addOnFailureListener { onError(it.message ?: "Could not load providers.") }
    }

    fun updateProviderStatus(providerId: Long, status: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        db.collection("flightProviders").document(providerId.toString())
            .update("approvalStatus", status)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it.message ?: "Update failed.") }
    }

    fun getPendingAirplanes(onSuccess: (List<Airplane>) -> Unit, onError: (String) -> Unit) {
        db.collection("planes").get()
            .addOnSuccessListener { docs ->
                onSuccess(docs.documents.map { it.toAirplane() }.filter { it.approvalStatus.isBlank() || it.approvalStatus.equals("Pending", true) }.sortedBy { it.airplaneName.lowercase() })
            }
            .addOnFailureListener { onError(it.message ?: "Could not load airplanes.") }
    }

    fun updateAirplaneStatus(airplaneId: Long, status: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        db.collection("planes").document(airplaneId.toString())
            .update("approvalStatus", status)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it.message ?: "Update failed.") }
    }

    fun getPendingFlights(onSuccess: (List<Flight>) -> Unit, onError: (String) -> Unit) {
        db.collection("flights").get()
            .addOnSuccessListener { docs ->
                onSuccess(docs.documents.map { it.toFlight() }.filter { it.approvalStatus.isBlank() || it.approvalStatus.equals("Pending", true) }.sortedBy { it.flightNumber.lowercase() })
            }
            .addOnFailureListener { onError(it.message ?: "Could not load flights.") }
    }

    fun updateFlightStatus(flightId: Long, status: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        db.collection("flights").document(flightId.toString())
            .update("approvalStatus", status)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it.message ?: "Update failed.") }
    }

    fun getAvailableFlights(onSuccess: (List<Flight>) -> Unit, onError: (String) -> Unit) {
        db.collection("flights")
            .whereEqualTo("approvalStatus", "Approved")
            .whereEqualTo("flightStatus", "Active")
            .get()
            .addOnSuccessListener { docs -> onSuccess(docs.documents.map { it.toFlight() }.sortedWith(compareBy<Flight> { it.flightDate }.thenBy { it.flightTime })) }
            .addOnFailureListener { onError(it.message ?: "Could not load flights.") }
    }

    fun getBookingsByUser(userId: Long, onSuccess: (List<Booking>) -> Unit, onError: (String) -> Unit) {
        db.collection("bookings")
            .whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener { docs -> onSuccess(docs.documents.map { it.toBooking() }.sortedByDescending { it.createdAt }) }
            .addOnFailureListener { onError(it.message ?: "Could not load bookings.") }
    }

    fun getBookingsByProvider(providerId: Long, onSuccess: (List<Booking>) -> Unit, onError: (String) -> Unit) {
        db.collection("bookings")
            .whereEqualTo("flightProviderId", providerId)
            .get()
            .addOnSuccessListener { docs -> onSuccess(docs.documents.map { it.toBooking() }.sortedByDescending { it.createdAt }) }
            .addOnFailureListener { onError(it.message ?: "Could not load bookings.") }
    }

    fun getReservedSeats(flightId: Long, onSuccess: (Long) -> Unit, onError: (String) -> Unit) {
        db.collection("bookings")
            .whereEqualTo("flightId", flightId)
            .get()
            .addOnSuccessListener { docs ->
                val used = docs.documents.map { it.toBooking() }
                    .filter { it.bookingStatus.equals("Approved", true) || it.bookingStatus.equals("Paid", true) }
                    .sumOf { it.passengerCount }
                onSuccess(used)
            }
            .addOnFailureListener { onError(it.message ?: "Could not check seats.") }
    }

    fun createBooking(user: User, flight: Flight, passengerCount: Long, onSuccess: () -> Unit, onError: (String) -> Unit) {
        if (passengerCount <= 0) {
            onError("Passenger count must be greater than 0.")
            return
        }

        getReservedSeats(flight.id, onSuccess = { usedSeats ->
            val remainingSeats = flight.maximumSeatCapacity - usedSeats
            if (passengerCount > remainingSeats) {
                onError("Not enough available seats. Remaining seats: $remainingSeats")
                return@getReservedSeats
            }

            val id = nowId()
            val booking = Booking(
                bookingId = id,
                userId = user.userId,
                userFullName = user.fullName,
                userEmailAddress = user.emailAddress,
                userPhoneNumber = user.phoneNumber,
                flightId = flight.id,
                flightNumber = flight.flightNumber,
                origin = flight.origin,
                destination = flight.destination,
                flightDate = flight.flightDate,
                flightTime = flight.flightTime,
                flightProviderId = flight.flightProviderId,
                flightProviderName = flight.flightProviderName,
                passengerCount = passengerCount,
                bookingStatus = "Pending",
                paymentStatus = "Unpaid",
                createdAt = nowText()
            )

            db.collection("bookings").document(id.toString()).set(booking)
                .addOnSuccessListener { onSuccess() }
                .addOnFailureListener { onError(it.message ?: "Booking failed.") }
        }, onError = onError)
    }

    fun payBooking(booking: Booking, onSuccess: (Booking) -> Unit, onError: (String) -> Unit) {
        if (!booking.bookingStatus.equals("Approved", true)) {
            onError("Only approved bookings can be paid.")
            return
        }

        val paidBooking = booking.copy(
            bookingStatus = "Paid",
            paymentStatus = "Paid",
            receiptNumber = "REC-${booking.bookingId}-${System.currentTimeMillis()}",
            paidAt = nowText()
        )

        db.collection("bookings").document(paidBooking.bookingId.toString()).set(paidBooking)
            .addOnSuccessListener {
                db.collection("payments").document(paidBooking.bookingId.toString()).set(paidBooking)
                    .addOnSuccessListener { onSuccess(paidBooking) }
                    .addOnFailureListener { onError(it.message ?: "Payment saved to bookings but not payments.") }
            }
            .addOnFailureListener { onError(it.message ?: "Payment failed.") }
    }

    fun getAirplanesByProvider(providerId: Long, onSuccess: (List<Airplane>) -> Unit, onError: (String) -> Unit) {
        db.collection("planes")
            .whereEqualTo("flightProviderId", providerId)
            .get()
            .addOnSuccessListener { docs -> onSuccess(docs.documents.map { it.toAirplane() }.sortedBy { it.airplaneName.lowercase() }) }
            .addOnFailureListener { onError(it.message ?: "Could not load airplanes.") }
    }

    fun addAirplane(provider: FlightProvider, name: String, model: String, code: String, capacity: Long, status: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        if (name.isBlank() || model.isBlank() || code.isBlank() || capacity <= 0) {
            onError("Please complete the airplane form correctly.")
            return
        }

        val id = nowId()
        val airplane = Airplane(
            id = id,
            airplaneName = name.trim(),
            airplaneModel = model.trim(),
            airplaneCode = code.trim(),
            maximumSeatCapacity = capacity,
            airplaneStatus = if (status.isBlank()) "Available" else status.trim(),
            approvalStatus = "Pending",
            flightProviderId = provider.flightProviderId,
            flightProviderName = provider.companyName
        )

        db.collection("planes").document(id.toString()).set(airplane)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it.message ?: "Could not add airplane.") }
    }

    fun deleteAirplane(airplaneId: Long, onSuccess: () -> Unit, onError: (String) -> Unit) {
        db.collection("planes").document(airplaneId.toString()).delete()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it.message ?: "Could not delete airplane.") }
    }

    fun getFlightsByProvider(providerId: Long, onSuccess: (List<Flight>) -> Unit, onError: (String) -> Unit) {
        db.collection("flights")
            .whereEqualTo("flightProviderId", providerId)
            .get()
            .addOnSuccessListener { docs -> onSuccess(docs.documents.map { it.toFlight() }.sortedWith(compareBy<Flight> { it.flightDate }.thenBy { it.flightTime })) }
            .addOnFailureListener { onError(it.message ?: "Could not load flights.") }
    }

    fun addFlight(provider: FlightProvider, airplane: Airplane, flightNumber: String, origin: String, destination: String, date: String, time: String, status: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        if (airplane.id == 0L || flightNumber.isBlank() || origin.isBlank() || destination.isBlank() || date.isBlank() || time.isBlank()) {
            onError("Please complete the flight form.")
            return
        }
        if (!airplane.approvalStatus.equals("Approved", true)) {
            onError("Selected airplane is still waiting for admin approval.")
            return
        }
        if (!airplane.airplaneStatus.equals("Available", true)) {
            onError("Selected airplane is not available.")
            return
        }
        if (origin.trim().equals(destination.trim(), true)) {
            onError("Origin and destination cannot be the same.")
            return
        }

        val id = nowId()
        val flight = Flight(
            id = id,
            flightNumber = flightNumber.trim(),
            origin = origin.trim(),
            destination = destination.trim(),
            maximumSeatCapacity = airplane.maximumSeatCapacity,
            flightDate = date.trim(),
            flightTime = time.trim(),
            flightStatus = if (status.isBlank()) "Active" else status.trim(),
            approvalStatus = "Pending",
            flightProviderId = provider.flightProviderId,
            flightProviderName = provider.companyName,
            airplaneId = airplane.id,
            airplaneName = airplane.airplaneName,
            airplaneCode = airplane.airplaneCode
        )

        db.collection("flights").document(id.toString()).set(flight)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it.message ?: "Could not add flight.") }
    }

    fun deleteFlight(flightId: Long, onSuccess: () -> Unit, onError: (String) -> Unit) {
        db.collection("flights").document(flightId.toString()).delete()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it.message ?: "Could not delete flight.") }
    }

    fun getStaffByProvider(providerId: Long, onSuccess: (List<Staff>) -> Unit, onError: (String) -> Unit) {
        db.collection("staff")
            .whereEqualTo("flightProviderId", providerId)
            .get()
            .addOnSuccessListener { docs -> onSuccess(docs.documents.map { it.toStaff() }.sortedBy { it.fullName.lowercase() }) }
            .addOnFailureListener { onError(it.message ?: "Could not load staff.") }
    }

    fun updateStaffStatus(staffId: Long, status: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        db.collection("staff").document(staffId.toString())
            .update("staffStatus", status)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it.message ?: "Could not update staff.") }
    }


    fun approveBooking(booking: Booking, onSuccess: () -> Unit, onError: (String) -> Unit) {
        if (!booking.bookingStatus.equals("Pending", true)) {
            onError("Only pending bookings can be approved.")
            return
        }

        db.collection("flights").document(booking.flightId.toString()).get()
            .addOnSuccessListener { flightDoc ->
                val flight = flightDoc.toFlight()
                getReservedSeats(booking.flightId, onSuccess = { usedSeats ->
                    val remainingSeats = flight.maximumSeatCapacity - usedSeats
                    if (booking.passengerCount > remainingSeats) {
                        updateBookingStatus(booking, "Rejected", {
                            onError("Not enough seats. Booking was rejected automatically.")
                        }, onError)
                    } else {
                        updateBookingStatus(booking, "Approved", onSuccess, onError)
                    }
                }, onError = onError)
            }
            .addOnFailureListener { onError(it.message ?: "Could not check flight before approving booking.") }
    }

    fun updateBookingStatus(booking: Booking, status: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        val updated = when (status.lowercase()) {
            "approved" -> booking.copy(bookingStatus = "Approved", paymentStatus = "Unpaid", approvedAt = nowText())
            "rejected" -> booking.copy(bookingStatus = "Rejected", paymentStatus = "Unpaid")
            else -> booking.copy(bookingStatus = status)
        }

        db.collection("bookings").document(updated.bookingId.toString()).set(updated)
            .addOnSuccessListener {
                if (status.equals("Approved", true)) {
                    markFlightFullIfNeeded(updated.flightId, onSuccess, onError)
                } else {
                    onSuccess()
                }
            }
            .addOnFailureListener { onError(it.message ?: "Could not update booking.") }
    }

    private fun markFlightFullIfNeeded(flightId: Long, onSuccess: () -> Unit, onError: (String) -> Unit) {
        db.collection("flights").document(flightId.toString()).get()
            .addOnSuccessListener { doc ->
                val flight = doc.toFlight()
                getReservedSeats(flightId, onSuccess = { usedSeats ->
                    if (flight.maximumSeatCapacity > 0 && usedSeats >= flight.maximumSeatCapacity) {
                        db.collection("flights").document(flightId.toString())
                            .update("flightStatus", "Full")
                            .addOnSuccessListener { onSuccess() }
                            .addOnFailureListener { onError(it.message ?: "Booking approved, but flight status was not updated.") }
                    } else {
                        onSuccess()
                    }
                }, onError = onError)
            }
            .addOnFailureListener { onError(it.message ?: "Booking approved, but flight was not checked.") }
    }

    private fun DocumentSnapshot.toUser(): User = User(
        userId = longId("userId"),
        firstName = text("firstName"),
        lastName = text("lastName"),
        emailAddress = text("emailAddress"),
        phoneNumber = text("phoneNumber"),
        password = text("password"),
        role = text("role", "Customer")
    )

    private fun DocumentSnapshot.toFlightProvider(): FlightProvider = FlightProvider(
        flightProviderId = longId("flightProviderId"),
        companyName = text("companyName"),
        representativeFirstName = text("representativeFirstName"),
        representativeLastName = text("representativeLastName"),
        emailAddress = text("emailAddress"),
        contactNumber = text("contactNumber"),
        businessPermitNumber = text("businessPermitNumber"),
        providerType = text("providerType", "Airline"),
        password = text("password"),
        companyAddress = text("companyAddress"),
        approvalStatus = text("approvalStatus", "Pending")
    )

    private fun DocumentSnapshot.toStaff(): Staff = Staff(
        id = longId("id"),
        firstName = text("firstName"),
        lastName = text("lastName"),
        emailAddress = text("emailAddress"),
        contactNumber = text("contactNumber"),
        staffRole = text("staffRole", "Booking Staff"),
        password = text("password"),
        staffStatus = text("staffStatus", "Pending"),
        flightProviderId = long("flightProviderId"),
        flightProviderName = text("flightProviderName")
    )

    private fun DocumentSnapshot.toAirplane(): Airplane = Airplane(
        id = longId("id"),
        airplaneName = text("airplaneName"),
        airplaneModel = text("airplaneModel"),
        airplaneCode = text("airplaneCode"),
        maximumSeatCapacity = long("maximumSeatCapacity"),
        airplaneStatus = text("airplaneStatus", "Available"),
        approvalStatus = text("approvalStatus", "Pending"),
        flightProviderId = long("flightProviderId"),
        flightProviderName = text("flightProviderName")
    )

    private fun DocumentSnapshot.toFlight(): Flight = Flight(
        id = longId("id"),
        flightNumber = text("flightNumber"),
        origin = text("origin"),
        destination = text("destination"),
        maximumSeatCapacity = long("maximumSeatCapacity"),
        flightDate = text("flightDate"),
        flightTime = text("flightTime"),
        flightStatus = text("flightStatus", "Active"),
        approvalStatus = text("approvalStatus", "Pending"),
        flightProviderId = long("flightProviderId"),
        flightProviderName = text("flightProviderName"),
        airplaneId = long("airplaneId"),
        airplaneName = text("airplaneName"),
        airplaneCode = text("airplaneCode")
    )

    private fun DocumentSnapshot.toBooking(): Booking = Booking(
        bookingId = longId("bookingId"),
        userId = long("userId"),
        userFullName = text("userFullName"),
        userEmailAddress = text("userEmailAddress"),
        userPhoneNumber = text("userPhoneNumber"),
        flightId = long("flightId"),
        flightNumber = text("flightNumber"),
        origin = text("origin"),
        destination = text("destination"),
        flightDate = text("flightDate"),
        flightTime = text("flightTime"),
        flightProviderId = long("flightProviderId"),
        flightProviderName = text("flightProviderName"),
        passengerCount = long("passengerCount").coerceAtLeast(1L),
        bookingStatus = text("bookingStatus", "Pending"),
        paymentStatus = text("paymentStatus", "Unpaid"),
        receiptNumber = text("receiptNumber"),
        createdAt = text("createdAt"),
        approvedAt = text("approvedAt"),
        paidAt = text("paidAt")
    )

    private fun DocumentSnapshot.text(field: String, default: String = ""): String {
        return when (val value = get(field)) {
            is String -> value
            null -> default
            else -> value.toString()
        }
    }

    private fun DocumentSnapshot.long(field: String): Long {
        return when (val value = get(field)) {
            is Long -> value
            is Int -> value.toLong()
            is Double -> value.toLong()
            is Float -> value.toLong()
            is Number -> value.toLong()
            is String -> value.toLongOrNull() ?: 0L
            else -> 0L
        }
    }

    private fun DocumentSnapshot.longId(field: String): Long {
        val value = long(field)
        return if (value != 0L) value else id.toLongOrNull() ?: 0L
    }
}
