package com.example.homework1.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.example.homework1.databinding.FragmentCaseDetailBinding
import com.example.homework1.ui.viewmodel.EmployeeViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class CaseDetailFragment : Fragment() {

    private var _binding: FragmentCaseDetailBinding? = null
    private val binding get() = _binding!!
    private val viewModel: EmployeeViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCaseDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.selectedCase.collectLatest { detail ->
                if (detail != null) {
                    binding.reviewButton.isEnabled = true
                    binding.title.text = detail.summary.caseNumber.ifBlank { "DV-${detail.summary.id}" }
                    val statusStr = detail.summary.status.replace("_", " ").uppercase()
                    binding.statusBadge.text = statusStr
                    when (detail.summary.status.lowercase()) {
                        "approved", "completed" -> {
                            binding.statusBadge.setBackgroundResource(com.example.homework1.R.drawable.status_badge_high)
                            binding.statusBadge.setTextColor(resources.getColor(com.example.homework1.R.color.status_completed, null))
                        }
                        "rejected" -> {
                            binding.statusBadge.setBackgroundResource(com.example.homework1.R.drawable.status_badge_low)
                            binding.statusBadge.setTextColor(resources.getColor(com.example.homework1.R.color.status_rejected, null))
                        }
                        "pending" -> {
                            binding.statusBadge.setBackgroundResource(com.example.homework1.R.drawable.status_badge_pending)
                            binding.statusBadge.setTextColor(resources.getColor(com.example.homework1.R.color.status_pending, null))
                        }
                        "action_required" -> {
                            binding.statusBadge.setBackgroundResource(com.example.homework1.R.drawable.status_badge_info_requested)
                            binding.statusBadge.setTextColor(android.graphics.Color.parseColor("#FFD600"))
                        }
                        else -> {
                            binding.statusBadge.setBackgroundResource(com.example.homework1.R.drawable.status_badge_in_review)
                            binding.statusBadge.setTextColor(resources.getColor(com.example.homework1.R.color.status_in_review, null))
                        }
                    }
                    binding.priorityValue.text = "● ${detail.summary.priority.replaceFirstChar { it.uppercase() }}"
                    binding.typeValue.text = detail.summary.reason.replace("_", " ").replaceFirstChar { it.uppercase() }
                    binding.playerNameValue.text = detail.summary.playerName.ifBlank { "Jugador ${detail.summary.accountNumber}" }
                    binding.accountNumberValue.text = detail.summary.accountNumber
                    binding.countryValue.text = detail.country
                    binding.accountStatusValue.text = detail.accountStatus
                    binding.docsTitle.text = "Documents (${detail.documents.size})"

                    binding.docsList.removeAllViews()
                    if (detail.documents.isEmpty()) {
                        val tv = android.widget.TextView(requireContext()).apply {
                            text = "No hay documentos cargados para este caso."
                            setTextColor(resources.getColor(com.example.homework1.R.color.win_arena_text_secondary, null))
                            setPadding(0, 16, 0, 16)
                        }
                        binding.docsList.addView(tv)
                    } else {
                        detail.documents.forEach { doc ->
                            val itemLayout = android.widget.LinearLayout(requireContext()).apply {
                                orientation = android.widget.LinearLayout.HORIZONTAL
                                setPadding(32, 24, 32, 24)
                                background = resources.getDrawable(com.example.homework1.R.drawable.social_bg, null)
                                layoutParams = android.widget.LinearLayout.LayoutParams(
                                    android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                                    android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
                                ).apply { setMargins(0, 0, 0, 16) }
                            }
                            val tv = android.widget.TextView(requireContext()).apply {
                                text = "${doc.documentType}: ${doc.fileName} (${doc.status})"
                                setTextColor(android.graphics.Color.WHITE)
                                textSize = 14f
                            }
                            itemLayout.addView(tv)
                            itemLayout.setOnClickListener {
                                showDocumentDialog(doc)
                            }
                            binding.docsList.addView(itemLayout)
                        }
                    }
                }
            }
        }

        binding.reviewButton.setOnClickListener {
            viewLifecycleOwner.lifecycleScope.launch {
                viewModel.assignSelectedCase()
                (parentFragment as? MainFragment)?.replaceFragment(ReviewFragment())
            }
        }
        binding.backIcon.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    private fun showDocumentDialog(doc: com.example.homework1.data.KycDocumentItem) {
        val context = requireContext()
        val dialog = androidx.appcompat.app.AlertDialog.Builder(context).create()

        val container = android.widget.LinearLayout(context).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
            setBackgroundColor(resources.getColor(com.example.homework1.R.color.win_arena_surface, null))
        }

        val titleTv = android.widget.TextView(context).apply {
            text = "${doc.documentType}\n${doc.fileName}"
            setTextColor(android.graphics.Color.WHITE)
            textSize = 16f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 0, 0, 16)
        }
        container.addView(titleTv)

        val imageView = android.widget.ImageView(context).apply {
            layoutParams = android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                600
            )
            scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
        }
        container.addView(imageView)

        val progressBar = android.widget.ProgressBar(context).apply {
            isIndeterminate = true
        }
        container.addView(progressBar)

        val statusTv = android.widget.TextView(context).apply {
            text = "Estado del documento: ${doc.status}"
            setTextColor(resources.getColor(com.example.homework1.R.color.win_arena_text_secondary, null))
            textSize = 13f
            setPadding(0, 16, 0, 16)
        }
        container.addView(statusTv)

        val closeBtn = android.widget.Button(context).apply {
            text = "Cerrar"
            setBackgroundColor(resources.getColor(com.example.homework1.R.color.win_arena_primary, null))
            setTextColor(android.graphics.Color.WHITE)
            setOnClickListener { dialog.dismiss() }
        }
        container.addView(closeBtn)

        dialog.setView(container)

        val docUrl = viewModel.getDocumentViewUrl(doc.id)
        val token = viewModel.getToken()

        val imageRequest = coil.request.ImageRequest.Builder(context)
            .data(docUrl)
            .addHeader("bypass-tunnel-reminder", "true")
            .apply {
                if (!token.isNullOrBlank()) {
                    addHeader("Authorization", "Bearer $token")
                }
            }
            .target(
                onStart = { progressBar.visibility = View.VISIBLE },
                onSuccess = { drawable ->
                    progressBar.visibility = View.GONE
                    imageView.setImageDrawable(drawable)
                },
                onError = {
                    progressBar.visibility = View.GONE
                    imageView.setImageResource(com.example.homework1.R.drawable.ic_tasks)
                }
            )
            .build()

        coil.Coil.imageLoader(context).enqueue(imageRequest)
        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
