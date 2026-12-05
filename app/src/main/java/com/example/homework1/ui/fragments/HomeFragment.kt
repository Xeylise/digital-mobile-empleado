package com.example.homework1.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import coil.decode.SvgDecoder
import coil.load
import com.example.homework1.R
import com.example.homework1.databinding.FragmentHomeBinding
import com.example.homework1.ui.viewmodel.EmployeeViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: EmployeeViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.logo.load("file:///android_asset/img/logo.svg") {
            decoderFactory(SvgDecoder.Factory())
        }

        viewModel.loadDashboardStats()
        viewModel.loadCases()

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.operatorName.collectLatest { name ->
                binding.greeting.text = "Hola, $name 👋"
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.dashboardStats.collectLatest { stats ->
                if (stats != null) {
                    binding.pendingCount.text = stats.optInt("pendingCases", 0).toString()
                    binding.reviewCount.text = stats.optInt("inReviewCases", 0).toString()
                    binding.completedCount.text = stats.optInt("approvedCases", 0).toString()
                    binding.rejectedCount.text = stats.optInt("rejectedCases", 0).toString()
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.cases.collectLatest { list ->
                val recentCards = listOf(
                    Triple(binding.recentCase1, binding.caseId1, Pair(binding.caseAccount1, binding.caseStatus1)),
                    Triple(binding.recentCase2, binding.caseId2, Pair(binding.caseAccount2, binding.caseStatus2)),
                    Triple(binding.recentCase3, binding.caseId3, Pair(binding.caseAccount3, binding.caseStatus3))
                )
                recentCards.forEachIndexed { idx, (card, textId, extraViews) ->
                    val (accountTv, statusTv) = extraViews
                    val c = list.getOrNull(idx)
                    if (c != null) {
                        card.visibility = View.VISIBLE
                        textId.text = c.caseNumber.ifBlank { "DV-${c.id}" }
                        accountTv.text = "Account: ${c.accountNumber} | ${c.playerName}"
                        statusTv.text = c.status.replace("_", " ").uppercase()

                        when (c.status.lowercase()) {
                            "approved", "completed" -> {
                                statusTv.setBackgroundResource(R.drawable.status_badge_high)
                                statusTv.setTextColor(resources.getColor(R.color.status_completed, null))
                            }
                            "rejected" -> {
                                statusTv.setBackgroundResource(R.drawable.status_badge_low)
                                statusTv.setTextColor(resources.getColor(R.color.status_rejected, null))
                            }
                            "pending" -> {
                                statusTv.setBackgroundResource(R.drawable.status_badge_pending)
                                statusTv.setTextColor(resources.getColor(R.color.status_pending, null))
                            }
                            "action_required" -> {
                                statusTv.setBackgroundResource(R.drawable.status_badge_info_requested)
                                statusTv.setTextColor(android.graphics.Color.parseColor("#FFD600"))
                            }
                            else -> {
                                statusTv.setBackgroundResource(R.drawable.status_badge_in_review)
                                statusTv.setTextColor(resources.getColor(R.color.status_in_review, null))
                            }
                        }

                        card.setOnClickListener {
                            viewModel.loadCaseDetail(c.id)
                            (parentFragment as? MainFragment)?.replaceFragment(CaseDetailFragment())
                        }
                    } else {
                        card.visibility = View.GONE
                    }
                }
            }
        }

        binding.viewAll.setOnClickListener {
            (parentFragment as? MainFragment)?.binding?.bottomNavigation?.selectedItemId = R.id.cases_dest
        }

        binding.btnQuickSearch.setOnClickListener {
            (parentFragment as? MainFragment)?.binding?.bottomNavigation?.selectedItemId = R.id.cases_dest
        }

        binding.btnQuickReports.setOnClickListener {
            (parentFragment as? MainFragment)?.binding?.bottomNavigation?.selectedItemId = R.id.reports_dest
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}