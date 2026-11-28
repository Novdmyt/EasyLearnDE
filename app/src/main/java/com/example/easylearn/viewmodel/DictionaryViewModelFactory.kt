package com.example.easylearn.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.easylearn.dictionaryword.DictionaryDatabase
import com.example.easylearn.dictionaryword.DictionaryRepository

class DictionaryViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass.isAssignableFrom(DictionaryViewModel::class.java)) {

            val database = DictionaryDatabase.getDatabase(context)

            val repository = DictionaryRepository(
                database.dictionaryDao()
            )

            @Suppress("UNCHECKED_CAST")
            return DictionaryViewModel(repository) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}