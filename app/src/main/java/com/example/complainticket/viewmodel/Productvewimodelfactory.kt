package com.example.complainticket.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.complainticket.repository.ProductRepositoryImpl
import com.example.complainticket.viewmodel.ProductViewModel

class ProductViewModelFactory(private val repo: ProductRepositoryImpl) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ProductViewModel(repo) as T
    }
}