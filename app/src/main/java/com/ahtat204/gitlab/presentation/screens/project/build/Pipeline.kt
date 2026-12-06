package com.ahtat204.gitlab.presentation.screens.project.build

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.ahtat204.gitlab.presentation.activities.ui.theme.titleFont
import com.ahtat204.gitlab.presentation.viewmodels.project.build.PipelineViewModel

@Composable
fun Pipeline(
    project: String,
    pipeline: String,
    navController: NavController,
    x: PaddingValues,
    viewModel: PipelineViewModel = hiltViewModel()
) {
    LaunchedEffect(true) {
        viewModel.loadProjectPipeline(project = project, pipeline = pipeline)
    }

    val pipeline by viewModel.pipeline.collectAsStateWithLifecycle()
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .padding(x)
            .background(Color.Black)
    ) {
        Row(
            modifier = Modifier
                .background(Color.Black)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = pipeline?.name ?: "Pipeline",
                fontFamily = titleFont,
                textAlign = TextAlign.Center,
                fontSize = 20.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.0f)
                    .offset(20.dp, 0.dp)
            )
            /*  IconButton(
                  onClick = { viewModel.refetchProject(path) },
                  modifier = Modifier.weight(0.1f)
              ) {
                  Icon(Icons.Default.Refresh, contentDescription = null)
              }*/
        }
    }
}