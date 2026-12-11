package com.ahtat204.gitlab.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ahtat204.gitlab.presentation.viewmodels.project.repository.BreadCrumb
import com.ahtat204.gitlab.presentation.viewmodels.project.repository.RepositoryViewModel

@Composable
fun PathsBreadCrumb(
    folders: BreadCrumb,
    repositoryViewModel: RepositoryViewModel,
    projectPath: String,
    currentBranch: MutableState<String?>,
    currentScreen: MutableState<RepositoryView>
) {
    Row(
        modifier = Modifier
            .padding(21.dp, 0.dp)
            .horizontalScroll(rememberScrollState())
    ) {
        folders.forEach { (path, name) ->
            Text(
                text = "$name \b /", modifier = Modifier
                    .offset((0).dp, ((-20).dp))
                    .clickable(
                        onClick = {

                            val value = repositoryViewModel.folders.value[path]
                            if (value == null) {
                                repositoryViewModel.folders.value[path] = name
                                if (repositoryViewModel.folders.value.size > 1) repositoryViewModel.folders.value.removeAfterKey(
                                    path
                                )
                            } else {
                                if (repositoryViewModel.folders.value.size > 1) repositoryViewModel.folders.value.removeAfterKey(
                                    path
                                )
                            }

                            repositoryViewModel.loadProjectRepository(
                                projectPath = projectPath,
                                branch = currentBranch.value,
                                folderName = name,
                                folderPath = path
                            )
                            currentScreen.value = RepositoryView.Tree
                        })
            )
        }
    }
}