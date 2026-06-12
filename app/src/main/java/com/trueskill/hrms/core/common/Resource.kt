package com.trueskill.hrms.core.common

/** Wraps the outcome of a data operation for the UI/domain layers. */
sealed interface Resource<out T> {
    data class Success<T>(val data: T) : Resource<T>
    data class Error(val message: String, val code: Int? = null) : Resource<Nothing>
    data object Loading : Resource<Nothing>
}
