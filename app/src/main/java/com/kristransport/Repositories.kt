package com.kristransport

/**
 * Route Repository - Handles route data operations
 */
class RouteRepository {

    fun getAllRoutes(): List<RouteInfo> = listOf(
        RouteInfo("route_01c", "01C", "Lahug - Talamban", "12 min", 14, 4.6f, 8, 18, false, android.R.color.holo_orange_dark),
        RouteInfo("route_01k", "01K", "Cebu City - Talamban", "18 min", 16, 4.5f, 6, 22, false, android.R.color.holo_orange_dark),
        RouteInfo("route_03a", "03A", "Baseline - Pit Os", "15 min", 15, 4.4f, 7, 19, false, android.R.color.holo_orange_dark),
        RouteInfo("route_04m", "04M", "Mandaue - Colon", "20 min", 18, 4.7f, 9, 8, true, android.R.color.holo_green_light),
        RouteInfo("route_06b", "06B", "Banilad - Apas", "25 min", 20, 4.3f, 5, 25, false, android.R.color.holo_orange_dark),
        RouteInfo("route_07b", "07B", "Busay - Carbon", "30 min", 22, 4.5f, 8, 28, false, android.R.color.holo_orange_dark),
        RouteInfo("route_21", "21", "Kasambagan - Mambaling", "22 min", 19, 4.4f, 7, 21, false, android.R.color.holo_orange_dark),
        RouteInfo("route_23", "23", "Bus Terminal - South", "45 min", 30, 4.8f, 10, 35, false, android.R.color.holo_orange_dark),
        RouteInfo("route_24", "24", "Cebu - Naga", "35 min", 25, 4.5f, 6, 32, false, android.R.color.holo_orange_dark)
    )

    fun getRouteById(id: String): RouteInfo? =
        getAllRoutes().find { it.id == id }

    fun getFavoriteRoutes(favoriteIds: Set<String>): List<RouteInfo> =
        getAllRoutes().filter { favoriteIds.contains(it.id) }
}

/**
 * Location Repository - Handles location data operations
 */
class LocationRepository {

    fun getCebuLocations(): List<LocationData> = listOf(
        LocationData("loc_1", "Cebu Institute of Technology University", "N. Bacalso Ave, Cebu City", "2.6 km"),
        LocationData("loc_2", "SM City Cebu", "North Reclamation Area", "3.5 km"),
        LocationData("loc_3", "Ayala Center Cebu", "Cardinal Rosales Ave", "2.1 km"),
        LocationData("loc_4", "IT Park Cebu", "Lahug, Cebu City", "4.2 km"),
        LocationData("loc_5", "Mactan International Airport", "Lapu-Lapu City", "15.8 km")
    )

    fun searchLocations(query: String): List<LocationData> =
        getCebuLocations().filter {
            it.name.contains(query, ignoreCase = true) || it.address.contains(query, ignoreCase = true)
        }
}

/**
 * User Repository - Handles user data operations
 */
class UserRepository {

    private var currentUser = UserData()

    fun getCurrentUser(): UserData = currentUser

    fun updateUser(updated: UserData) {
        currentUser = updated
    }

    fun logout() {
        currentUser = UserData()
    }

    fun deleteAccount() {
        currentUser = UserData()
    }

    fun authenticateUser(email: String, password: String): Boolean {
        // Mock authentication
        return email.isNotEmpty() && password.length >= 6
    }

    fun registerUser(username: String, email: String, password: String): Boolean {
        // Mock registration
        return username.isNotEmpty() && email.isNotEmpty() && password.length >= 6
    }
}

/**
 * Reward Repository - Handles reward and promo operations
 */
class RewardRepository {

    private val validPromoCodes = mapOf(
        "SAVE10" to 2,
        "KRISPY2024ECO" to 3
    )

    fun validatePromoCode(code: String): Int =
        validPromoCodes[code.uppercase()] ?: 0

    fun getRewardVoucherCode(): String = "KRISPY2024ECO"

    fun isEligibleForReward(weeklyCarbonKg: Int): Boolean = weeklyCarbonKg < 50

    fun claimReward(userId: String): Boolean {
        // Mock reward claiming
        return true
    }
}