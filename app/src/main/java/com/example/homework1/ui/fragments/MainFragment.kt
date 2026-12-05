package com.example.homework1.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.homework1.R
import com.example.homework1.databinding.FragmentMainBinding

class MainFragment : Fragment() {

    private var _binding: FragmentMainBinding? = null
    val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMainBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            // Clear backstack when switching tabs
            childFragmentManager.popBackStack(null, androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE)

            val fragment = when (item.itemId) {
                R.id.home_dest -> HomeFragment()
                R.id.cases_dest -> CasesFragment()
                R.id.reports_dest -> ReportsFragment()
                R.id.more_dest -> MoreFragment()
                else -> HomeFragment()
            }
            // Switch tab (no backstack for top level tabs)
            childFragmentManager.beginTransaction()
                .replace(R.id.content_container, fragment)
                .commit()
            true
        }

        // Default selection
        if (savedInstanceState == null) {
            binding.bottomNavigation.selectedItemId = R.id.home_dest
        }
    }

    fun replaceFragment(fragment: Fragment) {
        // Navigate deeper (with backstack)
        childFragmentManager.beginTransaction()
            .replace(R.id.content_container, fragment)
            .addToBackStack(null)
            .commit()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
