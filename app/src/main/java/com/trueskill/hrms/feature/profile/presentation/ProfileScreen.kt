package com.trueskill.hrms.feature.profile.presentation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.trueskill.hrms.BuildConfig
import com.trueskill.hrms.core.ui.components.AppTextField
import com.trueskill.hrms.core.ui.components.PrimaryButton
import com.trueskill.hrms.core.ui.theme.BlueLight
import com.trueskill.hrms.core.ui.theme.BluePrimary
import com.trueskill.hrms.core.ui.theme.GreyText
import com.trueskill.hrms.core.ui.theme.NavyText
import com.trueskill.hrms.core.ui.theme.ScreenBg

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) viewModel.uploadAvatar(uri.toString())
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Profile") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                actions = { IconButton(onClick = viewModel::load) { Icon(Icons.Default.Refresh, "Refresh") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BluePrimary, titleContentColor = Color.White, navigationIconContentColor = Color.White, actionIconContentColor = Color.White),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().background(ScreenBg).padding(padding).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            when {
                state.loading -> {
                    Spacer(Modifier.height(48.dp))
                    CircularProgressIndicator(color = BluePrimary)
                }
                state.error != null -> {
                    Spacer(Modifier.height(48.dp))
                    Text(state.error!!, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(24.dp))
                }
                state.editing -> {
                    Spacer(Modifier.height(16.dp))
                    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                        AppTextField(state.fullName, viewModel::onFullName, "Full Name", "Your name")
                        Spacer(Modifier.height(12.dp))
                        AppTextField(state.phone, viewModel::onPhone, "Phone", "Your phone")
                        Spacer(Modifier.height(12.dp))
                        AppTextField(state.address, viewModel::onAddress, "Address", "Your address")
                        Spacer(Modifier.height(12.dp))
                        AppTextField(state.pincode, viewModel::onPincode, "Pin Code", "Pin code")
                        state.saveError?.let { Spacer(Modifier.height(8.dp)); Text(it, color = MaterialTheme.colorScheme.error) }
                        Spacer(Modifier.height(20.dp))
                        PrimaryButton("Save Changes", viewModel::save, loading = state.saving)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Cancel",
                            color = GreyText,
                            modifier = Modifier.fillMaxWidth().clickable { viewModel.cancelEditing() }.padding(8.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        )
                    }
                }
                else -> {
                    val p = state.profile!!
                    val origin = com.trueskill.hrms.core.network.SERVER_ORIGIN
                    val avatarFull = p.avatarUrl?.let { origin + it }
                    Spacer(Modifier.height(24.dp))
                    Box(contentAlignment = Alignment.BottomEnd) {
                        Box(
                            modifier = Modifier.size(96.dp).clip(CircleShape).background(BlueLight),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (avatarFull != null) {
                                AsyncImage(
                                    model = avatarFull,
                                    contentDescription = "Avatar",
                                    modifier = Modifier.size(96.dp).clip(CircleShape),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                )
                            } else {
                                Icon(Icons.Default.Person, null, tint = BluePrimary, modifier = Modifier.size(56.dp))
                            }
                        }
                        Box(
                            modifier = Modifier.size(30.dp).clip(CircleShape).background(BluePrimary)
                                .clickable { avatarPicker.launch("image/*") },
                            contentAlignment = Alignment.Center,
                        ) { Icon(Icons.Default.PhotoCamera, contentDescription = "Change photo", tint = Color.White, modifier = Modifier.size(16.dp)) }
                    }
                    Spacer(Modifier.height(24.dp))

                    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                        ProfileRow("Full Name", p.fullName)
                        ProfileRow("Employee ID", p.employeeCode ?: "—")
                        ProfileRow("Email", p.email)
                        ProfileRow("Phone", p.phone ?: "—")
                        ProfileRow("Address", p.address ?: "—")
                        ProfileRow("Pin Code", p.pincode ?: "—")
                        ProfileRow("Department", p.department ?: "—")
                        ProfileRow("Designation", p.designation ?: "—")
                    }
                    Spacer(Modifier.height(24.dp))
                    PrimaryButton("Edit Profile", onClick = viewModel::startEditing, modifier = Modifier.padding(horizontal = 20.dp))
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun ProfileRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, color = NavyText, fontWeight = FontWeight.SemiBold)
        Text(value, color = GreyText)
    }
    Divider(color = Color(0xFFEDEFF4))
}
