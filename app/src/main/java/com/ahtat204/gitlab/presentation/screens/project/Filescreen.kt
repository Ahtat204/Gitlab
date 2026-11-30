package com.ahtat204.gitlab.presentation.screens.project

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.ahtat204.gitlab.presentation.components.FileContent
import com.ahtat204.gitlab.presentation.viewmodels.project.repository.RepositoryViewModel

@Composable
fun FileScreen(
    navController: NavHostController,
    project: String,
    branch: String?,
    filePath: String?,
    directoryPath: String,
    x: PaddingValues,
    viewModel: RepositoryViewModel = hiltViewModel()
) {
    if (filePath.isNullOrEmpty()) return
    if (branch.isNullOrEmpty()) return
    LaunchedEffect(Unit) {
        viewModel.loadRepositoryFile(project, filePath as String, branch)
    }
    val file by viewModel.file.collectAsStateWithLifecycle()
    Column(
        modifier = Modifier
            .padding(x)
            .border(
                width = (0.1f).dp, color = Color(0xFF675353), shape = RoundedCornerShape(10.dp)
            )
            .padding(0.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        FileContent(file)
    }
    BackHandler(

    ) {

    }
}