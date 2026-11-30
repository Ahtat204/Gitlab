package com.ahtat204.gitlab.presentation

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
import com.ahtat204.gitlab.presentation.components.removeAfterKey
import com.ahtat204.gitlab.presentation.viewmodels.project.repository.Name
import com.ahtat204.gitlab.presentation.viewmodels.project.repository.Path
import com.ahtat204.gitlab.presentation.viewmodels.project.repository.RepositoryViewModel

@Composable
fun PathBreadCrumb(
    repositoryViewModel: RepositoryViewModel,
    projectPath: String,
    currentBranch: MutableState<String?>,
    folders: LinkedHashMap<Path, Name>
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
                            val value = folders[path]
                            if (value == null) {
                                folders[path] = name
                                if (folders.size > 1) folders.removeAfterKey(
                                    path
                                )
                            } else {
                                if (folders.size > 1) folders.removeAfterKey(
                                    path
                                )
                            }

                            repositoryViewModel.loadProjectRepository(
                                projectPath = projectPath,
                                branch = currentBranch.value,
                                folderName = name,
                                folderPath = path
                            )
                        })
            )
        }
    }
}