package com.kristransport

/**
 * User data model for profile management
 */
data class UserData(
    val userId: String = "",
    val fullName: String = "Kristoferson S. Navarro",
    val email: String = "user@example.com",
    val phone: String = "+63 96-198 96308",
    val birthday: String = "MM/DD/YYYY",
    val gender: String = "Male"
)

/**
 * Route information data model
 */
data class RouteInfo(
    val id: String,
    val number: String,
    val name: String,
    val time: String,
    val fare: Int,
    val rating: Float,
    val available: Int,
    val carbon: Int,
    val isEJeep: Boolean,
    val badgeColor: Int// Use Int for color resources instead of Color
)

/**
 * Location data model for pickup/dropoff locations
 */
data class LocationData(
    val id: String,
    val name: String,
    val address: String,
    val distance: String,
    val isFavorite: Boolean = false
)

/**
 * Booking data model for storing booking information
 */
data class BookingData(
    val bookingId: String = "",
    val routeId: String = "",
    val pickupLocation: String = "",
    val dropoffLocation: String = "",
    val fare: Int = 0,
    val paymentMethod: String = "cash",
    val status: BookingStatus = BookingStatus.PENDING
)

/**
 * Booking status enumeration
 */
enum class BookingStatus {
    PENDING,
    CONFIRMED,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED
}

/**
 * Payment method enumeration
 */
enum class PaymentMethod(val label: String, val icon: String) {
    CASH("Cash", "💵"),
    CARD("Credit Card", "💳"),
    KRIS_WALLET("KRIS Wallet", "📱"),
    GCASH("GCash", "📲")
}

/**
 * UI State wrapper for handling loading, success, and error states
 */
sealed class UiState<out T> {
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}

/**
 * App-wide state for shared data
 */
data class AppState(
    val userData: UserData = UserData(),
    val favorites: Set<String> = emptySet(),
    val weeklyCarbonUsed: Int = 38
)

/**
 * Booking state for booking process
 */
data class BookingState(
    val selectedRoute: RouteInfo? = null,
    val pickupLocation: String = "Lahug Main Road",
    val dropoffLocation: String = "",
    val promoCode: String = "",
    val discountAmount: Int = 0,
    val selectedPayment: String = "cash"
)
