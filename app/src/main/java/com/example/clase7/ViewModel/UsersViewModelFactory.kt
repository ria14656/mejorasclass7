// ui/users/UsersViewModelFactory.kt
package com.example.clase7.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.clase7.data.Repository.UsersRepository

class UsersViewModelFactory(
    private val repo: UsersRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(UsersViewModel::class.java))
        return UsersViewModel(repo) as T
    }
}
