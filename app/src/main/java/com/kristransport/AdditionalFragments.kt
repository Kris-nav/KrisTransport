package com.kristransport

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog

// ============ REGISTER FRAGMENT ============
class RegisterFragment : Fragment() {

    private lateinit var etUsername: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var btnRegister: Button
    private lateinit var tvLoginLink: TextView

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_register, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        etUsername = view.findViewById(R.id.et_username)
        etEmail = view.findViewById(R.id.et_email)
        etPassword = view.findViewById(R.id.et_password)
        etConfirmPassword = view.findViewById(R.id.et_confirm_password)
        btnRegister = view.findViewById(R.id.btn_register)
        tvLoginLink = view.findViewById(R.id.tv_login_link)

        btnRegister.setOnClickListener { /* Handle registration */ }
        tvLoginLink.setOnClickListener { findNavController().navigateUp() }
    }
}

// ============ FAVORITES FRAGMENT ============
class FavoritesFragment : Fragment() {

    private val homeViewModel: HomeViewModel by viewModels()
    private lateinit var routeAdapter: RouteAdapter
    private lateinit var rvFavorites: RecyclerView
    private lateinit var tvEmpty: View
    private lateinit var btnAddFavorite: Button

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_favorites, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvFavorites = view.findViewById(R.id.rv_favorites)
        tvEmpty = view.findViewById(R.id.tv_empty_message)
        btnAddFavorite = view.findViewById(R.id.btn_add_favorite)

        setupRecyclerView()
        observeViewModel()
        setupBottomNavigation(view)

        // Show bottom sheet when Add to Favorites is clicked
        btnAddFavorite.setOnClickListener {
            showAddFavoriteBottomSheet()
        }
    }

    private fun showAddFavoriteBottomSheet() {
        val bottomSheet = BottomSheetDialog(requireContext())
        val sheetView = layoutInflater.inflate(R.layout.dialog_add_favorite, null)

        sheetView.findViewById<View>(R.id.btn_add_route).setOnClickListener {
            bottomSheet.dismiss()
            findNavController().navigate(R.id.action_favoritesFragment_to_addFavoriteRouteFragment)
        }

        sheetView.findViewById<View>(R.id.btn_add_address).setOnClickListener {
            bottomSheet.dismiss()
            // Address feature - show toast or navigate
        }

        bottomSheet.setContentView(sheetView)
        bottomSheet.show()
    }

    private fun setupRecyclerView() {
        routeAdapter = RouteAdapter(
            routes = emptyList(),
            onFavoriteClick = { routeId -> homeViewModel.toggleFavorite(routeId) },
            onExpandClick = { routeId -> homeViewModel.toggleExpanded(routeId) },
            onBookClick = { routeId ->
                val bundle = Bundle().apply { putString("routeId", routeId) }
                findNavController().navigate(R.id.action_favoritesFragment_to_paymentFragment, bundle)
            },
            favoriteIds = emptySet()
        )
        rvFavorites.adapter = routeAdapter
    }

    private fun observeViewModel() {
        homeViewModel.appState.observe(viewLifecycleOwner) { appState ->
            val favorites = homeViewModel.getFavoriteRoutes()
            if (favorites.isEmpty()) {
                tvEmpty.visibility = View.VISIBLE
                rvFavorites.visibility = View.GONE
            } else {
                tvEmpty.visibility = View.GONE
                rvFavorites.visibility = View.VISIBLE
                routeAdapter.updateRoutes(favorites)
            }
        }
    }

    private fun setupBottomNavigation(view: View) {
        view.findViewById<View>(R.id.tab_home).setOnClickListener {
            findNavController().navigate(R.id.action_favoritesFragment_to_homeFragment)
        }
        view.findViewById<View>(R.id.tab_orders).setOnClickListener {
            findNavController().navigate(R.id.action_favoritesFragment_to_ordersFragment)
        }
        view.findViewById<View>(R.id.tab_settings).setOnClickListener {
            findNavController().navigate(R.id.action_favoritesFragment_to_settingsFragment)
        }
    }
}

// ============ ADD FAVORITE ROUTE FRAGMENT ============
class AddFavoriteRouteFragment : Fragment() {

    private var selectedRouteId: String? = null
    private val routeCheckIds = mapOf(
        R.id.route_01c to R.id.check_01c,
        R.id.route_01k to R.id.check_01k,
        R.id.route_04m to R.id.check_04m,
        R.id.route_06b to R.id.check_06b,
        R.id.route_07b to R.id.check_07b,
        R.id.route_23 to R.id.check_23
    )
    private val routeIds = mapOf(
        R.id.route_01c to "route_01c",
        R.id.route_01k to "route_01k",
        R.id.route_04m to "route_04m",
        R.id.route_06b to "route_06b",
        R.id.route_07b to "route_07b",
        R.id.route_23 to "route_23"
    )

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_add_favorite_route, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etName = view.findViewById<EditText>(R.id.et_favorite_name)
        val btnSave = view.findViewById<Button>(R.id.btn_save_favorite)

        // Back button
        view.findViewById<View>(R.id.btn_back).setOnClickListener {
            findNavController().navigateUp()
        }

        // Route selection
        routeIds.forEach { (viewId, routeId) ->
            view.findViewById<View>(viewId).setOnClickListener {
                selectRoute(view, viewId, routeId)
            }
        }

        // Save button
        btnSave.setOnClickListener {
            val name = etName.text.toString()
            if (name.isNotBlank() && selectedRouteId != null) {
                // TODO: Save to favorites list
                findNavController().navigate(R.id.action_addFavoriteRouteFragment_to_favoritesFragment)
            }
        }
    }

    private fun selectRoute(view: View, selectedViewId: Int, routeId: String) {
        // Reset all checks
        routeCheckIds.values.forEach { checkId ->
            view.findViewById<TextView>(checkId).text = "○"
        }
        // Set selected
        routeCheckIds[selectedViewId]?.let { checkId ->
            view.findViewById<TextView>(checkId).text = "●"
        }
        selectedRouteId = routeId
    }
}

// ============ SETTINGS FRAGMENT (now includes Profile) ============
class SettingsFragment : Fragment() {

    private val profileViewModel: ProfileViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Observe user data to show in settings header
        profileViewModel.userData.observe(viewLifecycleOwner) { userData ->
            view.findViewById<TextView>(R.id.tv_user_name).text = userData.fullName
            view.findViewById<TextView>(R.id.tv_email).text = userData.email
        }

        // Profile card click → go to profile detail
        view.findViewById<View>(R.id.btn_profile).setOnClickListener {
            findNavController().navigate(R.id.action_settingsFragment_to_profileFragment)
        }

        // Logout click
        view.findViewById<View>(R.id.btn_logout).setOnClickListener {
            profileViewModel.logout()
            findNavController().navigate(R.id.action_settingsFragment_to_loginFragment)
        }

        setupBottomNavigation(view)
    }

    private fun setupBottomNavigation(view: View) {
        view.findViewById<View>(R.id.tab_home).setOnClickListener {
            findNavController().navigate(R.id.action_settingsFragment_to_homeFragment)
        }
        view.findViewById<View>(R.id.tab_favorites).setOnClickListener {
            findNavController().navigate(R.id.action_settingsFragment_to_favoritesFragment)
        }
        view.findViewById<View>(R.id.tab_orders).setOnClickListener {
            findNavController().navigate(R.id.action_settingsFragment_to_ordersFragment)
        }
    }
}

// ============ ORDERS FRAGMENT ============
class OrdersFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_orders, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupBottomNavigation(view)
    }

    private fun setupBottomNavigation(view: View) {
        view.findViewById<View>(R.id.tab_home).setOnClickListener {
            findNavController().navigate(R.id.action_ordersFragment_to_homeFragment)
        }
        view.findViewById<View>(R.id.tab_favorites).setOnClickListener {
            findNavController().navigate(R.id.action_ordersFragment_to_favoritesFragment)
        }
        view.findViewById<View>(R.id.tab_settings).setOnClickListener {
            findNavController().navigate(R.id.action_ordersFragment_to_settingsFragment)
        }
    }
}

// ============ PROFILE FRAGMENT ============
class ProfileFragment : Fragment() {

    private val profileViewModel: ProfileViewModel by viewModels()
    private lateinit var tvUserName: TextView
    private lateinit var tvEmail: TextView
    private lateinit var tvPhone: TextView
    private lateinit var btnLogout: Button
    private lateinit var btnDeleteAccount: Button

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvUserName = view.findViewById(R.id.tv_user_name)
        tvEmail = view.findViewById(R.id.tv_email)
        tvPhone = view.findViewById(R.id.tv_phone)
        btnLogout = view.findViewById(R.id.btn_logout)
        btnDeleteAccount = view.findViewById(R.id.btn_delete_account)

        btnLogout.setOnClickListener {
            profileViewModel.logout()
            findNavController().navigate(R.id.action_profileFragment_to_loginFragment)
        }

        btnDeleteAccount.setOnClickListener {
            findNavController().navigate(R.id.action_profileFragment_to_deleteConfirmationFragment)
        }

        profileViewModel.userData.observe(viewLifecycleOwner) { userData ->
            tvUserName.text = userData.fullName
            tvEmail.text = userData.email
            tvPhone.text = userData.phone
        }
    }
}

// ============ PAYMENT FRAGMENT ============
class PaymentFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_payment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<Button>(R.id.confirmPaymentButton)?.setOnClickListener {
            findNavController().navigate(R.id.action_paymentFragment_to_trackingFragment)
        }
    }
}

// ============ TRACKING FRAGMENT ============
class TrackingFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_tracking, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<Button>(R.id.rideCompleteButton)?.setOnClickListener {
            findNavController().navigate(R.id.action_trackingFragment_to_ratingFragment)
        }
    }
}

// ============ RATING FRAGMENT ============
class RatingFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_rating, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<Button>(R.id.submitRatingButton)?.setOnClickListener {
            findNavController().navigate(R.id.action_ratingFragment_to_homeFragment)
        }
    }
}

// ============ DELETE CONFIRMATION FRAGMENT ============
class DeleteConfirmationFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_delete_confirmation, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<Button>(R.id.btn_confirm)?.setOnClickListener {
            findNavController().navigate(R.id.action_deleteConfirmationFragment_to_deletePasswordFragment)
        }
        view.findViewById<Button>(R.id.btn_cancel)?.setOnClickListener {
            findNavController().navigateUp()
        }
    }
}

// ============ DELETE PASSWORD FRAGMENT ============
class DeletePasswordFragment : Fragment() {

    private val profileViewModel: ProfileViewModel by viewModels()
    private lateinit var etPassword: EditText
    private lateinit var btnDelete: Button

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_delete_password, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        etPassword = view.findViewById(R.id.et_password)
        btnDelete = view.findViewById(R.id.btn_delete)

        btnDelete.setOnClickListener {
            val password = etPassword.text.toString()
            val success = profileViewModel.deleteAccount(password)
            if (success) {
                findNavController().navigate(R.id.action_deletePasswordFragment_to_loginFragment)
            }
        }
    }
}