package com.ahtat204.gitlab.presentation.viewmodels.project.repository

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ahtat204.gitlab.data.remote.repositories.graphql.GraphQlRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

class BranchesViewModel @Inject constructor(
    private val repository: GraphQlRepository
) : ViewModel() {
    /** Backing state for branches. */
    private val _branches = MutableStateFlow<Branches>(null)

    /**
     * Public immutable [StateFlow] of repository branches.
     *
     * Emits branch data retrieved via [loadRepositoryBranches].
     */
    val branches: StateFlow<Branches> = _branches.asStateFlow()

    /**
     * Loads the list of repository branches for the given project.
     *
     * @param id The unique project ID.
     * @param skip Optional pagination offset for branch names.
     *
     * ## Behavior
     * - If branches are already loaded and `skip` is provided, fetches additional branches.
     * - Otherwise, loads the first page of branches.
     * - Updates [branches] state with results.
     */
    fun loadRepositoryBranches(id: String, skip: Int? = null) {
        if (_branches.value != null && _branches.value?.branchNames?.isNotEmpty() == true && skip != null) {
            viewModelScope.launch {
                repository.getRepositoryBranches(id, skip)
                    .collect { _branches.value = it.project?.repository }
            }
        } else {
            viewModelScope.launch {
                repository.getRepositoryBranches(id, 0)
                    .collect { _branches.value = it.project?.repository }
            }
        }
    }
}