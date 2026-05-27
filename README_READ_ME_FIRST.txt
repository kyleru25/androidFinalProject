KYLE EXPEDIA ANDROID KOTLIN - XML LAYOUT VERSION

This version was updated to use separate XML layout files instead of building every screen directly in Kotlin.

IMPORTANT FIREBASE NOTE
- The existing app/google-services.json file was kept in the project.
- Package name remains: com.example.kyleexpedia
- Do not replace google-services.json unless you are changing to another Firebase project.

ANDROID STUDIO VERSION
- Supported target: Android Studio Iguana 2023.2.1
- Gradle: 8.4
- Android Gradle Plugin: 8.3.2
- Kotlin: 1.9.22

MAIN XML FILES
- app/src/main/res/layout/activity_main.xml
- app/src/main/res/layout/activity_login.xml
- app/src/main/res/layout/activity_customer_register.xml
- app/src/main/res/layout/activity_provider_register.xml
- app/src/main/res/layout/activity_staff_register.xml
- app/src/main/res/layout/activity_customer_dashboard.xml
- app/src/main/res/layout/activity_provider_dashboard.xml
- app/src/main/res/layout/activity_staff_dashboard.xml
- app/src/main/res/layout/activity_admin_dashboard.xml

DESIGN FILES
- app/src/main/res/drawable/bg_hero.xml
- app/src/main/res/drawable/bg_card.xml
- app/src/main/res/drawable/bg_input.xml
- app/src/main/res/drawable/bg_primary_button.xml
- app/src/main/res/drawable/bg_secondary_button.xml
- app/src/main/res/drawable/bg_tab_active.xml
- app/src/main/res/drawable/bg_tab_inactive.xml

FIREBASE COLLECTIONS USED
- users
- flightProviders
- staff
- planes
- flights
- bookings
- payments

ADMIN LOGIN
Email: admin@expedia.com
Password: admin123

TESTING FLOW
1. Open the project in Android Studio Iguana.
2. Wait for Gradle sync to finish.
3. Run the app.
4. Register a flight provider.
5. Login as admin and approve the provider.
6. Login as provider and add an airplane.
7. Login as admin and approve the airplane.
8. Login as provider and create a flight.
9. Login as admin and approve the flight.
10. Register/login as customer and book the flight.
11. Login as staff/provider flow to approve bookings.

NOTE
Dynamic list cards such as flight results, booking cards, approval cards, and status cards are still generated in Kotlin because their quantity depends on Firebase records. The main screen layouts and forms are now separated into XML files.
