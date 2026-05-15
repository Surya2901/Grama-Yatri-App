package com.mindmatrix.gramayatri.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.mindmatrix.gramayatri.di.ServiceLocator

class GramaYatriViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GramaYatriViewModel::class.java)) {
            return GramaYatriViewModel(
                repository = ServiceLocator.repository(context),
                etaAdvisor = ServiceLocator.etaAdvisor()
            ) as T
        }
        error("Unknown ViewModel class: ${modelClass.name}")
    }
}
