package com.steven.dynamicformdemo.presentation.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Drafts
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.steven.dynamicformdemo.auth.AuthSessionManager
import com.steven.dynamicformdemo.data.connection.ConnectionState
import com.steven.dynamicformdemo.data.connection.ConnectionStateHolder
import com.steven.dynamicformdemo.data.connection.ConnectionStatus
import com.steven.dynamicformdemo.data.sync.SyncScheduler
import com.steven.dynamicformdemo.presentation.common.ErrorScreen
import com.steven.dynamicformdemo.presentation.common.LoadingScreen
import com.steven.dynamicformdemo.presentation.common.SigningStatusPill
import com.steven.dynamicformdemo.presentation.common.SigningStatusTone
import com.steven.dynamicformdemo.presentation.drafts.DraftFormRoute
import com.steven.dynamicformdemo.presentation.drafts.DraftsScreen
import com.steven.dynamicformdemo.presentation.drafts.DraftsViewModel
import com.steven.dynamicformdemo.presentation.dynamicform.DynamicFormRoute
import com.steven.dynamicformdemo.presentation.formselection.FormSelectionScreen
import com.steven.dynamicformdemo.presentation.formselection.FormSelectionViewModel
import com.steven.dynamicformdemo.presentation.login.LoginScreen
import com.steven.dynamicformdemo.presentation.pendingsync.PendingSyncScreen
import com.steven.dynamicformdemo.presentation.pendingsync.PendingSyncViewModel
import com.steven.dynamicformdemo.presentation.settings.SettingsScreen
import com.steven.dynamicformdemo.presentation.signingjobs.SigningJobFormRoute
import com.steven.dynamicformdemo.presentation.signingjobs.SigningJobsScreen
import com.steven.dynamicformdemo.presentation.submissionhistory.SubmissionHistoryScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation() {
    val currentUser by AuthSessionManager::currentUser
    val connectionState by ConnectionStateHolder.state.collectAsState()

    Surface {
        if (currentUser == null) {
            LoginScreen(
                onLoginSuccess = {
                    // AuthSessionManager.currentUser changes automatically.
                }
            )
            return@Surface
        }

        val navController = rememberNavController()
        val context = LocalContext.current

        val pendingSyncViewModel: PendingSyncViewModel = viewModel()
        val draftsViewModel: DraftsViewModel = viewModel()

        val pendingSyncState = pendingSyncViewModel.uiState
        val draftsState = draftsViewModel.uiState

        val unsyncedCount = pendingSyncState.waitingCount + pendingSyncState.failedCount
        val draftCount = draftsState.draftCount
        val offlineWorkCount = unsyncedCount + draftCount

        var showLogoutWarning by remember {
            mutableStateOf(false)
        }

        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route

        LaunchedEffect(currentRoute) {
            pendingSyncViewModel.loadPendingSubmissions()
            draftsViewModel.loadDrafts()
        }

        fun logoutNow() {
            SyncScheduler.cancelOfflineSync(context)
            AuthSessionManager.clearSession()
        }

        if (showLogoutWarning) {
            LogoutWarningDialog(
                offlineWorkCount = offlineWorkCount,
                unsyncedCount = unsyncedCount,
                draftCount = draftCount,
                onDismiss = {
                    showLogoutWarning = false
                },
                onConfirmLogout = {
                    showLogoutWarning = false
                    logoutNow()
                }
            )
        }

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "Signing App",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black
                        )
                    },
                    actions = {
                        ConnectionStatusChip(
                            connectionState = connectionState
                        )

                        AssistChip(
                            onClick = {},
                            label = {
                                Text(
                                    text = currentUser?.role ?: "User",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        )

                        TextButton(
                            onClick = {
                                if (offlineWorkCount > 0) {
                                    showLogoutWarning = true
                                } else {
                                    logoutNow()
                                }
                            }
                        ) {
                            Text("Logout")
                        }
                    }
                )
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                AppSideNavigationRail(
                    currentRoute = currentRoute,
                    pendingSyncBadgeCount = unsyncedCount,
                    draftBadgeCount = draftCount,
                    onOpenForms = {
                        navController.navigateToTopLevelRoute(AppRoutes.FORM_SELECTION)
                    },
                    onOpenSigningJobs = {
                        navController.navigateToTopLevelRoute(AppRoutes.SIGNING_JOBS)
                    },
                    onOpenSubmissionHistory = {
                        navController.navigateToTopLevelRoute(AppRoutes.SUBMISSION_HISTORY)
                    },
                    onOpenPendingSync = {
                        SyncScheduler.requestOneTimeOfflineSync(context)
                        navController.navigateToTopLevelRoute(AppRoutes.PENDING_SYNC)
                    },
                    onOpenDrafts = {
                        navController.navigateToTopLevelRoute(AppRoutes.DRAFTS)
                    },
                    onOpenSettings = {
                        navController.navigateToTopLevelRoute(AppRoutes.SETTINGS)
                    }
                )

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = AppRoutes.FORM_SELECTION
                    ) {
                        composable(AppRoutes.FORM_SELECTION) {
                            val viewModel: FormSelectionViewModel = viewModel()
                            val uiState = viewModel.uiState

                            when {
                                uiState.isLoading -> {
                                    LoadingScreen()
                                }

                                uiState.errorMessage != null -> {
                                    ErrorScreen(
                                        message = uiState.errorMessage
                                    )
                                }

                                else -> {
                                    FormSelectionScreen(
                                        forms = uiState.filteredForms,
                                        allFormCount = uiState.forms.size,
                                        activeFormCount = uiState.activeForms.size,
                                        searchQuery = uiState.searchQuery,
                                        showOnlyActive = uiState.showOnlyActive,
                                        onSearchQueryChange = viewModel::updateSearchQuery,
                                        onShowOnlyActiveChange = viewModel::updateShowOnlyActive,
                                        onRefresh = viewModel::loadForms,
                                        onFormSelected = { form ->
                                            navController.navigate(
                                                AppRoutes.dynamicForm(form.formId)
                                            )
                                        },
                                        onOpenSigningJobs = {
                                            navController.navigateToTopLevelRoute(
                                                AppRoutes.SIGNING_JOBS
                                            )
                                        },
                                        onOpenSubmissionHistory = {
                                            navController.navigateToTopLevelRoute(
                                                AppRoutes.SUBMISSION_HISTORY
                                            )
                                        },
                                        onOpenPendingSync = {
                                            SyncScheduler.requestOneTimeOfflineSync(context)
                                            navController.navigateToTopLevelRoute(
                                                AppRoutes.PENDING_SYNC
                                            )
                                        }
                                    )
                                }
                            }
                        }

                        composable(AppRoutes.SIGNING_JOBS) {
                            SigningJobsScreen(
                                onClose = {
                                    navController.navigateToTopLevelRoute(
                                        AppRoutes.FORM_SELECTION
                                    )
                                },
                                onOpenJob = { jobId ->
                                    navController.navigate(
                                        AppRoutes.signingJobForm(jobId)
                                    )
                                }
                            )
                        }

                        composable(AppRoutes.SIGNING_JOB_FORM) { backStackEntry ->
                            val jobId = backStackEntry.arguments
                                ?.getString("jobId")
                                .orEmpty()

                            SigningJobFormRoute(
                                jobId = jobId,
                                onFinished = {
                                    draftsViewModel.loadDrafts()
                                    pendingSyncViewModel.loadPendingSubmissions()

                                    navController.popBackStack(
                                        route = AppRoutes.SIGNING_JOBS,
                                        inclusive = false
                                    )
                                },
                                onBack = {
                                    draftsViewModel.loadDrafts()
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable(AppRoutes.SUBMISSION_HISTORY) {
                            SubmissionHistoryScreen(
                                onClose = {
                                    navController.navigateToTopLevelRoute(
                                        AppRoutes.FORM_SELECTION
                                    )
                                }
                            )
                        }

                        composable(AppRoutes.PENDING_SYNC) {
                            when {
                                pendingSyncState.isLoading -> {
                                    LoadingScreen()
                                }

                                pendingSyncState.errorMessage != null -> {
                                    ErrorScreen(
                                        message = pendingSyncState.errorMessage
                                    )
                                }

                                else -> {
                                    PendingSyncScreen(
                                        submissions = pendingSyncState.filteredSubmissions,
                                        waitingCount = pendingSyncState.waitingCount,
                                        failedCount = pendingSyncState.failedCount,
                                        syncedCount = pendingSyncState.syncedCount,
                                        searchQuery = pendingSyncState.searchQuery,
                                        showWaitingOnly = pendingSyncState.showWaitingOnly,
                                        isSyncing = pendingSyncState.isSyncing,
                                        syncMessage = pendingSyncState.syncMessage,
                                        onSearchQueryChange = pendingSyncViewModel::updateSearchQuery,
                                        onShowWaitingOnlyChange = pendingSyncViewModel::updateShowWaitingOnly,
                                        onRefresh = pendingSyncViewModel::loadPendingSubmissions,
                                        onSyncNow = pendingSyncViewModel::syncNow,
                                        onClearSyncedItems = pendingSyncViewModel::clearSyncedItems
                                    )
                                }
                            }
                        }

                        composable(AppRoutes.DRAFTS) {
                            DraftsScreen(
                                viewModel = draftsViewModel,
                                onOpenForms = {
                                    navController.navigateToTopLevelRoute(
                                        AppRoutes.FORM_SELECTION
                                    )
                                },
                                onOpenPendingSync = {
                                    SyncScheduler.requestOneTimeOfflineSync(context)
                                    navController.navigateToTopLevelRoute(
                                        AppRoutes.PENDING_SYNC
                                    )
                                },
                                onResumeDraft = { draftId ->
                                    navController.navigate(
                                        AppRoutes.draftForm(draftId)
                                    )
                                }
                            )
                        }

                        composable(AppRoutes.DRAFT_FORM) { backStackEntry ->
                            val draftId = backStackEntry.arguments
                                ?.getString("draftId")
                                .orEmpty()

                            DraftFormRoute(
                                draftId = draftId,
                                onFinished = {
                                    draftsViewModel.loadDrafts()
                                    pendingSyncViewModel.loadPendingSubmissions()

                                    navController.popBackStack(
                                        route = AppRoutes.DRAFTS,
                                        inclusive = false
                                    )
                                },
                                onBack = {
                                    draftsViewModel.loadDrafts()
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable(AppRoutes.SETTINGS) {
                            SettingsScreen(
                                displayName = currentUser?.displayName ?: "Field Officer",
                                role = currentUser?.role ?: "Mobile User",
                                connectionState = connectionState,
                                onRequestSync = {
                                    SyncScheduler.requestOneTimeOfflineSync(context)
                                    pendingSyncViewModel.loadPendingSubmissions()
                                },
                                onOpenPendingSync = {
                                    SyncScheduler.requestOneTimeOfflineSync(context)
                                    navController.navigateToTopLevelRoute(AppRoutes.PENDING_SYNC)
                                }
                            )
                        }

                        composable(AppRoutes.DYNAMIC_FORM) { backStackEntry ->
                            val formId = backStackEntry.arguments
                                ?.getString("formId")
                                .orEmpty()

                            DynamicFormRoute(
                                formId = formId,
                                onFinished = {
                                    draftsViewModel.loadDrafts()
                                    pendingSyncViewModel.loadPendingSubmissions()

                                    navController.popBackStack(
                                        route = AppRoutes.FORM_SELECTION,
                                        inclusive = false
                                    )
                                },
                                onBack = {
                                    draftsViewModel.loadDrafts()
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LogoutWarningDialog(
    offlineWorkCount: Int,
    unsyncedCount: Int,
    draftCount: Int,
    onDismiss: () -> Unit,
    onConfirmLogout: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Offline work still exists",
                fontWeight = FontWeight.Black
            )
        },
        text = {
            Column {
                Text(
                    text = "This tablet still has local work saved on it.",
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = "Unsynced submissions: $unsyncedCount",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Saved drafts: $draftCount",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Total local items: $offlineWorkCount",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Logging out will not delete these items, but the field officer may forget to sync or submit them later.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onConfirmLogout
            ) {
                Text("Logout Anyway")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text("Stay")
            }
        }
    )
}

@Composable
private fun ConnectionStatusChip(
    connectionState: ConnectionState
) {
    val tone = when (connectionState.status) {
        ConnectionStatus.UNKNOWN -> SigningStatusTone.Neutral
        ConnectionStatus.ONLINE -> SigningStatusTone.Success
        ConnectionStatus.OFFLINE_CACHE -> SigningStatusTone.Warning
        ConnectionStatus.OFFLINE_NO_CACHE -> SigningStatusTone.Error
        ConnectionStatus.SYNCING -> SigningStatusTone.Info
    }

    val label = when (connectionState.status) {
        ConnectionStatus.UNKNOWN -> "Unknown"
        ConnectionStatus.ONLINE -> "Online"
        ConnectionStatus.OFFLINE_CACHE -> "Offline Cache"
        ConnectionStatus.OFFLINE_NO_CACHE -> "No Cache"
        ConnectionStatus.SYNCING -> "Syncing"
    }

    SigningStatusPill(
        text = label,
        tone = tone,
        compact = true,
        modifier = Modifier.padding(end = 8.dp)
    )
}

@Composable
private fun AppSideNavigationRail(
    currentRoute: String?,
    pendingSyncBadgeCount: Int,
    draftBadgeCount: Int,
    onOpenForms: () -> Unit,
    onOpenSigningJobs: () -> Unit,
    onOpenSubmissionHistory: () -> Unit,
    onOpenPendingSync: () -> Unit,
    onOpenDrafts: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val isFormsSelected =
        currentRoute == AppRoutes.FORM_SELECTION ||
                currentRoute == AppRoutes.DYNAMIC_FORM ||
                currentRoute == AppRoutes.DRAFT_FORM

    val isJobsSelected =
        currentRoute == AppRoutes.SIGNING_JOBS ||
                currentRoute == AppRoutes.SIGNING_JOB_FORM

    val isHistorySelected =
        currentRoute == AppRoutes.SUBMISSION_HISTORY

    val isPendingSyncSelected =
        currentRoute == AppRoutes.PENDING_SYNC

    val isDraftsSelected =
        currentRoute == AppRoutes.DRAFTS

    val isSettingsSelected =
        currentRoute == AppRoutes.SETTINGS

    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier.padding(top = 14.dp, bottom = 14.dp)
        ) {
            Text(
                text = "SA",
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Black
            )

            NavigationRailItem(
                selected = isFormsSelected,
                onClick = onOpenForms,
                icon = {
                    RailIcon(
                        icon = Icons.Filled.Description,
                        contentDescription = "Forms"
                    )
                },
                label = {
                    Text("Forms")
                },
                alwaysShowLabel = true
            )

            NavigationRailItem(
                selected = isJobsSelected,
                onClick = onOpenSigningJobs,
                icon = {
                    RailIcon(
                        icon = Icons.Filled.Work,
                        contentDescription = "Signing Jobs"
                    )
                },
                label = {
                    Text("Jobs")
                },
                alwaysShowLabel = true
            )

            NavigationRailItem(
                selected = isHistorySelected,
                onClick = onOpenSubmissionHistory,
                icon = {
                    RailIcon(
                        icon = Icons.Filled.History,
                        contentDescription = "Submission History"
                    )
                },
                label = {
                    Text("History")
                },
                alwaysShowLabel = true
            )

            NavigationRailItem(
                selected = isDraftsSelected,
                onClick = onOpenDrafts,
                icon = {
                    RailIconWithBadge(
                        icon = Icons.Filled.Drafts,
                        contentDescription = "Drafts",
                        badgeCount = draftBadgeCount
                    )
                },
                label = {
                    Text("Drafts")
                },
                alwaysShowLabel = true
            )

            NavigationRailItem(
                selected = isPendingSyncSelected,
                onClick = onOpenPendingSync,
                icon = {
                    RailIconWithBadge(
                        icon = Icons.Filled.Sync,
                        contentDescription = "Pending Sync",
                        badgeCount = pendingSyncBadgeCount
                    )
                },
                label = {
                    Text("Sync")
                },
                alwaysShowLabel = true
            )

            NavigationRailItem(
                selected = isSettingsSelected,
                onClick = onOpenSettings,
                icon = {
                    RailIcon(
                        icon = Icons.Filled.Settings,
                        contentDescription = "Settings"
                    )
                },
                label = {
                    Text("Settings")
                },
                alwaysShowLabel = true
            )
        }
    }
}

@Composable
private fun RailIcon(
    icon: ImageVector,
    contentDescription: String
) {
    Icon(
        imageVector = icon,
        contentDescription = contentDescription
    )
}

@Composable
private fun RailIconWithBadge(
    icon: ImageVector,
    contentDescription: String,
    badgeCount: Int
) {
    BadgedBox(
        badge = {
            if (badgeCount > 0) {
                Badge {
                    Text(
                        text = if (badgeCount > 99) {
                            "99+"
                        } else {
                            badgeCount.toString()
                        }
                    )
                }
            }
        }
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription
        )
    }
}

private fun NavController.navigateToTopLevelRoute(
    route: String
) {
    navigate(route) {
        popUpTo(AppRoutes.FORM_SELECTION) {
            inclusive = false
        }

        launchSingleTop = true
    }
}