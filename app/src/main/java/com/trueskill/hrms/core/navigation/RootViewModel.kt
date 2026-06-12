package com.trueskill.hrms.core.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trueskill.hrms.core.datastore.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

enum class StartState { LOADING, AUTH, EMPLOYEE, ADMIN, ONBOARDING, PENDING_APPROVAL }

@HiltViewModel
class RootViewModel @Inject constructor(
    sessionManager: SessionManager,
) : ViewModel() {
    val startState = combine(
        sessionManager.isLoggedIn,
        sessionManager.role,
        sessionManager.status,
    ) { loggedIn, role, status ->
        when {
            !loggedIn -> StartState.AUTH
            role == "HR_ADMIN" -> StartState.ADMIN
            status == "ACTIVE" -> StartState.EMPLOYEE
            // Employee who hasn't uploaded documents yet → onboarding upload.
            status == "DOCS_PENDING" || status == "PENDING_VERIFY" -> StartState.ONBOARDING
            // Documents submitted, awaiting HR verification → waiting screen.
            else -> StartState.PENDING_APPROVAL
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StartState.LOADING,
    )
}
