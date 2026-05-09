package com.example.biblikalearn.ui.study.sheeties

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.biblikalearn.R
import com.example.biblikalearn.ui.study.adapter.CoverAdapter
import com.example.biblikalearn.ui.study.adapter.FontAdapter
import com.example.biblikalearn.ui.study.data.CoverManager
import com.example.biblikalearn.ui.study.data.CoverSelection
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class CoverBottomSheet(
    private val currentCoverIndex: Int,
    private val currentFontIndex: Int,
    private val currentFontSize: String,
    private val onSelect: (CoverSelection) -> Unit,
    private val onPreview: ((CoverSelection) -> Unit)? = null
) : BottomSheetDialogFragment() {

    private var selectedFontIndex: Int = 0
    private var selectedFontSize: String = "medium"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(R.layout.bottomsheet_covers, container, false)

        // 🔥 FIX CRÍTICO: sincronización real al abrir
        selectedFontIndex = currentFontIndex
        selectedFontSize = currentFontSize

        Log.d(
            "BOTTOMSHEET_DEBUG", """
RECIBIDO:
currentCoverIndex=$currentCoverIndex
currentFontIndex=$currentFontIndex
currentFontSize=$currentFontSize
""".trimIndent()
        )

        val recyclerAcua = view.findViewById<RecyclerView>(R.id.recyclerAcua)
        val recyclerSolid = view.findViewById<RecyclerView>(R.id.recyclerSolid)
        val recyclerFonts = view.findViewById<RecyclerView>(R.id.recyclerFonts)

        recyclerAcua.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)

        recyclerSolid.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)

        recyclerFonts.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)

        val acuaList = filterCovers("acua")
        val solidList = filterCovers("solid")

        // =========================
        // ACUA
        // =========================
        recyclerAcua.adapter = CoverAdapter(
            covers = acuaList,
            currentSelectedIndex = currentCoverIndex
        ) { localIndex ->

            val globalIndex = CoverManager.covers.indexOf(acuaList[localIndex])

            val selection = CoverSelection(
                coverIndex = globalIndex,
                fontIndex = selectedFontIndex,
                fontSize = selectedFontSize
            )

            android.util.Log.d(
                "CoverBottomSheet",
                "ACUA SELECT -> cover=$globalIndex font=$selectedFontIndex size=$selectedFontSize"
            )

            onPreview?.invoke(selection)
            onSelect(selection)
            dismiss()
        }

        // =========================
        // SOLID
        // =========================
        recyclerSolid.adapter = CoverAdapter(
            covers = solidList,
            currentSelectedIndex = currentCoverIndex
        ) { localIndex ->

            val globalIndex = CoverManager.covers.indexOf(solidList[localIndex])

            val selection = CoverSelection(
                coverIndex = globalIndex,
                fontIndex = selectedFontIndex,
                fontSize = selectedFontSize
            )

            android.util.Log.d(
                "CoverBottomSheet",
                "SOLID SELECT -> cover=$globalIndex font=$selectedFontIndex size=$selectedFontSize"
            )

            onPreview?.invoke(selection)
            onSelect(selection)
            dismiss()
        }

        // =========================
        // FONTS
        // =========================
        recyclerFonts.adapter = FontAdapter(
            fonts = CoverManager.fonts,
            currentSelectedIndex = currentFontIndex
        ) { fontIndex ->

            selectedFontIndex = fontIndex

            android.util.Log.d(
                "CoverBottomSheet",
                "FONT CLICK -> index=$fontIndex"
            )

            android.util.Log.d(
                "CoverBottomSheet",
                "STATE UPDATED -> selectedFontIndex=$selectedFontIndex"
            )

            val selection = CoverSelection(
                coverIndex = currentCoverIndex,
                fontIndex = selectedFontIndex,
                fontSize = selectedFontSize
            )

            onPreview?.invoke(selection)
        }

        return view
    }

    private fun filterCovers(prefix: String): List<Int> {
        val res = requireContext().resources
        return CoverManager.covers.filter {
            res.getResourceEntryName(it).startsWith(prefix)
        }
    }
}