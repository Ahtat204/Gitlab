package com.ahtat204.gitlab.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ahtat204.gitlab.data.queries.GetProjectMembersQuery
import com.ahtat204.gitlab.presentation.activities.ui.theme.Orange
import com.ahtat204.gitlab.presentation.activities.ui.theme.customFontFamily
import com.ahtat204.gitlab.presentation.activities.ui.theme.titleFont
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@Composable
fun MemberCard(member: GetProjectMembersQuery.Node?, navController: NavController) {
    val encodedId =
        URLEncoder.encode(member?.user?.id as? String, StandardCharsets.UTF_8.toString())
    Card(
        { navController.navigate("member=$encodedId") }, modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp, 10.dp)
            .background(Color.Black)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black)
                .height(80.dp)
                .padding(5.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.background(Color(0xFF000000)),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = member?.user?.name ?: "",
                    fontFamily = customFontFamily,
                    modifier = Modifier.fillMaxWidth(0.7f),
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 2,
                    fontSize = 20.sp
                )
                Text(
                    text = member?.user?.username ?: "",
                    fontFamily = titleFont,
                    fontSize = 12.sp,
                    color = Orange,
                    modifier = Modifier.fillMaxWidth(0.6f),
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 2,

                    )
                Text(
                    text = member?.user?.bio ?: "",
                    fontFamily = titleFont,
                    fontSize = 12.sp,
                    color = Orange,
                    modifier = Modifier.fillMaxWidth(0.9f),
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 2
                )
            }

            Text(
                text = "",
                fontFamily = customFontFamily,
                modifier = Modifier,
                color = Orange
            )
        }
    }
}