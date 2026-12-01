package com.ahtat204.gitlab.presentation.viewmodels.project.repository

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ahtat204.gitlab.data.queries.GetProjectRepositoryQuery
import com.ahtat204.gitlab.data.queries.GetRepositoryBranchesQuery
import com.ahtat204.gitlab.data.queries.GetRepositoryCommitsQuery
import com.ahtat204.gitlab.data.remote.repositories.graphql.GraphQlRepository
import com.ahtat204.gitlab.presentation.components.removeAfterKey
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

typealias Commits = GetRepositoryCommitsQuery.Commits?
typealias Repository = GetProjectRepositoryQuery.Project?
typealias Branches = GetRepositoryBranchesQuery.Repository?
typealias Path = String?
typealias Name = String
typealias BreadCrumb = LinkedHashMap<Path, Name>

/**
 * ViewModel responsible for exposing GitLab project repository data to the UI layer.
 *
 * ## Overview
 * - Integrates with [ProjectRepository] to fetch repository trees, commits, and branches.
 * - Uses Kotlin [StateFlow] to provide reactive, lifecycle‑aware state to composables.
 * - Annotated with [HiltViewModel] for dependency injection and lifecycle management.
 *
 * ## State
 * - [folders]: A [StateFlow] of a map representing the folder hierarchy.
 *   - Key: [Path] (e.g., "src/main").
 *   - Value: [Name] (e.g., "main").
 * - [commits]: Holds the current list of repository commits.
 * - [repository]: Holds the currently loaded repository tree.
 * - [branches]: Holds the list of available branches for the project.
 *
 * ## Behavior
 * - [loadProjectRepository]:
 *   - Fetches blobs and trees for the given project and branch.
 *   - Initializes the root folder entry with the project name.
 *   - Updates the folder hierarchy when navigating into subfolders.
 *   - Ensures only one active folder path is tracked by removing entries after the current key.
 * - [loadRepositoryBranches]:
 *   - Retrieves branch names for the given project.
 *   - Supports pagination via `skip`.
 *   - Updates [branches] state with results.
 * - [loadProjectCommits]:
 *   - Fetches commits for the given project and branch.
 *   - Supports pagination using `pageInfo.endCursor`.
 *   - Appends new commits to the existing list while avoiding duplicates.
 *
 * ## Error Handling
 * - Exceptions during data collection are caught and logged.
 * - Falls back to network fetch if cache retrieval fails.
 *
 * ## Usage
 * Inject into a composable or UI controller and collect flows:
 * ```kotlin
 * @Composable
 * fun RepositoryScreen(
 *     repositoryViewModel: RepositoryViewModel = hiltViewModel()
 * ) {
 *     LaunchedEffect(Unit) {
 *         repositoryViewModel.loadProjectRepository("my-group/my-project")
 *     }
 *     val repository by repositoryViewModel.repository.collectAsStateWithLifecycle()
 *     // Render repository tree...
 * }
 * ```
 *
 * ## Notes
 * - Ensure project IDs are properly encoded when passed to queries.
 * - Folder hierarchy management uses [removeAfterKey] to maintain navigation consistency.
 * - Pagination logic in commits ensures infinite scrolling without duplicates.
 *
 * @author Lahcen AHTAT
 */
@HiltViewModel
@Suppress("DEPRECATION")
class RepositoryViewModel @Inject constructor(
    private val projectRepository: GraphQlRepository
) : ViewModel() {
    private val _file = MutableStateFlow<File>(null)

    /**
     * Public immutable [StateFlow] of repository file.
     *
     * Emits the [File] retrieved via [loadRepositoryFile].
     */
    val file: StateFlow<File> = _file.asStateFlow()
    private val _folders: MutableStateFlow<BreadCrumb> = MutableStateFlow(LinkedHashMap())

    /**
     * A [StateFlow] representing the folder hierarchy of the repository.
     *
     * - Key: [Path] (e.g., "src/main").
     * - Value: [Name] (e.g., "main").
     *
     * The root directory is represented by `"."` and mapped to the project name.
     * Updated when navigating into subfolders.
     */
    val folders: StateFlow<BreadCrumb> = _folders.asStateFlow()


    /** Backing state for repository tree. */
    private val _repository = MutableStateFlow<Repository>(null)

    /**
     * Public immutable [StateFlow] of the currently loaded repository.
     *
     * Emits repository tree data retrieved via [loadProjectRepository].
     */
    val repository: StateFlow<Repository> = _repository.asStateFlow()


    /**
     * Loads the repository tree for the given project and branch.
     *
     * @param projectPath The unique project ID (full path).
     * @param branch The branch reference to load. Defaults to the rootRef if null.
     * @param folderName The name of the folder being navigated into.
     * @param folderPath The path of the folder being navigated into.
     *
     * ## Behavior
     * - Fetches blobs and trees for the given project and branch.
     * - Initializes the root folder entry with the project name.
     * - Updates the folder hierarchy when navigating into subfolders.
     * - Ensures only one active folder path is tracked by removing entries after the current key.
     */
    fun loadProjectRepository(
        projectPath: String,
        branch: String? = null,
        folderName: String? = null,
        folderPath: String? = null
    ) {
        val path = if (folderPath.equals(".")) null else folderPath
        val newBranch =
            if (branch?.equals(_repository.value?.repository?.rootRef) == true) null else branch
        viewModelScope.launch {
            projectRepository.getProjectRepository(projectPath, branch = newBranch, path = path)
                .collect {
                    _repository.value = it?.project
                    if (folders.value.isEmpty()) {
                        it?.project?.name?.let { projectName ->
                            folders.value["."] = projectName
                            if (folders.value.size > 1 || folderPath == null) {
                                folders.value.removeAfterKey(".")
                            }
                        }
                    }
                    if (folderPath != null) {
                        folderName?.let {
                            folders.value[folderPath] = folderName
                        }
                        if (folders.value.size > 1) {
                            folders.value.removeAfterKey(folderPath)
                        }
                    }
                }
        }
    }


    fun loadRepositoryFile(project: String, filePath: String, branch: String?) {
        if (_file.value != null) _file.value = null
        viewModelScope.launch {
            val result = projectRepository.getRepositoryBlobsContent(
                project = project,
                branch = branch,
                paths = listOf(filePath)
            )
            result.collect {
                val file = it.project?.repository?.blobs?.nodes?.firstOrNull()
                _file.value = file
            }
        }
    }

    fun refreshRepository(project: String, branch: String? = null) {
        val scope = viewModelScope

        scope.launch {
            projectRepository.refresh(GetProjectRepositoryQuery.Data(_repository.value))
            _repository.value = null
            loadProjectRepository(project, branch = branch)
        }
    }
}