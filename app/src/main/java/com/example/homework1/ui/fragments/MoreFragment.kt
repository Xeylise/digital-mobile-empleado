package com.example.homework1.ui.fragments

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.Navigation
import com.example.homework1.R
import com.example.homework1.databinding.DialogLogoutConfirmationBinding
import com.example.homework1.databinding.DialogSettingsBinding
import com.example.homework1.databinding.FragmentMoreBinding
import com.example.homework1.ui.viewmodel.EmployeeViewModel
import kotlinx.coroutines.launch

class MoreFragment : Fragment() {

    private var _binding: FragmentMoreBinding? = null
    private val binding get() = _binding!!
    private val viewModel: EmployeeViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMoreBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSettings.setOnClickListener {
            showSettingsDialog()
        }

        binding.btnLogout.setOnClickListener {
            showLogoutDialog()
        }
    }

    private fun showSettingsDialog() {
        viewModel.fetchCurrentSettings()

        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val dialogBinding = DialogSettingsBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val timezones = listOf(
            "America/Bogota (UTC-5)",
            "America/Mexico_City (UTC-6)",
            "America/Lima (UTC-5)",
            "America/Santiago (UTC-4)",
            "America/Argentina/Buenos_Aires (UTC-3)",
            "America/Caracas (UTC-4)",
            "America/La_Paz (UTC-4)",
            "America/New_York (UTC-5)",
            "America/Chicago (UTC-6)",
            "America/Los_Angeles (UTC-8)",
            "Europe/Madrid (UTC+1)",
            "UTC"
        )
        val adapter = ArrayAdapter(requireContext(), R.layout.spinner_item, timezones)
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item)
        dialogBinding.spinnerTimezone.adapter = adapter

        val currentTz = viewModel.currentTimezone.value
        val defaultIdx = timezones.indexOfFirst { it.startsWith(currentTz) }.takeIf { it >= 0 } ?: 0
        dialogBinding.spinnerTimezone.setSelection(defaultIdx)

        dialogBinding.btnCancelSettings.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.btnSaveSettings.setOnClickListener {
            val rawSelected = dialogBinding.spinnerTimezone.selectedItem?.toString().orEmpty()
            val selectedTz = rawSelected.substringBefore(" (").trim()
            val currentPwd = dialogBinding.etCurrentPassword.text?.toString().orEmpty().trim()
            val newPwd = dialogBinding.etNewPassword.text?.toString().orEmpty().trim()
            val confirmPwd = dialogBinding.etConfirmPassword.text?.toString().orEmpty().trim()

            if (newPwd.isNotBlank() || currentPwd.isNotBlank()) {
                if (currentPwd.isBlank()) {
                    dialogBinding.tvSettingsError.visibility = View.VISIBLE
                    dialogBinding.tvSettingsError.text = "Ingresa tu contraseña actual"
                    return@setOnClickListener
                }
                if (newPwd.isBlank()) {
                    dialogBinding.tvSettingsError.visibility = View.VISIBLE
                    dialogBinding.tvSettingsError.text = "Ingresa la nueva contraseña"
                    return@setOnClickListener
                }
                if (newPwd != confirmPwd) {
                    dialogBinding.tvSettingsError.visibility = View.VISIBLE
                    dialogBinding.tvSettingsError.text = "Las contraseñas nuevas no coinciden"
                    return@setOnClickListener
                }
            }

            dialogBinding.tvSettingsError.visibility = View.GONE

            viewLifecycleOwner.lifecycleScope.launch {
                var tzSuccess = true
                var tzMsg = ""
                if (selectedTz.isNotBlank()) {
                    val (ok, msg) = viewModel.updateTimezone(selectedTz)
                    tzSuccess = ok
                    tzMsg = msg
                }

                var pwdSuccess = true
                var pwdMsg = ""
                if (currentPwd.isNotBlank() && newPwd.isNotBlank()) {
                    val (ok, msg) = viewModel.changePassword(currentPwd, newPwd)
                    pwdSuccess = ok
                    pwdMsg = msg
                }

                if (tzSuccess && pwdSuccess) {
                    Toast.makeText(requireContext(), "Ajustes guardados correctamente", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                } else {
                    val err = if (!tzSuccess) tzMsg else pwdMsg
                    dialogBinding.tvSettingsError.visibility = View.VISIBLE
                    dialogBinding.tvSettingsError.text = err
                }
            }
        }

        dialog.show()
    }

    private fun showLogoutDialog() {
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val dialogBinding = DialogLogoutConfirmationBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogBinding.btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.btnConfirmLogout.setOnClickListener {
            dialog.dismiss()
            Navigation.findNavController(requireActivity(), R.id.nav_host_fragment)
                .navigate(R.id.loggedOutFragment)
        }

        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
