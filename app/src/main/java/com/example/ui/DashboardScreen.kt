package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.signOutUser
import com.example.model.BillingCycle
import com.example.model.ClientRecord
import com.example.model.GatewayConfig
import com.example.model.GatewayProviderType
import com.example.model.MembershipStatus
import com.example.model.PlanTier
import com.example.model.ProjectRecord
import com.example.model.ProjectStatus
import com.example.util.WhatsAppLauncher
import com.example.viewmodel.DashboardViewModel
import com.example.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    userEmail: String?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val projectsState by viewModel.projectsState.collectAsStateWithLifecycle()
    val clientsState by viewModel.clientsState.collectAsStateWithLifecycle()
    val gatewaysState by viewModel.gatewaysState.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showAddProjectDialog by remember { mutableStateOf(false) }
    var showAddClientDialog by remember { mutableStateOf(false) }
    var showAddGatewayDialog by remember { mutableStateOf(false) }

    LaunchedEffect(actionMessage) {
        val msg = actionMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearActionMessage()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.panel_title),
                            style = MaterialTheme.typography.titleLarge
                        )
                        if (!userEmail.isNullOrBlank()) {
                            Text(
                                text = userEmail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("panel_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.back_cd)
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { signOutUser(credentialManager, scope) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = stringResource(R.string.sign_out_cd)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    when (selectedTab) {
                        0 -> showAddProjectDialog = true
                        1 -> showAddClientDialog = true
                        else -> showAddGatewayDialog = true
                    }
                },
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
                modifier = Modifier.testTag("panel_add_fab")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = when (selectedTab) {
                        0 -> stringResource(R.string.add_project_cd)
                        1 -> stringResource(R.string.add_client_cd)
                        else -> stringResource(R.string.add_gateway_cd)
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
            ) {
                DashboardSummaryRow(
                    projectsState = projectsState,
                    clientsState = clientsState,
                    gatewaysState = gatewaysState,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )

                val tabs = listOf(
                    stringResource(R.string.tab_projects),
                    stringResource(R.string.tab_clients),
                    stringResource(R.string.tab_gateways)
                )
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.background
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            modifier = Modifier.testTag("panel_tab_$index")
                        )
                    }
                }

                when (selectedTab) {
                    0 -> ProjectsTabContent(
                        state = projectsState,
                        onCycleStatus = viewModel::cycleProjectStatus,
                        onDelete = viewModel::deleteProject
                    )
                    1 -> ClientsTabContent(
                        state = clientsState,
                        onCycleStatus = viewModel::cycleClientMembershipStatus,
                        onMessageWhatsApp = { client ->
                            val msg = "Hola ${client.name}, te escribo desde DevStudio sobre tu suscripción (${PlanTier.fromRaw(client.planTier).displayName})."
                            WhatsAppLauncher.openWhatsApp(context, msg, client.contactPhone)
                        },
                        onDelete = viewModel::deleteClient
                    )
                    else -> GatewaysTabContent(
                        state = gatewaysState,
                        onToggleGateway = viewModel::toggleGateway
                    )
                }
            }
        }
    }

    if (showAddProjectDialog) {
        AddProjectDialog(
            onDismiss = { showAddProjectDialog = false },
            onConfirm = { title, client, tier, cycle, status, notes ->
                viewModel.addProject(title, client, tier, cycle, status, notes)
                showAddProjectDialog = false
            }
        )
    }

    if (showAddClientDialog) {
        val availableGateways = (gatewaysState as? UiState.Success)?.data
            ?.filter { it.enabled }
            ?.map { it.name }
            ?.ifEmpty { listOf("Stripe", "PayPal", "Pago Móvil") }
            ?: listOf("Stripe", "PayPal", "Pago Móvil")

        AddClientDialog(
            availableGateways = availableGateways,
            onDismiss = { showAddClientDialog = false },
            onConfirm = { name, phone, tier, cycle, status, gateway, amount ->
                viewModel.addClient(name, phone, tier, cycle, status, gateway, amount)
                showAddClientDialog = false
            }
        )
    }

    if (showAddGatewayDialog) {
        AddGatewayDialog(
            onDismiss = { showAddGatewayDialog = false },
            onConfirm = { name, providerType, accountLabel ->
                viewModel.saveGateway(null, name, providerType, true, accountLabel)
                showAddGatewayDialog = false
            }
        )
    }
}

@Composable
private fun DashboardSummaryRow(
    projectsState: UiState<List<ProjectRecord>>,
    clientsState: UiState<List<ClientRecord>>,
    gatewaysState: UiState<List<GatewayConfig>>,
    modifier: Modifier = Modifier
) {
    val activeProjects = (projectsState as? UiState.Success)?.data
        ?.count { it.status != ProjectStatus.COMPLETADO.apiValue } ?: 0
    val activeClients = (clientsState as? UiState.Success)?.data
        ?.count { it.membershipStatus == MembershipStatus.ACTIVA.apiValue } ?: 0
    val activeGateways = (gatewaysState as? UiState.Success)?.data
        ?.count { it.enabled } ?: 0

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        MetricChipCard("Proyectos", activeProjects.toString(), Modifier.weight(1f))
        MetricChipCard("Membresías", activeClients.toString(), Modifier.weight(1f))
        MetricChipCard("Pasarelas", activeGateways.toString(), Modifier.weight(1f))
    }
}

@Composable
private fun MetricChipCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ProjectsTabContent(
    state: UiState<List<ProjectRecord>>,
    onCycleStatus: (ProjectRecord) -> Unit,
    onDelete: (String) -> Unit
) {
    when (state) {
        UiState.Loading -> LoadingPane()
        is UiState.Error -> ErrorPane(state.message)
        is UiState.Success -> {
            if (state.data.isEmpty()) {
                EmptyPane(
                    icon = Icons.Outlined.FolderOpen,
                    title = "Sin proyectos registrados",
                    subtitle = "Pulsa + para crear y dar seguimiento a tus proyectos web o programas."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.data, key = { it.id }) { project ->
                        ProjectItemCard(
                            project = project,
                            onCycleStatus = { onCycleStatus(project) },
                            onDelete = { onDelete(project.id) }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(72.dp)) }
                }
            }
        }
    }
}

@Composable
private fun ProjectItemCard(
    project: ProjectRecord,
    onCycleStatus: () -> Unit,
    onDelete: () -> Unit
) {
    val status = ProjectStatus.fromRaw(project.status)
    val tier = PlanTier.fromRaw(project.planTier)
    val cycle = BillingCycle.fromRaw(project.billingCycle)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = project.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Cliente: ${project.clientName} · ${tier.displayName} (${cycle.label})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = "Eliminar proyecto",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (!project.notes.isNullOrBlank()) {
                Text(
                    text = project.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = when (status) {
                        ProjectStatus.COMPLETADO -> MaterialTheme.colorScheme.primaryContainer
                        ProjectStatus.EN_PROGRESO -> MaterialTheme.colorScheme.secondaryContainer
                        ProjectStatus.PENDIENTE -> MaterialTheme.colorScheme.surfaceVariant
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onCycleStatus)
                ) {
                    Text(
                        text = "${status.label} (tocar para cambiar)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ClientsTabContent(
    state: UiState<List<ClientRecord>>,
    onCycleStatus: (ClientRecord) -> Unit,
    onMessageWhatsApp: (ClientRecord) -> Unit,
    onDelete: (String) -> Unit
) {
    when (state) {
        UiState.Loading -> LoadingPane()
        is UiState.Error -> ErrorPane(state.message)
        is UiState.Success -> {
            if (state.data.isEmpty()) {
                EmptyPane(
                    icon = Icons.Outlined.PeopleOutline,
                    title = "Sin clientes aún",
                    subtitle = "Pulsa + para registrar clientes, su plan activo y la pasarela de pago."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.data, key = { it.id }) { client ->
                        ClientItemCard(
                            client = client,
                            onCycleStatus = { onCycleStatus(client) },
                            onMessageWhatsApp = { onMessageWhatsApp(client) },
                            onDelete = { onDelete(client.id) }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(72.dp)) }
                }
            }
        }
    }
}

@Composable
private fun ClientItemCard(
    client: ClientRecord,
    onCycleStatus: () -> Unit,
    onMessageWhatsApp: () -> Unit,
    onDelete: () -> Unit
) {
    val membership = MembershipStatus.fromRaw(client.membershipStatus)
    val tier = PlanTier.fromRaw(client.planTier)
    val cycle = BillingCycle.fromRaw(client.billingCycle)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = client.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${tier.displayName} · ${cycle.label} · $${String.format("%.2f", client.amountUsd)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Pasarela: ${client.gatewayName} · ${client.contactPhone}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row {
                    IconButton(
                        onClick = onMessageWhatsApp,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Chat,
                            contentDescription = "Escribir por WhatsApp",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = "Eliminar cliente",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = when (membership) {
                    MembershipStatus.ACTIVA -> MaterialTheme.colorScheme.primaryContainer
                    MembershipStatus.PENDIENTE -> MaterialTheme.colorScheme.secondaryContainer
                    MembershipStatus.PAUSADA -> MaterialTheme.colorScheme.surfaceVariant
                },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onCycleStatus)
            ) {
                Text(
                    text = "Membresía: ${membership.label} (tocar para cambiar)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun GatewaysTabContent(
    state: UiState<List<GatewayConfig>>,
    onToggleGateway: (GatewayConfig) -> Unit
) {
    when (state) {
        UiState.Loading -> LoadingPane()
        is UiState.Error -> ErrorPane(state.message)
        is UiState.Success -> {
            if (state.data.isEmpty()) {
                EmptyPane(
                    icon = Icons.Outlined.CreditCard,
                    title = "Configurando pasarelas...",
                    subtitle = "Pulsa + para agregar un método de cobro para tus membresías."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.data, key = { it.id }) { gateway ->
                        val providerType = GatewayProviderType.fromRaw(gateway.providerType)
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = gateway.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = providerType.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    if (gateway.accountLabel.isNotBlank()) {
                                        Text(
                                            text = gateway.accountLabel,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Switch(
                                    checked = gateway.enabled,
                                    onCheckedChange = { onToggleGateway(gateway) },
                                    modifier = Modifier.testTag("gateway_switch_${gateway.id}")
                                )
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(72.dp)) }
                }
            }
        }
    }
}

@Composable
private fun LoadingPane() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ErrorPane(message: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error
        )
    }
}

@Composable
private fun EmptyPane(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(44.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AddProjectDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, PlanTier, BillingCycle, ProjectStatus, String?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var clientName by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var selectedTier by remember { mutableStateOf(PlanTier.ESTANDAR) }
    var selectedCycle by remember { mutableStateOf(BillingCycle.TRIMESTRAL) }
    var selectedStatus by remember { mutableStateOf(ProjectStatus.EN_PROGRESO) }

    val isValid = title.trim().isNotEmpty() && clientName.trim().isNotEmpty()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nuevo Proyecto") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 100) title = it },
                    label = { Text("Nombre del proyecto") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = clientName,
                    onValueChange = { if (it.length <= 80) clientName = it },
                    label = { Text("Cliente") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Plan", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PlanTier.entries.forEach { tier ->
                        FilterChip(
                            selected = selectedTier == tier,
                            onClick = { selectedTier = tier },
                            label = { Text(tier.displayName) }
                        )
                    }
                }
                Text("Ciclo", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BillingCycle.entries.forEach { cycle ->
                        FilterChip(
                            selected = selectedCycle == cycle,
                            onClick = { selectedCycle = cycle },
                            label = { Text(cycle.label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { if (it.length <= 500) notes = it },
                    label = { Text("Notas (opcional)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(title, clientName, selectedTier, selectedCycle, selectedStatus, notes) },
                enabled = isValid
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun AddClientDialog(
    availableGateways: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (String, String, PlanTier, BillingCycle, MembershipStatus, String, Double) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var selectedTier by remember { mutableStateOf(PlanTier.BASICO) }
    var selectedCycle by remember { mutableStateOf(BillingCycle.TRIMESTRAL) }
    var selectedGateway by remember { mutableStateOf(availableGateways.first()) }
    var amountText by remember { mutableStateOf("19.99") }

    val parsedAmount = amountText.replace(',', '.').toDoubleOrNull()
    val isValid = name.trim().isNotEmpty() &&
        phone.trim().isNotEmpty() &&
        parsedAmount != null &&
        parsedAmount in 0.0..100000.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nuevo Cliente / Membresía") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 80) name = it },
                    label = { Text("Nombre o empresa") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { if (it.length <= 30) phone = it },
                    label = { Text("WhatsApp / Teléfono") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Plan", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PlanTier.entries.forEach { tier ->
                        FilterChip(
                            selected = selectedTier == tier,
                            onClick = { selectedTier = tier },
                            label = { Text(tier.displayName) }
                        )
                    }
                }
                Text("Pasarela segura", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    availableGateways.forEach { gw ->
                        FilterChip(
                            selected = selectedGateway == gw,
                            onClick = { selectedGateway = gw },
                            label = { Text(gw) }
                        )
                    }
                }
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Monto USD") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        name,
                        phone,
                        selectedTier,
                        selectedCycle,
                        MembershipStatus.ACTIVA,
                        selectedGateway,
                        parsedAmount ?: 19.99
                    )
                },
                enabled = isValid
            ) {
                Text("Registrar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun AddGatewayDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, GatewayProviderType, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var accountLabel by remember { mutableStateOf("") }
    var providerType by remember { mutableStateOf(GatewayProviderType.CARD) }

    val isValid = name.trim().isNotEmpty()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nueva Pasarela de Pago") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 40) name = it },
                    label = { Text("Nombre (ej. Stripe, Zelle)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Tipo de canal", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GatewayProviderType.entries.forEach { type ->
                        FilterChip(
                            selected = providerType == type,
                            onClick = { providerType = type },
                            label = { Text(type.label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = accountLabel,
                    onValueChange = { if (it.length <= 120) accountLabel = it },
                    label = { Text("Referencia o descripción") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, providerType, accountLabel) },
                enabled = isValid
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
