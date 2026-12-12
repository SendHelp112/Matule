package com.example.matule.presentation.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

/**
 * Создаёт фабрику для ViewModel, которой нужны зависимости из контейнера.
 *
 * @param VM Тип ViewModel.
 * @param create Код создания ViewModel (здесь передаются нужные сценарии).
 * @return Фабрика для `viewModel(factory = ...)`.
 */
inline fun <reified VM : ViewModel> viewModelFactoryOf(
    crossinline create: () -> VM
): ViewModelProvider.Factory = viewModelFactory {
    initializer { create() }
}