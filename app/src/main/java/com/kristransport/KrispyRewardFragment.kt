package com.kristransport

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController

/**
 * KrispyRewardFragment - Display and claim eco-friendly rewards
 */
class KrispyRewardFragment : Fragment() {

    private val homeViewModel: HomeViewModel by viewModels()
    private val rewardRepository = RewardRepository()
    private lateinit var btnClaim: Button
    private lateinit var tvVoucherCode: TextView
    private var claimed = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_krispy_reward, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initializeViews(view)
        setupClickListeners(view)
    }

    private fun initializeViews(view: View) {
        btnClaim = view.findViewById(R.id.btn_claim)
        tvVoucherCode = view.findViewById(R.id.tv_voucher_code)

        // Set voucher code
        tvVoucherCode.text = rewardRepository.getRewardVoucherCode()
    }

    private fun setupClickListeners(view: View) {
        btnClaim.setOnClickListener {
            claimReward()
        }

        val btnBackHome: Button = view.findViewById(R.id.btn_back_home)
        btnBackHome.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun claimReward() {
        if (!claimed) {
            claimed = true
            btnClaim.text = getString(R.string.reward_claimed)
            btnClaim.isEnabled = false
            btnClaim.setTextColor(requireContext().getColor(R.color.text_secondary))
        }
    }
}