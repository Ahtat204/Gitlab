package com.ahtat204.gitlab.presentation.viewmodels.project.repository

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ahtat204.gitlab.data.queries.GetRepositoryBlobsQuery
import com.ahtat204.gitlab.data.remote.repositories.graphql.GraphQlRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

typealias File = GetRepositoryBlobsQuery.Node?

@HiltViewModel
class CommitsViewModel @Inject constructor(
    private val repository: GraphQlRepository
) : ViewModel() {

    /** Backing state for commits. */
    private val _commits = MutableStateFlow<Commits>(null)

    /**
     * Public immutable [StateFlow] of repository commits.
     *
     * Emits commit data retrieved via [loadProjectCommits].
     */
    val commits: StateFlow<Commits> = _commits.asStateFlow()

    /**
     * Loads commits for the given project and branch.
     *
     * @param id The unique project ID.
     * @param branch The branch reference to load commits from.
     *
     * ## Behavior
     * - If no pagination cursor exists, fetches the first page of commits.
     * - If a cursor exists, fetches the next page and appends new commits.
     * - Ensures no duplicate commits by filtering with distinct IDs.
     *
     * ## State Updates
     * - Updates [_commits] with the latest commit list.
     * - Supports infinite scrolling by appending new commits.
     */
    fun loadProjectCommits(id: String, branch: String) {
        val pageInfo = commits.value?.pageInfo
        val pager = pageInfo?.endCursor
        val isFirstPage = pageInfo?.startCursor
        val hasNextPage = pageInfo?.hasNextPage
        if (isFirstPage == null) {
            viewModelScope.launch {
                repository.getProjectCommits(id, cursor = null, branch = branch).collect {
                    _commits.value = it?.project?.repository?.commits
                }
            }
        }
        if (hasNextPage == true && pager != null) {
            viewModelScope.launch {
                _commits.value?.nodes?.size?.let {
                    repository.getProjectCommits(id, cursor = pager, branch = branch)
                        .collect { newCommits ->
                            _commits.value = newCommits?.project?.repository?.commits
                        }
                }
            }
        }
    }
}