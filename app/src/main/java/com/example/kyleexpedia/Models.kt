package com.example.kyleexpedia

data class User(
    val userId: Long = 0L,
    val firstName: String = "",
    val lastName: String = "",
    val emailAddress: String = "",
    val phoneNumber: String = "",
    val password: String = "",
    val role: String = "Customer"
) {
    val fullName: String
        get() = listOf(firstName, lastName).filter { it.isNotBlank() }.joinToString(" ")
}

data class FlightProvider(
    val flightProviderId: Long = 0L,
    val companyName: String = "",
    val representativeFirstName: String = "",
    val representativeLastName: String = "",
    val emailAddress: String = "",
    val contactNumber: String = "",
    val businessPermitNumber: String = "",
    val providerType: String = "Airline",
    val password: String = "",
    val companyAddress: String = "",
    val approvalStatus: String = "Pending"
)

data class Staff(
    val id: Long = 0L,
    val firstName: String = "",
    val lastName: String = "",
    val emailAddress: String = "",
    val contactNumber: String = "",
    val staffRole: String = "Booking Staff",
    val password: String = "",
    val staffStatus: String = "Pending",
    val flightProviderId: Long = 0L,
    val flightProviderName: String = ""
) {
    val fullName: String
        get() = listOf(firstName, lastName).filter { it.isNotBlank() }.joinToString(" ")
}

data class Airplane(
    val id: Long = 0L,
    val airplaneName: String = "",
    val airplaneModel: String = "",
    val airplaneCode: String = "",
    val maximumSeatCapacity: Long = 0L,
    val airplaneStatus: String = "Available",
    val approvalStatus: String = "Pending",
    val flightProviderId: Long = 0L,
    val flightProviderName: String = ""
) {
    override fun toString(): String = "$airplaneName ($airplaneCode) - $approvalStatus"
}

data class Flight(
    val id: Long = 0L,
    val flightNumber: String = "",
    val origin: String = "",
    val destination: String = "",
    val maximumSeatCapacity: Long = 0L,
    val flightDate: String = "",
    val flightTime: String = "",
    val flightStatus: String = "Active",
    val approvalStatus: String = "Pending",
    val flightProviderId: Long = 0L,
    val flightProviderName: String = "",
    val airplaneId: Long = 0L,
    val airplaneName: String = "",
    val airplaneCode: String = ""
)

data class Booking(
    val bookingId: Long = 0L,
    val userId: Long = 0L,
    val userFullName: String = "",
    val userEmailAddress: String = "",
    val userPhoneNumber: String = "",
    val flightId: Long = 0L,
    val flightNumber: String = "",
    val origin: String = "",
    val destination: String = "",
    val flightDate: String = "",
    val flightTime: String = "",
    val flightProviderId: Long = 0L,
    val flightProviderName: String = "",
    val passengerCount: Long = 1L,
    val bookingStatus: String = "Pending",
    val paymentStatus: String = "Unpaid",
    val receiptNumber: String = "",
    val createdAt: String = "",
    val approvedAt: String = "",
    val paidAt: String = ""
)

sealed class LoginResult {
    data object Admin : LoginResult()
    data class Customer(val user: User) : LoginResult()
    data class Provider(val provider: FlightProvider) : LoginResult()
    data class StaffMember(val staff: Staff) : LoginResult()
}
