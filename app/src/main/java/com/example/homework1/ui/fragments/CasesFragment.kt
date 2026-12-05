package com.example.homework1.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.example.homework1.R
import com.example.homework1.databinding.FragmentCasesListBinding
import com.example.homework1.ui.viewmodel.EmployeeViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

private data class CaseViewHolder(
    val container: View,
    val idTv: android.widget.TextView,
    val accountTv: android.widget.TextView,
    val typeTv: android.widget.TextView,
    val priorityTv: android.widget.TextView,
    val statusTv: android.widget.TextView
)

class CasesFragment : Fragment() {

    private var _binding: FragmentCasesListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: EmployeeViewModel by activityViewModels()

    private var currentStatusFilter = ""
    private var currentSearchQuery = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCasesListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.loadCases()

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.cases.collectLatest { list ->
                val items = listOf(
                    CaseViewHolder(binding.caseItem1, binding.caseId1, binding.caseAccount1, binding.caseType1, binding.casePriority1, binding.caseStatus1),
                    CaseViewHolder(binding.caseItem2, binding.caseId2, binding.caseAccount2, binding.caseType2, binding.casePriority2, binding.caseStatus2),
                    CaseViewHolder(binding.caseItem3, binding.caseId3, binding.caseAccount3, binding.caseType3, binding.casePriority3, binding.caseStatus3)
                )
                items.forEachIndexed { idx, item ->
                    val caseItem = list.getOrNull(idx)
                    if (caseItem != null) {
                        item.container.visibility = View.VISIBLE
                        item.idTv.text = caseItem.caseNumber.ifBlank { "DV-${caseItem.id}" }
                        val playerText = if (caseItem.playerName.isNotBlank()) " | Player: ${caseItem.playerName}" else ""
                        item.accountTv.text = "Account: ${caseItem.accountNumber}$playerText"
                        item.typeTv.text = caseItem.reason.replace("_", " ").replaceFirstChar { it.uppercase() }
                        item.priorityTv.text = "● ${caseItem.priority.replaceFirstChar { it.uppercase() }}"

                        when (caseItem.priority.lowercase()) {
                            "high", "critical" -> item.priorityTv.setTextColor(resources.getColor(R.color.status_rejected, null))
                            "low" -> item.priorityTv.setTextColor(resources.getColor(R.color.status_completed, null))
                            else -> item.priorityTv.setTextColor(resources.getColor(R.color.status_in_review, null))
                        }

                        item.statusTv.text = caseItem.status.replace("_", " ").uppercase()

                        when (caseItem.status.lowercase()) {
                            "approved", "completed" -> {
                                item.statusTv.setBackgroundResource(R.drawable.status_badge_high)
                                item.statusTv.setTextColor(resources.getColor(R.color.status_completed, null))
                            }
                            "rejected" -> {
                                item.statusTv.setBackgroundResource(R.drawable.status_badge_low)
                                item.statusTv.setTextColor(resources.getColor(R.color.status_rejected, null))
                            }
                            "pending" -> {
                                item.statusTv.setBackgroundResource(R.drawable.status_badge_pending)
                                item.statusTv.setTextColor(resources.getColor(R.color.status_pending, null))
                            }
                            "action_required" -> {
                                item.statusTv.setBackgroundResource(R.drawable.status_badge_info_requested)
                                item.statusTv.setTextColor(android.graphics.Color.parseColor("#FFD600"))
                            }
                            else -> {
                                item.statusTv.setBackgroundResource(R.drawable.status_badge_in_review)
                                item.statusTv.setTextColor(resources.getColor(R.color.status_in_review, null))
                            }
                        }

                        item.container.setOnClickListener {
                            viewModel.loadCaseDetail(caseItem.id)
                            (parentFragment as? MainFragment)?.replaceFragment(CaseDetailFragment())
                        }
                    } else {
                        item.container.visibility = View.GONE
                    }
                }
            }
        }

        binding.searchBar.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                currentSearchQuery = s?.toString()?.trim().orEmpty()
                viewModel.loadCases(status = currentStatusFilter, search = currentSearchQuery)
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        binding.searchBar.setOnEditorActionListener { _, _, _ ->
            currentSearchQuery = binding.searchBar.text?.toString()?.trim().orEmpty()
            viewModel.loadCases(status = currentStatusFilter, search = currentSearchQuery)
            true
        }

        // Initialize Chip UI Selection
        updateChipSelectionUI(R.id.chipAll)

        binding.filterGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            val checkedId = checkedIds.firstOrNull() ?: R.id.chipAll
            updateChipSelectionUI(checkedId)
            currentStatusFilter = when (checkedId) {
                R.id.chipPending -> "pending"
                R.id.chipInReview -> "in_review"
                R.id.chipFraud -> "fraud_review"
                else -> ""
            }
            viewModel.loadCases(status = currentStatusFilter, search = currentSearchQuery)
        }

        binding.backIcon.setOnClickListener {
            (parentFragment as? MainFragment)?.binding?.bottomNavigation?.selectedItemId = R.id.home_dest
        }
    }

    private fun updateChipSelectionUI(selectedId: Int) {
        val chips = listOf(
            Pair(R.id.chipAll, binding.chipAll),
            Pair(R.id.chipPending, binding.chipPending),
            Pair(R.id.chipInReview, binding.chipInReview),
            Pair(R.id.chipFraud, binding.chipFraud)
        )
        val primaryColor = android.content.res.ColorStateList.valueOf(resources.getColor(R.color.win_arena_primary, null))
        val secondaryColor = android.content.res.ColorStateList.valueOf(resources.getColor(R.color.win_arena_secondary, null))

        chips.forEach { (id, chip) ->
            if (id == selectedId) {
                chip.chipBackgroundColor = primaryColor
                chip.setTextColor(android.graphics.Color.WHITE)
            } else {
                chip.chipBackgroundColor = secondaryColor
                chip.setTextColor(resources.getColor(R.color.win_arena_text_secondary, null))
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
