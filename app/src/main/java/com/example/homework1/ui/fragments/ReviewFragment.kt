package com.example.homework1.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.example.homework1.R
import com.example.homework1.databinding.FragmentReviewVerificationBinding
import com.example.homework1.ui.viewmodel.EmployeeViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ReviewFragment : Fragment() {

    private var _binding: FragmentReviewVerificationBinding? = null
    private val binding get() = _binding!!
    private val viewModel: EmployeeViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReviewVerificationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Tab Switching Listener
        binding.tabLayout.addOnTabSelectedListener(object : com.google.android.material.tabs.TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: com.google.android.material.tabs.TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> {
                        binding.overviewContainer.visibility = View.VISIBLE
                        binding.docsContainer.visibility = View.GONE
                        binding.activityContainer.visibility = View.GONE
                        binding.submitButton.visibility = View.VISIBLE
                    }
                    1 -> {
                        binding.overviewContainer.visibility = View.GONE
                        binding.docsContainer.visibility = View.VISIBLE
                        binding.activityContainer.visibility = View.GONE
                        binding.submitButton.visibility = View.GONE
                    }
                    2 -> {
                        binding.overviewContainer.visibility = View.GONE
                        binding.docsContainer.visibility = View.GONE
                        binding.activityContainer.visibility = View.VISIBLE
                        binding.submitButton.visibility = View.GONE
                    }
                }
            }
            override fun onTabUnselected(tab: com.google.android.material.tabs.TabLayout.Tab?) {}
            override fun onTabReselected(tab: com.google.android.material.tabs.TabLayout.Tab?) {}
        })

        // Selected Case Binding
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.selectedCase.collectLatest { detail ->
                if (detail != null) {
                    binding.reviewCaseNumber.text = "Case: ${detail.summary.caseNumber.ifBlank { "DV-${detail.summary.id}" }}"
                    binding.reviewAccountAndPlayer.text = "Account: ${detail.summary.accountNumber} | Player: ${detail.summary.playerName}"
                    binding.reviewReasonAndStatus.text = "Reason: ${detail.summary.reason} | Status: ${detail.summary.status.uppercase()}"

                    // Update Tab 1 badge
                    val docTab = binding.tabLayout.getTabAt(1)
                    docTab?.text = "Documents (${detail.documents.size})"

                    // Build Documents List in Tab 1
                    binding.docsListReview.removeAllViews()
                    if (detail.documents.isEmpty()) {
                        val tv = android.widget.TextView(requireContext()).apply {
                            text = "No hay documentos adjuntos a este caso."
                            setTextColor(resources.getColor(R.color.win_arena_text_secondary, null))
                            setPadding(0, 16, 0, 16)
                        }
                        binding.docsListReview.addView(tv)
                    } else {
                        detail.documents.forEach { doc ->
                            val item = android.widget.LinearLayout(requireContext()).apply {
                                orientation = android.widget.LinearLayout.VERTICAL
                                setPadding(32, 24, 32, 24)
                                background = resources.getDrawable(R.drawable.social_bg, null)
                                layoutParams = android.widget.LinearLayout.LayoutParams(
                                    android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                                    android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
                                ).apply { setMargins(0, 0, 0, 16) }
                            }
                            val titleTv = android.widget.TextView(requireContext()).apply {
                                text = "${doc.documentType} - ${doc.fileName}"
                                setTextColor(android.graphics.Color.WHITE)
                                textSize = 14f
                                setTypeface(null, android.graphics.Typeface.BOLD)
                            }
                            val statusTv = android.widget.TextView(requireContext()).apply {
                                text = "Estado: ${doc.status}"
                                setTextColor(resources.getColor(R.color.win_arena_primary, null))
                                textSize = 12f
                            }
                            item.addView(titleTv)
                            item.addView(statusTv)
                            item.setOnClickListener {
                                showDocumentDialog(doc)
                            }
                            binding.docsListReview.addView(item)
                        }
                    }

                    // Build Activity Log in Tab 2
                    binding.activityListReview.removeAllViews()
                    val actItem = android.widget.LinearLayout(requireContext()).apply {
                        orientation = android.widget.LinearLayout.VERTICAL
                        setPadding(32, 24, 32, 24)
                        background = resources.getDrawable(R.drawable.social_bg, null)
                        layoutParams = android.widget.LinearLayout.LayoutParams(
                            android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                            android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
                        )
                    }
                    val actText = android.widget.TextView(requireContext()).apply {
                        text = "Expediente asignado a ${detail.summary.assignedTo}\nNotas: ${detail.decisionNotes.ifBlank { "Sin notas adicionales" }}"
                        setTextColor(android.graphics.Color.WHITE)
                        textSize = 13f
                    }
                    actItem.addView(actText)
                    binding.activityListReview.addView(actItem)
                }
            }
        }

        binding.submitButton.setOnClickListener {
            val comments = binding.commentsEditText.text?.toString()?.trim().orEmpty()
            if (comments.isBlank()) {
                Toast.makeText(requireContext(), "Por favor ingresa comentarios sobre tu decisión", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val (status, verDec, accDec) = when (binding.radioGroupDecision.checkedRadioButtonId) {
                R.id.radioReject -> Triple("rejected", "Reject Verification (Needs Reupload)", "Keep Suspended")
                R.id.radioRequestDoc -> Triple("action_required", "Request Additional Documents", "Pending Info")
                else -> Triple("approved", "Approve Verification", "Reactivate Account")
            }

            viewLifecycleOwner.lifecycleScope.launch {
                val (ok, err) = viewModel.submitDecision(
                    status = status,
                    verificationDecision = verDec,
                    accountStatusDecision = accDec,
                    notes = comments
                )
                if (ok) {
                    Toast.makeText(requireContext(), "Decisión enviada exitosamente", Toast.LENGTH_SHORT).show()
                    (parentFragment as? MainFragment)?.replaceFragment(SubmittedFragment())
                } else {
                    Toast.makeText(requireContext(), err.ifBlank { "Error enviando decisión" }, Toast.LENGTH_LONG).show()
                }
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
            setBackgroundColor(resources.getColor(R.color.win_arena_surface, null))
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
            setTextColor(resources.getColor(R.color.win_arena_text_secondary, null))
            textSize = 13f
            setPadding(0, 16, 0, 16)
        }
        container.addView(statusTv)

        val closeBtn = android.widget.Button(context).apply {
            text = "Cerrar"
            setBackgroundColor(resources.getColor(R.color.win_arena_primary, null))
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
                    imageView.setImageResource(R.drawable.ic_tasks)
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
