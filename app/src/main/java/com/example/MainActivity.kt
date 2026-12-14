package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.signOut
import com.example.data.GrimoireRepository
import com.example.data.RechargeType
import com.example.ui.GrimoireViewModel
import com.example.ui.UiState
import com.example.ui.components.LongRestDialog
import com.example.ui.components.ShortRestDialog
import com.example.ui.screens.CharacterEditorDialog
import com.example.ui.screens.CharacterSwitcherDialog
import com.example.ui.screens.OnboardingHeroScreen
import com.example.ui.screens.PowersScreen
import com.example.ui.screens.SpellsScreen
import com.example.ui.screens.StatusScreen
import com.example.ui.screens.VitalsScreen
import com.example.ui.theme.GrimoireTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class GrimoireTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    VITALS("vitals", R.string.nav_vitals, Icons.Filled.Shield, Icons.Outlined.Shield),
    SPELLS("spells", R.string.nav_spells, Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
    POWERS("powers", R.string.nav_powers, Icons.Filled.LocalFireDepartment, Icons.Outlined.LocalFireDepartment),
    STATUS("status", R.string.nav_status, Icons.Filled.AutoFixHigh, Icons.Outlined.AutoFixHigh),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val systemDark = isSystemInDarkTheme()
            var darkThemeOverride by rememberSaveable { mutableStateOf<Boolean?>(null) }
            val useDarkTheme = darkThemeOverride ?: systemDark

            GrimoireTheme(darkTheme = useDarkTheme) {
                AppContent(
                    isDarkTheme = useDarkTheme,
                    onToggleTheme = { darkThemeOverride = !useDarkTheme },
                )
            }
        }
    }
}

@Composable
private fun AppContent(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
) {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
        )
    } else {
        val uid = user.uid
        key(uid) {
            GrimoireAppShell(
                currentUserId = uid,
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GrimoireAppShell(
    currentUserId: String,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: GrimoireViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                GrimoireViewModel(GrimoireRepository(db), currentUserId)
            }
        },
    )

    val charactersState by viewModel.charactersState.collectAsStateWithLifecycle()
    val activeCharacter by viewModel.activeCharacter.collectAsStateWithLifecycle()
    val powersState by viewModel.powersState.collectAsStateWithLifecycle()
    val powerFilter by viewModel.powerFilter.collectAsStateWithLifecycle()
    val statusesState by viewModel.statusesState.collectAsStateWithLifecycle()
    val statusFilter by viewModel.statusFilter.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(GrimoireTab.VITALS) }
    var showMenu by remember { mutableStateOf(false) }
    var showSwitcherDialog by remember { mutableStateOf(false) }
    var showCreateHeroDialog by remember { mutableStateOf(false) }
    var showEditHeroDialog by remember { mutableStateOf(false) }
    var showShortRestDialog by remember { mutableStateOf(false) }
    var showLongRestDialog by remember { mutableStateOf(false) }
    var showAddPowerDialog by remember { mutableStateOf(false) }
    var showAddStatusDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    DisposableEffect(viewModel) {
        viewModel.ensureSessionActive()
        onDispose {
            if (Firebase.auth.currentUser?.uid != currentUserId) {
                viewModel.prepareForSignOut()
            }
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // Back from secondary tabs returns to Vitals before exiting the app
    BackHandler(enabled = currentTab != GrimoireTab.VITALS) {
        currentTab = GrimoireTab.VITALS
    }

    val characters = (charactersState as? UiState.Success)?.data ?: emptyList()
    val powers = (powersState as? UiState.Success)?.data ?: emptyList()
    val statuses = (statusesState as? UiState.Success)?.data ?: emptyList()
    val hero = activeCharacter

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 680.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = hero?.name ?: stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    navigationIcon = {
                        if (characters.isNotEmpty()) {
                            IconButton(
                                onClick = { showSwitcherDialog = true },
                                modifier = Modifier.testTag("switch_hero_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Groups,
                                    contentDescription = stringResource(R.string.action_switch_hero),
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = onToggleTheme,
                            modifier = Modifier.testTag("toggle_theme_button"),
                        ) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                contentDescription = stringResource(R.string.action_toggle_theme),
                            )
                        }
                        Box {
                            IconButton(
                                onClick = { showMenu = true },
                                modifier = Modifier.testTag("more_menu_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MoreVert,
                                    contentDescription = stringResource(R.string.cd_more_options),
                                )
                            }
                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false },
                            ) {
                                if (hero != null) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.action_edit_hero)) },
                                        leadingIcon = { Icon(Icons.Filled.Edit, contentDescription = null) },
                                        onClick = {
                                            showMenu = false
                                            showEditHeroDialog = true
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.action_switch_hero)) },
                                        leadingIcon = { Icon(Icons.Filled.Groups, contentDescription = null) },
                                        onClick = {
                                            showMenu = false
                                            showSwitcherDialog = true
                                        },
                                    )
                                }
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.action_sign_out)) },
                                    leadingIcon = {
                                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                                    },
                                    onClick = {
                                        showMenu = false
                                        signOut(
                                            credentialManager = credentialManager,
                                            scope = scope,
                                            onBeforeSignOut = { viewModel.prepareForSignOut() },
                                        )
                                    },
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground,
                    ),
                )
            },
            bottomBar = {
                if (hero != null && !useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        GrimoireTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes),
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag("nav_tab_${tab.route}"),
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (hero != null && currentTab == GrimoireTab.POWERS) {
                    ExtendedFloatingActionButton(
                        onClick = { showAddPowerDialog = true },
                        icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                        text = { Text(stringResource(R.string.powers_add)) },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("fab_add_power"),
                    )
                } else if (hero != null && currentTab == GrimoireTab.STATUS) {
                    ExtendedFloatingActionButton(
                        onClick = { showAddStatusDialog = true },
                        icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                        text = { Text(stringResource(R.string.status_add)) },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("fab_add_status"),
                    )
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (hero != null && useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        GrimoireTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes),
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag("nav_rail_${tab.route}"),
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 680.dp)
                            .fillMaxSize(),
                    ) {
                        when (val state = charactersState) {
                            is UiState.Loading -> {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        CircularProgressIndicator(
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(36.dp),
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            text = "Opening your Grimoire...",
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }

                            is UiState.Error -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Text(
                                            text = "Unable to Read Ledger",
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = MaterialTheme.colorScheme.error,
                                        )
                                        Text(
                                            text = state.message,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center,
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Button(
                                            onClick = { viewModel.retryLoading() },
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("retry_ledger_button"),
                                        ) {
                                            Text("Retry")
                                        }
                                    }
                                }
                            }

                            is UiState.Success -> {
                                if (hero == null) {
                                    OnboardingHeroScreen(
                                        isBusy = isBusy,
                                        onSelectPreset = { viewModel.createFromPreset(it) },
                                        onCreateCustom = { showCreateHeroDialog = true },
                                    )
                                } else {
                                    when (currentTab) {
                                        GrimoireTab.VITALS -> VitalsScreen(
                                            character = hero,
                                            powers = powers,
                                            statuses = statuses,
                                            onApplyDamage = { viewModel.applyDamage(hero, it) },
                                            onApplyHealing = { viewModel.applyHealing(hero, it) },
                                            onSetTempHp = { viewModel.setTempHp(hero, it) },
                                            onUpdateDeathSaves = { s, f -> viewModel.updateDeathSaves(hero, s, f) },
                                            onSetInspirationCount = { count -> viewModel.setHeroicInspirationCount(hero, count) },
                                            onSetExhaustionLevel = { lvl -> viewModel.setExhaustionLevel(hero, lvl) },
                                            onOpenShortRest = { showShortRestDialog = true },
                                            onOpenLongRest = { showLongRestDialog = true },
                                            onNavigateToSpells = { currentTab = GrimoireTab.SPELLS },
                                            onNavigateToPowers = { currentTab = GrimoireTab.POWERS },
                                            onNavigateToStatus = { currentTab = GrimoireTab.STATUS },
                                        )

                                        GrimoireTab.SPELLS -> SpellsScreen(
                                            character = hero,
                                            onToggleStandardOrb = { lvl, orb ->
                                                viewModel.toggleSpellSlotOrb(hero, lvl, orb)
                                            },
                                            onAdjustStandardSlot = { lvl, delta ->
                                                viewModel.adjustSpellSlotRemaining(hero, lvl, delta)
                                            },
                                            onTogglePactOrb = { orb ->
                                                viewModel.togglePactSlotOrb(hero, orb)
                                            },
                                            onSetConcentration = { spell ->
                                                viewModel.setConcentrationSpell(hero, spell)
                                            },
                                            onConfigureSlots = { maxList, pactLvl, pactMax ->
                                                viewModel.configureSpellSlotMaximums(hero, maxList, pactLvl, pactMax)
                                            },
                                        )

                                        GrimoireTab.POWERS -> PowersScreen(
                                            powers = powers,
                                            activeFilter = powerFilter,
                                            onFilterChange = viewModel::setPowerFilter,
                                            onAdjustUses = { power, delta ->
                                                viewModel.adjustPowerUses(hero.id, power, delta)
                                            },
                                            onSetUses = { power, target ->
                                                viewModel.setPowerUses(hero.id, power, target)
                                            },
                                            onAddPower = { name, desc, maxUses, recharge ->
                                                viewModel.addPower(hero.id, name, desc, maxUses, recharge)
                                            },
                                            onEditPower = { power, name, desc, maxUses, recharge ->
                                                viewModel.updatePowerDetails(hero.id, power, name, desc, maxUses, recharge)
                                            },
                                            onDeletePower = { power ->
                                                viewModel.deletePower(hero.id, power)
                                            },
                                            showAddDialogExternal = showAddPowerDialog,
                                            onDismissAddDialogExternal = { showAddPowerDialog = false },
                                            onOpenAddDialogExternal = { showAddPowerDialog = true },
                                        )

                                        GrimoireTab.STATUS -> StatusScreen(
                                            statuses = statuses,
                                            activeFilter = statusFilter,
                                            onFilterChange = viewModel::setStatusFilter,
                                            onAddFromPreset = { preset ->
                                                viewModel.addStatusFromPreset(hero.id, preset)
                                            },
                                            onAddCustom = { cat, name, notes, duration, rounds, maxHp ->
                                                viewModel.addStatus(hero.id, cat, name, notes, duration, rounds, maxHp)
                                            },
                                            onEditStatus = { status, cat, name, notes, duration, rounds, maxHp ->
                                                viewModel.updateStatusDetails(hero.id, status, cat, name, notes, duration, rounds, maxHp)
                                            },
                                            onAdjustHp = { status, delta ->
                                                viewModel.adjustStatusHp(hero.id, status, delta)
                                            },
                                            onAdjustRounds = { status, delta ->
                                                viewModel.adjustStatusRounds(hero.id, status, delta)
                                            },
                                            onAdvanceRound = {
                                                viewModel.advanceCombatRound(hero.id)
                                            },
                                            onDeleteStatus = { status ->
                                                viewModel.deleteStatus(hero.id, status)
                                            },
                                            showAddDialogExternal = showAddStatusDialog,
                                            onDismissAddDialogExternal = { showAddStatusDialog = false },
                                            onOpenAddDialogExternal = { showAddStatusDialog = true },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSwitcherDialog) {
        CharacterSwitcherDialog(
            characters = characters,
            activeCharacterId = hero?.id,
            onSelect = { viewModel.selectCharacter(it.id) },
            onCreateNew = { showCreateHeroDialog = true },
            onDelete = { viewModel.deleteCharacter(it) },
            onDismiss = { showSwitcherDialog = false },
        )
    }

    if (showCreateHeroDialog) {
        CharacterEditorDialog(
            initialCharacter = null,
            onDismiss = { showCreateHeroDialog = false },
            onSave = { name, charClass, level, ac, maxHp ->
                viewModel.createCustomCharacter(
                    name = name,
                    charClass = charClass,
                    level = level,
                    armorClass = ac,
                    maxHp = maxHp,
                    spellSlotsMax = List(9) { 0 },
                    pactSlotLevel = 0,
                    pactSlotsMax = 0,
                )
                showCreateHeroDialog = false
            },
        )
    }

    if (showEditHeroDialog && hero != null) {
        CharacterEditorDialog(
            initialCharacter = hero,
            onDismiss = { showEditHeroDialog = false },
            onSave = { name, charClass, level, ac, maxHp ->
                viewModel.updateCharacterProfile(
                    character = hero,
                    name = name,
                    charClass = charClass,
                    level = level,
                    armorClass = ac,
                    maxHp = maxHp,
                )
                showEditHeroDialog = false
            },
        )
    }

    if (showShortRestDialog && hero != null) {
        val shortRestCount = powers.count { !it.isPassive() && it.recharge() == RechargeType.SHORT_REST }
        ShortRestDialog(
            shortRestPowerCount = shortRestCount,
            hasPactSlots = hero.pactSlotsMax > 0,
            onDismiss = { showShortRestDialog = false },
            onConfirm = { heal ->
                viewModel.performShortRest(hero, heal)
                showShortRestDialog = false
            },
        )
    }

    if (showLongRestDialog && hero != null) {
        LongRestDialog(
            characterName = hero.name,
            exhaustionLevel = hero.safeExhaustionLevel(),
            onDismiss = { showLongRestDialog = false },
            onConfirm = {
                viewModel.performLongRest(hero)
                showLongRestDialog = false
            },
        )
    }
}
