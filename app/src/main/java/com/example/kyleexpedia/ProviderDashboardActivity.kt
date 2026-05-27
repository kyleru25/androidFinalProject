package com.example.kyleexpedia

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView

class ProviderDashboardActivity : BaseActivity() {
    private lateinit var provider: FlightProvider
    private lateinit var airplaneList: LinearLayout
    private lateinit var flightList: LinearLayout
    private lateinit var staffList: LinearLayout
    private lateinit var planeSpinner: Spinner
    private var approvedPlanes: List<Airplane> = emptyList()

    private lateinit var planeName: EditText
    private lateinit var planeModel: EditText
    private lateinit var planeCode: EditText
    private lateinit var planeCapacity: EditText
    private lateinit var planeStatus: EditText

    private lateinit var flightNumber: EditText
    private lateinit var origin: EditText
    private lateinit var destination: EditText
    private lateinit var flightDate: EditText
    private lateinit var flightTime: EditText
    private lateinit var flightStatus: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_provider_dashboard)
        setupSystemBars()

        provider = FlightProvider(
            flightProviderId = intent.getLongExtra("providerId", 0L),
            companyName = intent.getStringExtra("companyName") ?: "",
            emailAddress = intent.getStringExtra("emailAddress") ?: "",
            approvalStatus = "Approved"
        )

        findViewById<TextView>(R.id.tvProviderSubtitle).text = provider.companyName.ifBlank { provider.emailAddress }
        airplaneList = findViewById(R.id.airplaneList)
        flightList = findViewById(R.id.flightList)
        staffList = findViewById(R.id.staffList)
        planeSpinner = findViewById(R.id.spinnerPlane)

        planeName = findViewById(R.id.editPlaneName)
        planeModel = findViewById(R.id.editPlaneModel)
        planeCode = findViewById(R.id.editPlaneCode)
        planeCapacity = findViewById(R.id.editPlaneCapacity)
        planeStatus = findViewById(R.id.editPlaneStatus)

        flightNumber = findViewById(R.id.editFlightNumber)
        origin = findViewById(R.id.editOrigin)
        destination = findViewById(R.id.editDestination)
        flightDate = findViewById(R.id.editFlightDate)
        flightTime = findViewById(R.id.editFlightTime)
        flightStatus = findViewById(R.id.editFlightStatus)

        findViewById<Button>(R.id.btnRefreshDashboard).setOnClickListener { loadAll() }
        findViewById<Button>(R.id.btnSaveAirplane).setOnClickListener { saveAirplane() }
        findViewById<Button>(R.id.btnSaveFlight).setOnClickListener { saveFlight() }

        loadAll()
    }

    private fun saveAirplane() {
        repo.addAirplane(
            provider,
            planeName.text.toString(),
            planeModel.text.toString(),
            planeCode.text.toString(),
            planeCapacity.text.toString().toLongOrNull() ?: 0L,
            planeStatus.text.toString().ifBlank { "Available" },
            onSuccess = {
                toast("Airplane saved. Wait for admin approval.")
                planeName.text.clear(); planeModel.text.clear(); planeCode.text.clear(); planeCapacity.text.clear(); planeStatus.text.clear()
                loadAll()
            },
            onError = { toast(it) }
        )
    }

    private fun saveFlight() {
        val airplane = approvedPlanes.getOrNull(planeSpinner.selectedItemPosition)
        if (airplane == null) {
            toast("No approved airplane selected.")
            return
        }
        repo.addFlight(
            provider,
            airplane,
            flightNumber.text.toString(),
            origin.text.toString(),
            destination.text.toString(),
            flightDate.text.toString(),
            flightTime.text.toString(),
            flightStatus.text.toString().ifBlank { "Active" },
            onSuccess = {
                toast("Flight saved. Wait for admin approval.")
                flightNumber.text.clear(); origin.text.clear(); destination.text.clear(); flightDate.text.clear(); flightTime.text.clear(); flightStatus.text.clear()
                loadAll()
            },
            onError = { toast(it) }
        )
    }

    private fun loadAll() {
        loadAirplanes()
        loadFlights()
        loadStaff()
    }

    private fun loadAirplanes() {
        clear(airplaneList)
        smallText(airplaneList, "Loading airplanes...")
        repo.getAirplanesByProvider(provider.flightProviderId, onSuccess = { planes ->
            approvedPlanes = planes.filter { it.approvalStatus.equals("Approved", true) && it.airplaneStatus.equals("Available", true) }
            val labels = if (approvedPlanes.isEmpty()) listOf("No approved airplanes yet") else approvedPlanes.map { "${it.airplaneName} (${it.airplaneCode})" }
            planeSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, labels)

            clear(airplaneList)
            if (planes.isEmpty()) {
                emptyState(airplaneList, "No airplanes yet. Add one above to start creating flights.")
                return@getAirplanesByProvider
            }

            planes.forEach { airplane ->
                val card = card(airplaneList, airplane.airplaneName)
                infoRow(card, "Code", airplane.airplaneCode)
                infoRow(card, "Model", airplane.airplaneModel)
                infoRow(card, "Seats", airplane.maximumSeatCapacity.toString())
                statusPill(card, "Aircraft: ${airplane.airplaneStatus}", airplane.airplaneStatus)
                statusPill(card, "Approval: ${airplane.approvalStatus}", airplane.approvalStatus)
                secondaryButton(card, "Delete airplane") {
                    repo.deleteAirplane(airplane.id, onSuccess = { toast("Airplane deleted."); loadAll() }, onError = { toast(it) })
                }
            }
        }, onError = { clear(airplaneList); emptyState(airplaneList, it) })
    }

    private fun loadFlights() {
        clear(flightList)
        smallText(flightList, "Loading flights...")
        repo.getFlightsByProvider(provider.flightProviderId, onSuccess = { flights ->
            clear(flightList)
            if (flights.isEmpty()) {
                emptyState(flightList, "No flights yet. Create one after an airplane is approved.")
                return@getFlightsByProvider
            }

            flights.forEach { flight ->
                val card = card(flightList, "${flight.origin} → ${flight.destination}")
                infoRow(card, "Flight", flight.flightNumber)
                infoRow(card, "Schedule", "${flight.flightDate} • ${flight.flightTime}")
                infoRow(card, "Airplane", "${flight.airplaneName} (${flight.airplaneCode})")
                infoRow(card, "Seats", flight.maximumSeatCapacity.toString())
                statusPill(card, "Flight: ${flight.flightStatus}", flight.flightStatus)
                statusPill(card, "Approval: ${flight.approvalStatus}", flight.approvalStatus)
                secondaryButton(card, "Delete flight") {
                    repo.deleteFlight(flight.id, onSuccess = { toast("Flight deleted."); loadAll() }, onError = { toast(it) })
                }
            }
        }, onError = { clear(flightList); emptyState(flightList, it) })
    }

    private fun loadStaff() {
        clear(staffList)
        smallText(staffList, "Loading staff requests...")
        repo.getStaffByProvider(provider.flightProviderId, onSuccess = { staffMembers ->
            clear(staffList)
            if (staffMembers.isEmpty()) {
                emptyState(staffList, "No staff accounts yet.")
                return@getStaffByProvider
            }

            staffMembers.forEach { staff ->
                val card = card(staffList, staff.fullName)
                infoRow(card, "Email", staff.emailAddress)
                infoRow(card, "Contact", staff.contactNumber)
                infoRow(card, "Role", staff.staffRole)
                statusPill(card, "Status: ${staff.staffStatus}", staff.staffStatus)
                if (staff.staffStatus.equals("Pending", true)) {
                    rowButtons(card, "Approve", "Reject", left = {
                        repo.updateStaffStatus(staff.id, "Active", { toast("Staff approved."); loadStaff() }, { toast(it) })
                    }, right = {
                        repo.updateStaffStatus(staff.id, "Rejected", { toast("Staff rejected."); loadStaff() }, { toast(it) })
                    })
                }
            }
        }, onError = { clear(staffList); emptyState(staffList, it) })
    }
}
