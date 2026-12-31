package com.fitbs.app.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.fitbs.app.FitBSApp

fun CreationExtras.fitBSApp(): FitBSApp =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as FitBSApp)
