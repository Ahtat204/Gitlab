package com.ahtat204.gitlab.presentation.screens.project.build

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ahtat204.gitlab.data.queries.GetProjectPipelineQuery
import com.ahtat204.gitlab.presentation.activities.ui.theme.titleFont
import com.ahtat204.gitlab.presentation.components.JobCard

@Composable
fun Jobs(jobs: GetProjectPipelineQuery.Jobs?, x: PaddingValues, navController: NavController) {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .padding(x)
            .background(Color.Black)
    ) {
        if (jobs?.nodes?.isNotEmpty() == true) {
            Text(
                text = "Your Projects",
                fontFamily = titleFont,
                fontSize = 20.sp,
                modifier = Modifier
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = x,
                verticalArrangement = Arrangement.spacedBy(0.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                items(jobs.nodes, key = { item -> item?.id ?: Any() }) { item ->
                    item?.let {
                        JobCard(
                            it,
                            navController,
                        )
                    }
                }
            }
        }
    }
}