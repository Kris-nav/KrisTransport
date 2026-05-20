package com.kristransport

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class HomeFragment : Fragment() {

    private val homeViewModel: HomeViewModel by viewModels()
    private lateinit var routeAdapter: RouteAdapter
    private lateinit var rvRoutes: RecyclerView
    private lateinit var tvGreeting: TextView
    private lateinit var tvUserName: TextView
    private lateinit var tvCarbonAmount: TextView
    private lateinit var tvCarbonStatus: TextView
    private lateinit var tvCarbonLeft: TextView
    private lateinit var btnClaimReward: Button
    private lateinit var ecoBannerContainer: FrameLayout
    private lateinit var progressBar: ProgressBar

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initializeViews(view)
        setupRecyclerView()
        observeViewModel()
        setupBottomNavigation(view)
    }

    private fun initializeViews(view: View) {
        tvGreeting = view.findViewById(R.id.tv_greeting)
        tvUserName = view.findViewById(R.id.tv_user_name)
        tvCarbonAmount = view.findViewById(R.id.tv_carbon_amount)
        tvCarbonStatus = view.findViewById(R.id.tv_carbon_status)
        tvCarbonLeft = view.findViewById(R.id.tv_carbon_left)
        btnClaimReward = view.findViewById(R.id.btn_claim_reward)
        ecoBannerContainer = view.findViewById(R.id.eco_banner_container)
        rvRoutes = view.findViewById(R.id.rv_routes)
        progressBar = view.findViewById(R.id.progress_bar)

        homeViewModel.appState.observe(viewLifecycleOwner) { appState ->
            val firstName = appState.userData.fullName.split(" ").firstOrNull() ?: "User"
            tvUserName.text = firstName
        }

        btnClaimReward.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_krispyRewardFragment)
        }
    }

    private fun setupRecyclerView() {
        routeAdapter = RouteAdapter(
            routes = emptyList(),
            onFavoriteClick = { routeId -> homeViewModel.toggleFavorite(routeId) },
            onExpandClick = { routeId -> homeViewModel.toggleExpanded(routeId) },
            onBookClick = { routeId ->
                val bundle = Bundle().apply { putString("routeId", routeId) }
                findNavController().navigate(R.id.action_homeFragment_to_paymentFragment, bundle)
            },
            favoriteIds = emptySet()
        )

        rvRoutes.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = routeAdapter
        }
    }

    private fun observeViewModel() {
        homeViewModel.routes.observe(viewLifecycleOwner) { routes ->
            routeAdapter.updateRoutes(routes)
        }

        homeViewModel.appState.observe(viewLifecycleOwner) { appState ->
            val carbon = appState.weeklyCarbonUsed
            tvCarbonAmount.text = "$carbon kg CO₂"

            val isGood = CarbonCalculator.isUnderWeeklyLimit(carbon)
            tvCarbonStatus.text = if (isGood) "✓" else "!"
            tvCarbonStatus.setTextColor(
                requireContext().getColor(if (isGood) R.color.eco_green_light else R.color.text_error)
            )

            val remaining = CarbonCalculator.remainingCarbon(carbon)
            tvCarbonLeft.text = "${remaining}kg carbon left!"
            ecoBannerContainer.visibility = if (isGood) View.VISIBLE else View.GONE
            routeAdapter.updateFavorites(appState.favorites)
        }

        homeViewModel.isEligibleForReward.observe(viewLifecycleOwner) { isEligible ->
            btnClaimReward.isEnabled = isEligible
        }
    }

    private fun setupBottomNavigation(view: View) {
        // Home tab - already here, do nothing
        view.findViewById<View>(R.id.tab_home).setOnClickListener { }

        view.findViewById<View>(R.id.tab_favorites).setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_favoritesFragment)
        }
        view.findViewById<View>(R.id.tab_orders).setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_ordersFragment)
        }
        view.findViewById<View>(R.id.tab_settings).setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_settingsFragment)
        }
    }
}