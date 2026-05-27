package com.example.kyleexpedia

import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout

class AdminDashboardActivity : BaseActivity() {
    private lateinit var providerList: LinearLayout
    private lateinit var airplaneList: LinearLayout
    private lateinit var flightList: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_dashboard)
        setupSystemBars()

        providerList = findViewById(R.id.providerList)
        airplaneList = findViewById(R.id.airplaneList)
        flightList = findViewById(R.id.flightList)
        findViewById<Button>(R.id.btnRefreshDashboard).setOnClickListener { loadAll() }
        loadAll()
    }

    private fun loadAll() {
        loadProviders()
        loadAirplanes()
        loadFlights()
    }

    private fun loadProviders() {
        clear(providerList)
        smallText(providerList, "Loading providers...")
        repo.getPendingProviders(onSuccess = { providers ->
            clear(providerList)
            if (providers.isEmpty()) {
                emptyState(providerList, "No provider registrations are pending.")
            }
            providers.forEach { provider ->
                val card = card(providerList, provider.companyName)
                infoRow(card, "Representative", "${provider.representativeFirstName} ${provider.representativeLastName}")
                infoRow(card, "Email", provider.emailAddress)
                infoRow(card, "Permit", provider.businessPermitNumber)
                statusPill(card, "Status: ${provider.approvalStatus}", provider.approvalStatus)
                rowButtons(card, "Approve", "Reject", left = {
                    repo.updateProviderStatus(provider.flightProviderId, "Approved", { toast("Provider approved."); loadAll() }, { toast(it) })
                }, right = {
                    repo.updateProviderStatus(provider.flightProviderId, "Rejected", { toast("Provider rejected."); loadAll() }, { toast(it) })
                })
            }
        }, onError = { clear(providerList); emptyState(providerList, it) })
    }

    private fun loadAirplanes() {
        clear(airplaneList)
        smallText(airplaneList, "Loading airplanes...")
        repo.getPendingAirplanes(onSuccess = { airplanes ->
            clear(airplaneList)
            if (airplanes.isEmpty()) {
                emptyState(airplaneList, "No airplane approvals are pending.")
            }
            airplanes.forEach { airplane ->
                val card = card(airplaneList, airplane.airplaneName)
                infoRow(card, "Code", airplane.airplaneCode)
                infoRow(card, "Model", airplane.airplaneModel)
                infoRow(card, "Seats", airplane.maximumSeatCapacity.toString())
                infoRow(card, "Provider", airplane.flightProviderName)
                statusPill(card, "Status: ${airplane.approvalStatus}", airplane.approvalStatus)
                rowButtons(card, "Approve", "Reject", left = {
                    repo.updateAirplaneStatus(airplane.id, "Approved", { toast("Airplane approved."); loadAll() }, { toast(it) })
                }, right = {
                    repo.updateAirplaneStatus(airplane.id, "Rejected", { toast("Airplane rejected."); loadAll() }, { toast(it) })
                })
            }
        }, onError = { clear(airplaneList); emptyState(airplaneList, it) })
    }

    private fun loadFlights() {
        clear(flightList)
        smallText(flightList, "Loading flights...")
        repo.getPendingFlights(onSuccess = { flights ->
            clear(flightList)
            if (flights.isEmpty()) {
                emptyState(flightList, "No flight approvals are pending.")
            }
            flights.forEach { flight ->
                val card = card(flightList, "${flight.origin} → ${flight.destination}")
                infoRow(card, "Flight", flight.flightNumber)
                infoRow(card, "Schedule", "${flight.flightDate} • ${flight.flightTime}")
                infoRow(card, "Airplane", "${flight.airplaneName} (${flight.airplaneCode})")
                infoRow(card, "Provider", flight.flightProviderName)
                statusPill(card, "Status: ${flight.approvalStatus}", flight.approvalStatus)
                rowButtons(card, "Approve", "Reject", left = {
                    repo.updateFlightStatus(flight.id, "Approved", { toast("Flight approved."); loadAll() }, { toast(it) })
                }, right = {
                    repo.updateFlightStatus(flight.id, "Rejected", { toast("Flight rejected."); loadAll() }, { toast(it) })
                })
            }
        }, onError = { clear(flightList); emptyState(flightList, it) })
    }
}
