package com.ahtat204.gitlab.presentation.screens.project

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ahtat204.gitlab.presentation.components.FileContent
import com.ahtat204.gitlab.presentation.viewmodels.project.repository.FileViewModel

@Composable
fun FileScreen(
    project: String,
    branch: String?,
    Path: MutableState<String?>,
    viewModel: FileViewModel = hiltViewModel()
) {
    if (Path.value.isNullOrEmpty()) return
    if (branch.isNullOrEmpty()) return
    val file by viewModel.file.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.loadRepositoryFile(project, Path.value as String, branch)
    }
    Column(
        modifier = Modifier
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
}