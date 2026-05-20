package com.kristransport

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

/**
 * Home ViewModel - Manages home screen state
 */
class HomeViewModel : ViewModel() {

    private val routeRepository = RouteRepository()
    private val rewardRepository = RewardRepository()

    private val _appState = MutableLiveData<AppState>()
    val appState: LiveData<AppState> = _appState

    private val _expandedRouteId = MutableLiveData<String?>()
    val expandedRouteId: LiveData<String?> = _expandedRouteId

    private val _routes = MutableLiveData<List<RouteInfo>>()
    val routes: LiveData<List<RouteInfo>> = _routes

    private val _isEligibleForReward = MutableLiveData<Boolean>()
    val isEligibleForReward: LiveData<Boolean> = _isEligibleForReward

    private val _remainingCarbon = MutableLiveData<Int>()
    val remainingCarbon: LiveData<Int> = _remainingCarbon

    init {
        _appState.value = AppState()
        _routes.value = routeRepository.getAllRoutes()
        updateRewardStatus()
    }

    fun toggleFavorite(routeId: String) {
        val current = _appState.value ?: return
        val updated = current.favorites.toMutableSet()
        if (updated.contains(routeId)) updated.remove(routeId) else updated.add(routeId)
        _appState.value = current.copy(favorites = updated)
    }

    fun toggleExpanded(routeId: String) {
        _expandedRouteId.value = if (_expandedRouteId.value == routeId) null else routeId
    }

    fun updateUserData(userData: UserData) {
        val current = _appState.value ?: return
        _appState.value = current.copy(userData = userData)
    }

    fun getFavoriteRoutes(): List<RouteInfo> {
        val current = _appState.value ?: return emptyList()
        return routeRepository.getFavoriteRoutes(current.favorites)
    }

    private fun updateRewardStatus() {
        val current = _appState.value ?: return
        _isEligibleForReward.value = rewardRepository.isEligibleForReward(current.weeklyCarbonUsed)
        _remainingCarbon.value = CarbonCalculator.remainingCarbon(current.weeklyCarbonUsed)
    }

    fun updateCarbonUsed(carbon: Int) {
        val current = _appState.value ?: return
        _appState.value = current.copy(weeklyCarbonUsed = carbon)
        updateRewardStatus()
    }
}

/**
 * Booking ViewModel - Manages booking process state
 */
class BookingViewModel : ViewModel() {

    private val routeRepository = RouteRepository()
    private val rewardRepository = RewardRepository()

    private val _bookingState = MutableLiveData<BookingState>()
    val bookingState: LiveData<BookingState> = _bookingState

    private val _total = MutableLiveData<Int>()
    val total: LiveData<Int> = _total

    init {
        _bookingState.value = BookingState()
    }

    fun selectRoute(routeId: String) {
        val current = _bookingState.value ?: return
        val route = routeRepository.getRouteById(routeId) ?: return
        _bookingState.value = current.copy(selectedRoute = route)
        calculateTotal()
    }

    fun applyPromoCode(code: String) {
        val current = _bookingState.value ?: return
        val discount = rewardRepository.validatePromoCode(code)
        _bookingState.value = current.copy(promoCode = code, discountAmount = discount)
        calculateTotal()
    }

    fun selectPaymentMethod(method: String) {
        val current = _bookingState.value ?: return
        _bookingState.value = current.copy(selectedPayment = method)
    }

    fun updatePickupLocation(location: String) {
        val current = _bookingState.value ?: return
        _bookingState.value = current.copy(pickupLocation = location)
    }

    fun updateDropoffLocation(location: String) {
        val current = _bookingState.value ?: return
        _bookingState.value = current.copy(dropoffLocation = location)
    }

    private fun calculateTotal() {
        val current = _bookingState.value ?: return
        val base = current.selectedRoute?.fare ?: 14
        _total.value = FareCalculator.calculateTotal(base, current.discountAmount)
    }

    fun resetBooking() {
        _bookingState.value = BookingState()
        _total.value = 0
    }
}

/**
 * Profile ViewModel - Manages profile screen state
 */
class ProfileViewModel : ViewModel() {

    private val userRepository = UserRepository()

    private val _userData = MutableLiveData<UserData>()
    val userData: LiveData<UserData> = _userData

    private val _editingField = MutableLiveData<String?>()
    val editingField: LiveData<String?> = _editingField

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    init {
        _userData.value = userRepository.getCurrentUser()
    }

    fun startEditing(field: String) {
        _editingField.value = field
    }

    fun cancelEditing() {
        _editingField.value = null
    }

    fun saveField(updated: UserData) {
        _isLoading.value = true
        userRepository.updateUser(updated)
        _userData.value = updated
        _editingField.value = null
        _isLoading.value = false
    }

    fun logout() {
        _isLoading.value = true
        userRepository.logout()
        _userData.value = UserData()
        _isLoading.value = false
    }

    fun deleteAccount(password: String): Boolean {
        return if (ValidationUtils.validatePassword(password) == null) {
            _isLoading.value = true
            userRepository.deleteAccount()
            _userData.value = UserData()
            _isLoading.value = false
            true
        } else {
            false
        }
    }

    fun updateUserField(field: String, value: String) {
        val current = _userData.value ?: return
        val updated = when (field) {
            "name" -> current.copy(fullName = value)
            "email" -> current.copy(email = value)
            "phone" -> current.copy(phone = value)
            "birthday" -> current.copy(birthday = value)
            "gender" -> current.copy(gender = value)
            else -> current
        }
        saveField(updated)
    }
}

/**
 * Auth ViewModel - Manages authentication state
 */
class AuthViewModel : ViewModel() {

    private val userRepository = UserRepository()

    private val _isLoggedIn = MutableLiveData<Boolean>()
    val isLoggedIn: LiveData<Boolean> = _isLoggedIn

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun login(email: String, password: String) {
        _isLoading.value = true
        val error = ValidationUtils.validateLoginForm(email, password)
        if (error != null) {
            _error.value = error
            _isLoading.value = false
            return
        }

        val success = userRepository.authenticateUser(email, password)
        _isLoggedIn.value = success
        _isLoading.value = false
    }

    fun register(username: String, email: String, password: String, confirmPassword: String) {
        _isLoading.value = true
        val error = ValidationUtils.validateRegisterForm(username, email, password, confirmPassword)
        if (error != null) {
            _error.value = error
            _isLoading.value = false
            return
        }

        val success = userRepository.registerUser(username, email, password)
        _isLoggedIn.value = success
        _isLoading.value = false
    }

    fun logout() {
        userRepository.logout()
        _isLoggedIn.value = false
    }

    fun clearError() {
        _error.value = ""
    }
}