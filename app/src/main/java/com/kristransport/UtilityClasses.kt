package com.kristransport
/**
 * Carbon calculator utility for eco-friendly tracking
 */
object CarbonCalculator {
    private const val WEEKLY_LIMIT_KG = 50
    private const val STANDARD_JEEP_CARBON = 18

    fun isUnderWeeklyLimit(carbonUsed: Int): Boolean = carbonUsed < WEEKLY_LIMIT_KG

    fun remainingCarbon(carbonUsed: Int): Int = (WEEKLY_LIMIT_KG - carbonUsed).coerceAtLeast(0)

    fun savingsVsStandard(routeCarbon: Int): Int = (STANDARD_JEEP_CARBON - routeCarbon).coerceAtLeast(0)

    fun standardJeepCarbon(): Int = STANDARD_JEEP_CARBON
}

/**
 * Form validation utility
 */
object ValidationUtils {
    fun validateLoginForm(email: String, password: String): String? = when {
        email.isBlank() || password.isBlank() -> "Please enter all fields"
        password.length < 6 -> "Password must be at least 6 characters"
        else -> null
    }

    fun validateRegisterForm(
        username: String,
        email: String,
        password: String,
        confirmPassword: String
    ): String? = when {
        username.isBlank() || email.isBlank() || password.isBlank() || confirmPassword.isBlank() ->
            "Please fill all fields"
        password.length < 6 -> "Password must be at least 6 characters"
        password != confirmPassword -> "Passwords do not match"
        !email.contains("@") -> "Please enter valid email"
        else -> null
    }

    fun validatePassword(password: String): String? = when {
        password.isBlank() -> "Please enter password"
        password.length < 6 -> "Invalid password"
        else -> null
    }
}

/**
 * Fare calculator for payment processing
 */
object FareCalculator {
    private const val SERVICE_FEE = 2

    fun calculateTotal(baseFare: Int, discount: Int): Int =
        (baseFare + SERVICE_FEE - discount).coerceAtLeast(0)

    fun getServiceFee(): Int = SERVICE_FEE
}

/**
 * Extension functions for common operations
 */
object Extensions {
    fun Float.toPercentage(): String = String.format("%.1f%%", this)

    fun Int.toCurrency(): String = "₱$this"

    fun String.isValidEmail(): Boolean = this.contains("@") && this.contains(".")

    fun Int.formatTime(): String = "${this}min"
}
