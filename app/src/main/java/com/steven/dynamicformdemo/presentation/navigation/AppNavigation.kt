package com.steven.dynamicformdemo.presentation.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Drafts
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.steven.dynamicformdemo.ui.theme.AppThemeMode
import com.steven.dynamicformdemo.ui.theme.ThemePreferenceManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation() {
    val currentUser by AuthSessionManager::currentUser
    val connectionState by ConnectionStateHolder.state.collectAsState()

    Surface {
        if (currentUser == null) {
            LoginScreen(onLoginSuccess = {})
            return@Surface
        }

        val navController = rememberNavController()
        val context = LocalContext.current
        val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
        val drawerScope = rememberCoroutineScope()

        val pendingSyncViewModel: PendingSyncViewModel = viewModel()
        val draftsViewModel: DraftsViewModel = viewModel()
        val pendingSyncState = pendingSyncViewModel.uiState
        val draftsState = draftsViewModel.uiState

        val unsyncedCount = pendingSyncState.waitingCount + pendingSyncState.failedCount
        val draftCount = draftsState.draftCount
        val offlineWorkCount = unsyncedCount + draftCount

        var showLogoutWarning by remember { mutableStateOf(false) }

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

        fun navigateTopLevel(route: String) {
            navController.navigateToTopLevelRoute(route)
            drawerScope.launch { drawerState.close() }
        }

        if (showLogoutWarning) {
            LogoutWarningDialog(
                offlineWorkCount = offlineWorkCount,
                unsyncedCount = unsyncedCount,
                draftCount = draftCount,
                onDismiss = { showLogoutWarning = false },
                onConfirmLogout = {
                    showLogoutWarning = false
                    logoutNow()
                }
            )
        }

        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(0.36f),
                    drawerContainerColor = MaterialTheme.colorScheme.surface
                ) {
                    AppDrawer(
                        currentRoute = currentRoute,
                        draftCount = draftCount,
                        pendingSyncCount = unsyncedCount,
                        onForms = { navigateTopLevel(AppRoutes.FORM_SELECTION) },
                        onJobs = { navigateTopLevel(AppRoutes.SIGNING_JOBS) },
                        onHistory = { navigateTopLevel(AppRoutes.SUBMISSION_HISTORY) },
                        onDrafts = { navigateTopLevel(AppRoutes.DRAFTS) },
                        onSync = {
                            SyncScheduler.requestOneTimeOfflineSync(context)
                            navigateTopLevel(AppRoutes.PENDING_SYNC)
                        },
                        onSettings = { navigateTopLevel(AppRoutes.SETTINGS) }
                    )
                }
            }
        ) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                topBar = {
                    TopAppBar(
                        navigationIcon = {
                            IconButton(
                                onClick = {
                                    drawerScope.launch { drawerState.open() }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Menu,
                                    contentDescription = "Open navigation"
                                )
                            }
                        },
                        title = {
                            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                Text(
                                    text = "SIGNY",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Black
                                )
                                Text(
                                    text = routeTitle(currentRoute),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        },
                        actions = {
                            ThemeToggleAction()
                            ConnectionStatusChip(connectionState = connectionState)

                            AssistChip(
                                onClick = { navigateTopLevel(AppRoutes.SETTINGS) },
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
                                Text("Logout", fontWeight = FontWeight.Bold)
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            titleContentColor = MaterialTheme.colorScheme.onBackground,
                            navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                            actionIconContentColor = MaterialTheme.colorScheme.onBackground
                        )
                    )
                }
            ) { innerPadding ->
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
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
                                uiState.isLoading -> LoadingScreen()
                                uiState.errorMessage != null -> ErrorScreen(
                                    message = uiState.errorMessage
                                )
                                else -> FormSelectionScreen(
                                    forms = uiState.filteredForms,
                                    allFormCount = uiState.forms.size,
                                    activeFormCount = uiState.activeForms.size,
                                    searchQuery = uiState.searchQuery,
                                    showOnlyActive = uiState.showOnlyActive,
                                    onSearchQueryChange = viewModel::updateSearchQuery,
                                    onShowOnlyActiveChange = viewModel::updateShowOnlyActive,
                                    onRefresh = viewModel::loadForms,
                                    onFormSelected = { form ->
                                        navController.navigate(AppRoutes.dynamicForm(form.formId))
                                    },
                                    onOpenSigningJobs = {
                                        navigateTopLevel(AppRoutes.SIGNING_JOBS)
                                    },
                                    onOpenSubmissionHistory = {
                                        navigateTopLevel(AppRoutes.SUBMISSION_HISTORY)
                                    },
                                    onOpenPendingSync = {
                                        SyncScheduler.requestOneTimeOfflineSync(context)
                                        navigateTopLevel(AppRoutes.PENDING_SYNC)
                                    }
                                )
                            }
                        }

                        composable(AppRoutes.SIGNING_JOBS) {
                            SigningJobsScreen(
                                onClose = { navigateTopLevel(AppRoutes.FORM_SELECTION) },
                                onOpenJob = { jobId ->
                                    navController.navigate(AppRoutes.signingJobForm(jobId))
                                }
                            )
                        }

                        composable(AppRoutes.SIGNING_JOB_FORM) { entry ->
                            val jobId = entry.arguments?.getString("jobId").orEmpty()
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
                                onClose = { navigateTopLevel(AppRoutes.FORM_SELECTION) }
                            )
                        }

                        composable(AppRoutes.PENDING_SYNC) {
                            when {
                                pendingSyncState.isLoading -> LoadingScreen()
                                pendingSyncState.errorMessage != null -> ErrorScreen(
                                    message = pendingSyncState.errorMessage
                                )
                                else -> PendingSyncScreen(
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

                        composable(AppRoutes.DRAFTS) {
                            DraftsScreen(
                                viewModel = draftsViewModel,
                                onOpenForms = { navigateTopLevel(AppRoutes.FORM_SELECTION) },
                                onOpenPendingSync = {
                                    SyncScheduler.requestOneTimeOfflineSync(context)
                                    navigateTopLevel(AppRoutes.PENDING_SYNC)
                                },
                                onResumeDraft = { draftId ->
                                    navController.navigate(AppRoutes.draftForm(draftId))
                                }
                            )
                        }

                        composable(AppRoutes.DRAFT_FORM) { entry ->
                            val draftId = entry.arguments?.getString("draftId").orEmpty()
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
                                    navigateTopLevel(AppRoutes.PENDING_SYNC)
                                }
                            )
                        }

                        composable(AppRoutes.DYNAMIC_FORM) { entry ->
                            val formId = entry.arguments?.getString("formId").orEmpty()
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
private fun AppDrawer(
    currentRoute: String?,
    draftCount: Int,
    pendingSyncCount: Int,
    onForms: () -> Unit,
    onJobs: () -> Unit,
    onHistory: () -> Unit,
    onDrafts: () -> Unit,
    onSync: () -> Unit,
    onSettings: () -> Unit
) {
    Column(modifier = Modifier.padding(14.dp)) {
        Text(
            text = "SIGNY",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Black
        )
        Text(
            text = "Signing App",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Black
        )
        Spacer(modifier = Modifier.height(14.dp))

        DrawerItem(
            label = "Forms",
            icon = Icons.Filled.Description,
            selected = isFormsRoute(currentRoute),
            onClick = onForms
        )
        DrawerItem(
            label = "Signing Jobs",
            icon = Icons.Filled.Work,
            selected = isJobsRoute(currentRoute),
            onClick = onJobs
        )
        DrawerItem(
            label = "History",
            icon = Icons.Filled.History,
            selected = currentRoute == AppRoutes.SUBMISSION_HISTORY,
            onClick = onHistory
        )
        DrawerItem(
            label = if (draftCount > 0) "Drafts ($draftCount)" else "Drafts",
            icon = Icons.Filled.Drafts,
            selected = currentRoute == AppRoutes.DRAFTS,
            onClick = onDrafts
        )
        DrawerItem(
            label = if (pendingSyncCount > 0) "Pending Sync ($pendingSyncCount)" else "Pending Sync",
            icon = Icons.Filled.Sync,
            selected = currentRoute == AppRoutes.PENDING_SYNC,
            onClick = onSync
        )
        DrawerItem(
            label = "Settings",
            icon = Icons.Filled.Settings,
            selected = currentRoute == AppRoutes.SETTINGS,
            onClick = onSettings
        )
    }
}

@Composable
private fun DrawerItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    NavigationDrawerItem(
        label = { Text(label, fontWeight = FontWeight.SemiBold) },
        selected = selected,
        onClick = onClick,
        icon = { Icon(imageVector = icon, contentDescription = null) },
        modifier = Modifier.padding(vertical = 2.dp)
    )
}

@Composable
private fun ThemeToggleAction() {
    val isDark = ThemePreferenceManager.currentMode == AppThemeMode.Dark
    TextButton(onClick = { ThemePreferenceManager.toggle() }) {
        Text(
            text = if (isDark) "Light" else "Dark",
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ConnectionStatusChip(connectionState: ConnectionState) {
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
        ConnectionStatus.OFFLINE_CACHE -> "Offline"
        ConnectionStatus.OFFLINE_NO_CACHE -> "No Cache"
        ConnectionStatus.SYNCING -> "Syncing"
    }

    SigningStatusPill(
        text = label,
        tone = tone,
        compact = true,
        modifier = Modifier.padding(end = 6.dp)
    )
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
        title = { Text("Offline work still exists", fontWeight = FontWeight.Black) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("This tablet still has local work saved on it.")
                Text("Unsynced submissions: $unsyncedCount", fontWeight = FontWeight.Bold)
                Text("Saved drafts: $draftCount", fontWeight = FontWeight.Bold)
                Text("Total local items: $offlineWorkCount", fontWeight = FontWeight.Bold)
                Text(
                    text = "Logging out will not delete these items, but they should be synced or submitted later.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirmLogout) { Text("Logout Anyway") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Stay") }
        }
    )
}

private fun routeTitle(route: String?): String {
    return when (route) {
        AppRoutes.FORM_SELECTION, AppRoutes.DYNAMIC_FORM -> "Forms"
        AppRoutes.SIGNING_JOBS, AppRoutes.SIGNING_JOB_FORM -> "Signing Jobs"
        AppRoutes.SUBMISSION_HISTORY -> "Submission History"
        AppRoutes.PENDING_SYNC -> "Pending Sync"
        AppRoutes.DRAFTS, AppRoutes.DRAFT_FORM -> "Drafts"
        AppRoutes.SETTINGS -> "Settings"
        else -> "Signing App"
    }
}

private fun isFormsRoute(route: String?): Boolean {
    return route == AppRoutes.FORM_SELECTION ||
        route == AppRoutes.DYNAMIC_FORM ||
        route == AppRoutes.DRAFT_FORM
}

private fun isJobsRoute(route: String?): Boolean {
    return route == AppRoutes.SIGNING_JOBS || route == AppRoutes.SIGNING_JOB_FORM
}

private fun NavController.navigateToTopLevelRoute(route: String) {
    navigate(route) {
        popUpTo(AppRoutes.FORM_SELECTION) { inclusive = false }
        launchSingleTop = true
    }
}
