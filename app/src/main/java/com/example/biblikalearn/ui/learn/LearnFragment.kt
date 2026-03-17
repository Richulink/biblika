package com.example.biblikalearn.ui.learn

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.viewpager2.widget.ViewPager2
import com.example.biblikalearn.R
import com.example.biblikalearn.databinding.FragmentLearnListBinding

import com.example.biblikalearn.ui.adapter.LearnAdapter
import com.example.biblikalearn.ui.data.ItemWithLevel
import com.example.biblikalearn.ui.data.LearnProvider
import com.example.biblikalearn.ui.data.ProgressPrefs
import com.example.biblikalearn.ui.learn.adapter.LearnPagerAdapter
import com.google.android.material.appbar.MaterialToolbar

class LearnFragment : Fragment() {

    private var _binding: FragmentLearnListBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLearnListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val toolbar = binding.headerToolbar
        toolbar.setNavigationOnClickListener {
            val drawerLayout = requireActivity().findViewById<DrawerLayout>(R.id.drawer_layout)
            drawerLayout.openDrawer(GravityCompat.START)
        }

        // Inflar menú
        toolbar.inflateMenu(R.menu.learn_menu)
        toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_reset_progress -> {
                    ProgressPrefs.resetAll(requireContext())
                    Toast.makeText(requireContext(), "Progreso borrado", Toast.LENGTH_SHORT).show()
                    loadItems() // recargar lista/pager
                    true
                }
                else -> false
            }
        }

        // Cargar ítems iniciales
        loadItems()
    }

    private fun loadItems() {
        val itemsWithLevels = LearnProvider.getItems().map { item ->
            val currentLevel = ProgressPrefs.getLevel(requireContext(), item.id)
            ItemWithLevel(
                learnItem = item,
                currentLevel = currentLevel,
                maxLevel = item.maxLevel
            )
        }

        val pagerAdapter = LearnPagerAdapter(itemsWithLevels) { selectedId ->
            val bundle = Bundle().apply {
                putInt("selectedId", selectedId)
            }
            findNavController().navigate(R.id.examFragment, bundle)
        }

        binding.viewPager.adapter = pagerAdapter
        binding.viewPager.offscreenPageLimit = 3

        // 🎨 Animación más profesional: profundidad + fade


        binding.viewPager.setPageTransformer { page, position ->
            when {
                position < -1 -> {
                    // Página fuera de la izquierda
                    page.alpha = 0f
                }
                position <= 0 -> {
                    // Página actual (visible y al frente)
                    page.alpha = 1f
                    page.translationX = 0f
                    page.scaleX = 1f
                    page.scaleY = 1f
                    page.elevation = 10f // al frente
                }
                position <= 1 -> {
                    // Página entrante (desde la derecha, detrás)
                    page.alpha = 1 - position
                    page.translationX = page.width * -position
                    val scaleFactor = Companion.MIN_SCALE + (1 - Math.abs(position)) * (1 - Companion.MIN_SCALE)
                    page.scaleX = scaleFactor
                    page.scaleY = scaleFactor
                    page.elevation = 0f // detrás
                }
                else -> {
                    // Página fuera de la derecha
                    page.alpha = 0f
                }
            }
        }


        // 🔗 Conectar el indicador al ViewPager
        binding.indicator.setViewPager(binding.viewPager)
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val MIN_SCALE = 0.75f
    }
}


