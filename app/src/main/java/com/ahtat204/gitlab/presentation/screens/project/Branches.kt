package com.ahtat204.gitlab.presentation.screens.project

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.ahtat204.gitlab.presentation.components.BranchesList
import com.ahtat204.gitlab.presentation.viewmodels.project.repository.BranchesViewModel

@Composable
fun Branches(
    projectPath: String,
    navController: NavHostController,
    x: PaddingValues,
    viewModel: BranchesViewModel = hiltViewModel()
) {


    LaunchedEffect(Unit) {
        viewModel.loadRepositoryBranches(projectPath)
    }
    val branches by viewModel.branches.collectAsStateWithLifecycle()
    BranchesList(branches, viewModel, projectPath, navController, x)


}