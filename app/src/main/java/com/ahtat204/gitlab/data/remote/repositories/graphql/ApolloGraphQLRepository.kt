package com.ahtat204.gitlab.data.remote.repositories.graphql

import com.ahtat204.gitlab.data.fetchAndMergeCommits
import com.ahtat204.gitlab.data.queries.GetMyPersonalProjectsQuery
import com.ahtat204.gitlab.data.queries.GetMyProfileQuery
import com.ahtat204.gitlab.data.queries.GetProjectDetailsQuery
import com.ahtat204.gitlab.data.queries.GetProjectRepositoryQuery
import com.ahtat204.gitlab.data.queries.GetRepositoryBranchesQuery
import com.ahtat204.gitlab.data.queries.GetRepositoryCommitsQuery
import com.ahtat204.gitlab.data.queries.GetUserProjectsByNameQuery
import com.ahtat204.gitlab.data.remote.repositories.mapAndHandleErrors
import com.ahtat204.gitlab.domain.di.OfflineApolloClient
import com.ahtat204.gitlab.domain.di.OnlineApolloClient
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.annotations.ApolloExperimental
import com.apollographql.apollo.api.Operation
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.exception.DefaultApolloException
import com.apollographql.cache.normalized.FetchPolicy
import com.apollographql.cache.normalized.apolloStore
import com.apollographql.cache.normalized.watch
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of [GraphQlRepository] that serves as the central hub for all GitLab GraphQL interactions.
 *
 * ## Architecture: Unified Repository (SSOT)
 * This class is designed as a single, consolidated repository for all domain data (Projects, Profiles, Commits, etc.).
 * By avoiding a split into multiple domain-specific repositories, we:
 * - **Reduce Allocation**: Single singleton instance injected across all ViewModels.
 * - **Ensure Consistency**: All queries share the same [ApolloClient] instance and its normalized cache.
 * - **Streamline DI**: Simplifies Dagger/Hilt configuration by providing a one-stop-shop for GraphQL data.
 *
 * ## Data Strategy
 * - **Reactive Streams**: Returns Kotlin [Flow] to provide real-time updates when the cache changes.
 * - **Normalized Caching**: Leverages Apollo's cache to minimize network requests and ensure data integrity.
 * - **Performance**: Annotated with [Singleton] to persist across the app's lifecycle without redundant object creation.
 *
 * @param online The primary GraphQL engine used for network transport and cache management.
 * @author Lahcen AHTAT
 */
@Singleton
class ApolloGraphQLRepository @Inject constructor(
    @OnlineApolloClient private val online: ApolloClient,
    @OfflineApolloClient private val offline: ApolloClient
) : GraphQlRepository {
    /**
     * Streams all projects the authenticated user has contributed to.
     * @return A [Flow] emitting [GetMyPersonalProjectsQuery.Data] objects.
     *
     * ### Behavior
     * - Executes [GetMyPersonalProjectsQuery] with the provided fetch policy.
     * - Uses Apollo’s [watch] to continuously observe changes.
     * - Filters out null results with `mapNotNull`.
     * - Logs exceptions with [android.util.Log.e] while keeping the stream alive.
     * - throws [kotlinx.coroutines.CancellationException] to avoid wasting resources
     * Query Example:
     * ```
     *     currentUser {
     *         avatarUrl
     *         projectMemberships(first: 10) {
     *             __typename
     *             nodes {
     *                 __typename
     *                 id
     *                 project {
     *
     *                     topics
     *                     lastActivityAt
     *                     __typename
     *                     languages {
     *                         color
     *                         name
     *                     }
     *                     name
     *                     fullPath
     *                     description
     *                     visibility
     *                     pipelines(first: 1){
     *                         nodes {
     *                             __typename
     *                             id
     *                             status
     *                         }
     *                     }
     *                 }
     *             }
     *             pageInfo {
     *                 __typename
     *                 hasNextPage
     *                 endCursor
     *             }
     *         }
     *     }
     * }
     * ```
     */
    @OptIn(ApolloExperimental::class)
    override suspend fun getAllProjects(isOffline: Boolean): Flow<GetMyPersonalProjectsQuery.Data> {
        return if (isOffline)
            offline.query(GetMyPersonalProjectsQuery()).watch()
                .mapAndHandleErrors()
        else online.query(GetMyPersonalProjectsQuery()).watch()
            .mapAndHandleErrors()
    }

    /**
     * Retrieves a project overview  for a given project.(full description , star count, fork count )
     *
     * @param id The unique identifier of the project.
     * @return A [Flow] emitting [GetProjectDetailsQuery.Data] objects, or null if unavailable.
     *
     * ### Behavior
     * - Executes [GetProjectDetailsQuery] with the provided project ID.
     * - Uses Apollo’s normalized caching with [FetchPolicy.CacheFirst].
     * - Emits results reactively via Flow.
     * - Uses Apollo’s [watch] to continuously observe changes.
     * - Logs errors without terminating the stream.
     * - throws [kotlinx.coroutines.CancellationException] to avoid wasting resources
     * Query Example
     * ``` GraphQL
     *  project(fullPath: $projectPath) {
     *
     *         __typename
     *         pipelineCounts{
     *             pending
     *             running
     *         }
     *         namespace {
     *             path
     *         }
     *         openIssuesCount
     *         fullPath
     *         openMergeRequestsCount
     *         forksCount
     *         starCount
     *         id
     *         name
     *         description
     *         }
     */
    override suspend fun getProjectById(
        id: String,
        isOffline: Boolean
    ): Flow<GetProjectDetailsQuery.Data?> {
        return if (!isOffline) online.query(GetProjectDetailsQuery(id))
            .watch().mapAndHandleErrors()
        else online.query(GetProjectDetailsQuery(id))
            .watch().mapAndHandleErrors()
    }

    override suspend fun <D : Operation.Data> writeToDatabase(operation: Operation<D>) {
        val cached = online.apolloStore.readOperation(operation)
        if (cached.data == null || cached.hasErrors() || cached.exception != null) {
            throw DefaultApolloException(message = "error occurred while querying the inMemory ApolloStore ")
        }

        offline.apolloStore.writeOperation(operation, data = cached.data!!)
    }

    /**
     * Retrieves profile data of the currentUser
     * @return A [Flow] emitting [GetMyProfileQuery.Data] objects, or null if unavailable.
     *
     * ### Behavior
     * - Executes [GetMyProfileQuery].
     * - Uses Apollo’s normalized caching with [FetchPolicy.CacheFirst].
     * - Emits results reactively via Flow.
     * - Logs errors without terminating the stream.
     * Query Example
     * ```
     *     currentUser {
     *         id
     *         name
     *         username
     *         publicEmail
     *         avatarUrl
     *         webUrl
     *         status {
     *             availability
     *             emoji
     *             message
     *
     *         }
     *         bio
     *         location
     *         github
     *         jobTitle
     *         projectCount
     *         linkedin
     *     }
     * ```
     */
    override fun getMyProfile(isOffline: Boolean): Flow<GetMyProfileQuery.Data> {
        return online.query(GetMyProfileQuery()).watch()
            .mapAndHandleErrors()
    }

    /**
     * Retrieves a paginated list of first 20 commits a given project repository .
     *
     * @param id The unique identifier of the project.
     * @param cursor:(optional)  pagination index ,match Gitlab Graphql's startCursor
     * @return A [Flow] emitting [GetRepositoryCommitsQuery.Data] objects, or null if unavailable.
     *
     * ### Behavior
     * - Executes [GetRepositoryCommitsQuery] with the provided project ID.
     * - Uses Apollo’s normalized caching with [FetchPolicy.CacheFirst].
     * - Emits results reactively via Flow.
     * - Uses Apollo’s [watch] to continuously observe changes.
     * - Logs errors without terminating the stream.
     * - throws [kotlinx.coroutines.CancellationException] to avoid wasting resources
     * query example
     * ``` GraphQL
     *    project(fullPath: $projectPath){
     *         __typename
     *         repository {
     *             __typename
     *             branchNames(searchPattern: "*", offset: 0, limit: 100)
     *             commits(ref:"main",first: 20,after: $cursor) {
     *                 __typename
     *                 nodes {
     *                     __typename
     *                     id
     *                     sha
     *                     name
     *                     message
     *                     authorName
     *                     committedDate
     *                     signature {
     *                         __typename
     *                         verificationStatus
     *                     }
     *
     *                 }
     *                 pageInfo {
     *                     __typename
     *                     endCursor
     *                     hasNextPage
     *                     startCursor
     *                 }
     *             }
     *             __typename
     *
     *         }
     *
     *     }
     * ```
     */
    override suspend fun getProjectCommits(
        id: String, branch: String, cursor: String?, isOffline: Boolean
    ): Flow<GetRepositoryCommitsQuery.Data?> {
        return online.query(
            GetRepositoryCommitsQuery(
                id, branch = branch, cursor = Optional.presentIfNotNull(cursor)
            )
        ).watch().mapAndHandleErrors()
            .fetchAndMergeCommits(client = online, branch, id, cursor)
    }

    /**
     * Retrieves the repository tree for a given project.
     *
     * @param project The unique identifier of the project.
     * @param skip: a pseudo-pagination key to determine how many branches you want to skip before fetching
     * @return A [Flow] emitting [GetRepositoryBranchesQuery.Data] objects, or null if unavailable.
     *
     * ### Behavior
     * - Executes [GetRepositoryBranchesQuery] with the provided project ID.
     * - Uses Apollo’s normalized caching with [FetchPolicy.CacheFirst].
     * - Emits results reactively via Flow.
     * - Uses Apollo’s [watch] to continuously observe changes.
     * - Logs errors without terminating the stream.
     * - throws [kotlinx.coroutines.CancellationException] to avoid wasting resources
     * query example
     * ``` GraphQL
     *    project(fullPath: $projectPath){
     *         id
     *         repository{
     *             branchNames(searchPattern: "*",limit: 20,offset:$skip)
     *         }
     *     }
     * ```
     */
    override suspend fun getRepositoryBranches(
        project: String, skip: Int, isOffline: Boolean
    ): Flow<GetRepositoryBranchesQuery.Data> {
        return online.query(GetRepositoryBranchesQuery(project, skip))
            .watch().mapAndHandleErrors()
    }

    /**
     * Retrieves the repository tree for a given project.
     *
     * @param id The unique identifier of the project.
     * @return A [Flow] emitting [GetProjectDetailsQuery.Data] objects, or null if unavailable.
     *
     * ### Behavior
     * - Executes [GetProjectRepositoryQuery] with the provided project ID.
     * - Uses Apollo’s normalized caching with [FetchPolicy.CacheFirst].
     * - Emits results reactively via Flow.
     * - Uses Apollo’s [watch] to continuously observe changes.
     * - Logs errors without terminating the stream.
     * - throws [kotlinx.coroutines.CancellationException] to avoid wasting resources

     * query example
     * ``` GraphQL
     *     project(fullPath: $projectPath){
     *         id
     *         repository {
     *             branchNames(searchPattern: "*",limit: 20,offset: $skip)
     *             rootRef
     *         tree(ref: $branch){
     *             blobs{
     *                 nodes {
     *                     id
     *                     name
     *                     webUrl
     *                     path
     *                 }
     *
     *             }
     *
     *         }
     *         }
     *     }
     * ```
     */
    override suspend fun getProjectRepository(
        id: String, branch: String?, path: String?, isOffline: Boolean
    ): Flow<GetProjectRepositoryQuery.Data?> {
        return online.query(
            GetProjectRepositoryQuery(
                id,
                branch = Optional.presentIfNotNull(branch),
                path = Optional.presentIfNotNull(path)
            )
        ).watch().mapAndHandleErrors()
    }

    /**
     * Streams all projects belonging to a specific user identified by their username.
     *
     * @param userName The unique username of the GitLab user.
     * @return A reactive stream emitting the user's project collection metadata, or null if not found.
     *
     * ### Behavior
     * - Executes [GetUserProjectsByNameQuery] with the provided username.
     * - Uses Apollo’s normalized caching with [FetchPolicy.CacheFirst].
     * - Emits results reactively via Flow using [watch] to observe changes.
     * - Handles errors gracefully via [mapAndHandleErrors].
     * - Throws [kotlinx.coroutines.CancellationException] if the collection coroutine scope is cancelled.
     */
    override suspend fun getUserProjectsByName(
        userName: String, isOffline: Boolean
    ): Flow<GetUserProjectsByNameQuery.Data?> {
        return online.query(GetUserProjectsByNameQuery(userName))
            .watch().mapAndHandleErrors()
    }
}
