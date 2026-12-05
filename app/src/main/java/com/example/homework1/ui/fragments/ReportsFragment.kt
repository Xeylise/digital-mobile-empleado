package com.example.homework1.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.example.homework1.databinding.FragmentPlaceholderBinding
import com.example.homework1.ui.viewmodel.EmployeeViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ReportsFragment : Fragment() {

    private var _binding: FragmentPlaceholderBinding? = null
    private val binding get() = _binding!!
    private val viewModel: EmployeeViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPlaceholderBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        viewModel.loadMonthlyReport()

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.monthlyReport.collectLatest { reportJson ->
                if (reportJson != null && reportJson.optBoolean("success", false)) {
                    val report = reportJson.optJSONObject("report")
                    val processed = report?.optInt("totalProcessed", 0) ?: 0
                    val goal = report?.optInt("monthlyGoal", 20) ?: 20
                    binding.text.text = "Reports & Analytics\n\nTotal Procesados: $processed\nMeta Mensual: $goal"
                } else {
                    binding.text.text = "Reports & Analytics Screen"
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}