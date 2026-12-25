package studio.cluvex.aether.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import studio.cluvex.aether.R
import studio.cluvex.aether.core.IpEndpoint
import studio.cluvex.aether.model.ConnectionPreset
import studio.cluvex.aether.model.ConnectionProfile
import studio.cluvex.aether.model.ConnectionState
import studio.cluvex.aether.model.Protocol
import studio.cluvex.aether.model.TransportBackend
import studio.cluvex.aether.model.isBusy
import studio.cluvex.aether.model.isConnected
import studio.cluvex.aether.ui.components.PresetSelector
import studio.cluvex.aether.ui.settings.SettingsHost
import studio.cluvex.aether.ui.settings.SettingsRoute
import kotlinx.coroutines.delay

private val Page = Color(0xFF080D18)
private val SurfaceOne = Color(0xFF111A2A)
private val SurfaceTwo = Color(0xFF162238)
private val Blue = Color(0xFF438BFF)
private val BlueSoft = Color(0xFF182F52)
private val White = Color(0xFFF4F7FC)
private val Muted = Color(0xFF8F9DB2)
private val Hairline = Color(0xFF24334B)
private val Error = Color(0xFFFF647C)

private enum class ZoomTab { HOME, SERVERS, SETTINGS }

@Composable
fun HomeScreen(
    state: ConnectionState,
    profile: ConnectionProfile,
    connectedSince: Long?,
    ipInfo: IpEndpoint?,
    ipLoading: Boolean,
    onProfileChange: (ConnectionProfile) -> Unit,
    onToggleConnection: () -> Unit,
    presets: List<ConnectionPreset> = emptyList(),
    activePresetId: String? = null,
    onSelectPreset: (String) -> Unit = {},
    onSavePresetAs: (String) -> Unit = {},
    onDeletePreset: (String) -> Unit = {},
    onRenamePreset: (String, String) -> Unit = { _, _ -> },
    onImportPresets: () -> Unit = {},
    onExportPresets: () -> Unit = {},
    presetBusy: Boolean = false,
    modifier: Modifier = Modifier,
) {
    var tabName by rememberSaveable { mutableStateOf(ZoomTab.HOME.name) }
    var settingsRouteName by rememberSaveable { mutableStateOf(SettingsRoute.HOME.name) }
    val tab = runCatching { ZoomTab.valueOf(tabName) }.getOrDefault(ZoomTab.HOME)
    val settingsRoute = runCatching { SettingsRoute.valueOf(settingsRouteName) }
        .getOrDefault(SettingsRoute.HOME)

    fun openSettings(route: SettingsRoute = SettingsRoute.HOME) {
        settingsRouteName = route.name
        tabName = ZoomTab.SETTINGS.name
    }

    Box(modifier.fillMaxSize().background(Page)) {
        when (tab) {
            ZoomTab.HOME -> HomePage(
                state = state,
                profile = profile,
                connectedSince = connectedSince,
                ipInfo = ipInfo,
                ipLoading = ipLoading,
                onToggleConnection = onToggleConnection,
                onOpenSettings = { openSettings(SettingsRoute.CONNECTION) },
                presets = presets,
                activePresetId = activePresetId,
                onSelectPreset = onSelectPreset,
                onSavePresetAs = onSavePresetAs,
                onDeletePreset = onDeletePreset,
                onRenamePreset = onRenamePreset,
                onImportPresets = onImportPresets,
                onExportPresets = onExportPresets,
                presetBusy = presetBusy,
            )
            ZoomTab.SERVERS -> ServersPage(
                state = state,
                profile = profile,
                onProfileChange = onProfileChange,
                onOpenCustomConfigs = { openSettings(SettingsRoute.CUSTOM_CONFIGS) },
                onOpenConnectionSettings = { openSettings(SettingsRoute.CONNECTION) },
            )
            ZoomTab.SETTINGS -> SettingsHost(
                start = settingsRoute,
                state = state,
                profile = profile,
                onProfileChange = onProfileChange,
                onClose = { tabName = ZoomTab.HOME.name },
                modifier = Modifier.fillMaxSize().padding(bottom = 88.dp),
            )
        }

        FloatingTabBar(
            selected = tab,
            onSelect = {
                if (it == ZoomTab.SETTINGS) settingsRouteName = SettingsRoute.HOME.name
                tabName = it.name
            },
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Composable
private fun HomePage(
    state: ConnectionState,
    profile: ConnectionProfile,
    connectedSince: Long?,
    ipInfo: IpEndpoint?,
    ipLoading: Boolean,
    onToggleConnection: () -> Unit,
    onOpenSettings: () -> Unit,
    presets: List<ConnectionPreset>,
    activePresetId: String?,
    onSelectPreset: (String) -> Unit,
    onSavePresetAs: (String) -> Unit,
    onDeletePreset: (String) -> Unit,
    onRenamePreset: (String, String) -> Unit,
    onImportPresets: () -> Unit,
    onExportPresets: () -> Unit,
    presetBusy: Boolean,
) {
    val connected = state.isConnected
    val busy = state.isBusy
    var clockNow by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(connectedSince) {
        if (connectedSince == null) return@LaunchedEffect
        while (true) {
            clockNow = System.currentTimeMillis()
            delay(1_000L)
        }
    }
    val errorMessage = (state as? ConnectionState.Error)?.message
    val stateTitle = when {
        connected -> stringResource(R.string.zoomjo_connected)
        busy -> stringResource(R.string.zoomjo_connecting)
        errorMessage != null -> stringResource(R.string.zoomjo_error)
        else -> stringResource(R.string.zoomjo_not_connected)
    }
    val stateDescription = when {
        connected -> stringResource(R.string.zoomjo_connected_description)
        busy -> stringResource(R.string.zoomjo_connecting_description)
        errorMessage != null -> errorMessage
        else -> stringResource(R.string.zoomjo_idle_description)
    }
    val toggleContentDescription = stringResource(
        when {
            connected -> R.string.a11y_disconnect
            busy -> R.string.a11y_cancel_connecting
            else -> R.string.a11y_connect
        },
    )

    Column(
        modifier = Modifier.fillMaxSize().statusBarsPadding().padding(bottom = 88.dp)
            .verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(38.dp).clip(RoundedCornerShape(13.dp)).background(Blue),
                contentAlignment = Alignment.Center,
            ) {
                Text("Z", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                Text("ZoomJo", color = White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Text("VPN", color = Muted, fontSize = 10.sp, letterSpacing = 2.2.sp)
            }
            IconButton(onClick = onOpenSettings) {
                Icon(Icons.Rounded.Settings, contentDescription = stringResource(R.string.advanced_open), tint = Muted)
            }
        }

        Spacer(Modifier.height(46.dp))
        Box(
            modifier = Modifier.size(158.dp).clip(CircleShape)
                .background(if (connected) BlueSoft else SurfaceOne)
                .border(1.dp, if (connected) Blue.copy(alpha = 0.65f) else Hairline, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier.size(118.dp).clip(CircleShape)
                    .background(if (connected) Blue.copy(alpha = 0.13f) else Page)
                    .border(1.dp, if (connected) Blue.copy(alpha = 0.36f) else Hairline, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (connected) Icons.Rounded.Check else Icons.Rounded.Security,
                    contentDescription = null,
                    tint = if (connected) Blue else Color(0xFFB5C4DA),
                    modifier = Modifier.size(54.dp),
                )
            }
        }

        Spacer(Modifier.height(24.dp))
        Text(stateTitle, color = White, fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(7.dp))
        Text(
            stateDescription,
            color = if (errorMessage != null) Error else Muted,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            lineHeight = 19.sp,
        )

        Spacer(Modifier.height(29.dp))
        Button(
            onClick = onToggleConnection,
            modifier = Modifier.fillMaxWidth().height(58.dp).semantics {
                contentDescription = toggleContentDescription
            },
            shape = RoundedCornerShape(30.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (connected) SurfaceTwo else Blue,
                contentColor = White,
                disabledContainerColor = SurfaceTwo,
                disabledContentColor = Muted,
            ),
            contentPadding = PaddingValues(horizontal = 24.dp),
        ) {
            Icon(Icons.Rounded.PowerSettingsNew, contentDescription = null, modifier = Modifier.size(19.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                text = when {
                    connected -> stringResource(R.string.zoomjo_disconnect)
                    busy -> stringResource(R.string.zoomjo_cancel)
                    else -> stringResource(R.string.zoomjo_connect)
                },
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }

        Spacer(Modifier.height(26.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = SurfaceOne,
            border = BorderStroke(1.dp, Hairline.copy(alpha = 0.65f)),
        ) {
            Column(Modifier.padding(17.dp)) {
                Text(stringResource(R.string.zoomjo_active_method), color = Muted, fontSize = 11.sp)
                Spacer(Modifier.height(7.dp))
                Text(backendLabel(profile.backend), color = White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(11.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.zoomjo_protocol), color = Muted, fontSize = 12.sp)
                    Spacer(Modifier.weight(1f))
                    Text(protocolLabel(profile.protocol), color = White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.zoomjo_exit_region), color = Muted, fontSize = 12.sp)
                    Spacer(Modifier.weight(1f))
                    val exitRegionLabel = if (profile.exitRegion.isBlank()) {
                        stringResource(R.string.zoomjo_automatic)
                    } else {
                        profile.exitRegion
                    }
                    Text(exitRegionLabel, color = White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }
        }

        if (connected) {
            Spacer(Modifier.height(12.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = SurfaceOne,
                border = BorderStroke(1.dp, Hairline.copy(alpha = 0.55f)),
            ) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 13.dp)) {
                    if (connectedSince != null) {
                        Text(
                            stringResource(R.string.connected_for, formatElapsed(clockNow - connectedSince)),
                            color = Muted,
                            fontSize = 11.sp,
                        )
                        Spacer(Modifier.height(6.dp))
                    }
                    Text(stringResource(R.string.ip_server_label), color = Muted, fontSize = 11.sp)
                    val ipLine = when {
                        ipInfo != null -> listOfNotNull(ipInfo.ip, ipInfo.countryCode?.takeIf { it.isNotBlank() }).joinToString(" · ")
                        ipLoading -> stringResource(R.string.ip_checking)
                        else -> stringResource(R.string.ip_unavailable)
                    }
                    Text(ipLine, color = White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
        }

        Spacer(Modifier.height(17.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.zoomjo_profiles), color = White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Text(stringResource(R.string.zoomjo_profiles_caption), color = Muted, fontSize = 11.sp)
            }
            PresetSelector(
                presets = presets,
                activeId = activePresetId,
                locked = state.isBusy || state.isConnected || presetBusy,
                onSelect = onSelectPreset,
                onSaveAsNew = onSavePresetAs,
                onDelete = onDeletePreset,
                onImport = onImportPresets,
                onExport = onExportPresets,
                onRename = onRenamePreset,
            )
        }
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun ServersPage(
    state: ConnectionState,
    profile: ConnectionProfile,
    onProfileChange: (ConnectionProfile) -> Unit,
    onOpenCustomConfigs: () -> Unit,
    onOpenConnectionSettings: () -> Unit,
) {
    val editable = !state.isBusy && !state.isConnected
    Column(
        modifier = Modifier.fillMaxSize().statusBarsPadding().padding(bottom = 88.dp)
            .verticalScroll(rememberScrollState()).padding(horizontal = 22.dp),
    ) {
        Spacer(Modifier.height(20.dp))
        Text(stringResource(R.string.zoomjo_servers), color = White, fontSize = 27.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(6.dp))
        Text(stringResource(R.string.zoomjo_modes_caption), color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
        Spacer(Modifier.height(22.dp))

        TransportBackend.values().forEach { backend ->
            val selected = backend == profile.backend
            Surface(
                modifier = Modifier.fillMaxWidth().padding(bottom = 9.dp)
                    .clickable(enabled = editable) {
                        onProfileChange(profile.copy(backend = backend))
                    },
                shape = RoundedCornerShape(18.dp),
                color = if (selected) BlueSoft else SurfaceOne,
                border = BorderStroke(1.dp, if (selected) Blue.copy(alpha = 0.55f) else Hairline.copy(alpha = 0.55f)),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(backendLabel(backend), color = White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Text(
                            if (selected) stringResource(R.string.zoomjo_selected) else stringResource(R.string.zoomjo_connection_method),
                            color = Muted,
                            fontSize = 11.sp,
                        )
                    }
                    if (selected) {
                        Icon(Icons.Rounded.Check, contentDescription = stringResource(R.string.zoomjo_selected), tint = Blue)
                    }
                }
            }
        }

        if (!editable) {
            Text(stringResource(R.string.zoomjo_disconnect_to_change), color = Muted, fontSize = 11.sp,
                modifier = Modifier.padding(vertical = 5.dp))
        }

        Spacer(Modifier.height(16.dp))
        Surface(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenCustomConfigs),
            shape = RoundedCornerShape(18.dp),
            color = SurfaceOne,
            border = BorderStroke(1.dp, Hairline),
        ) {
            Row(Modifier.padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Dns, contentDescription = null, tint = Blue)
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.zoomjo_custom_configs), color = White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Text(stringResource(R.string.zoomjo_custom_configs_caption), color = Muted, fontSize = 11.sp)
                }
            }
        }
        Spacer(Modifier.height(9.dp))
        Surface(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenConnectionSettings),
            shape = RoundedCornerShape(18.dp),
            color = SurfaceOne,
            border = BorderStroke(1.dp, Hairline),
        ) {
            Row(Modifier.padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Tune, contentDescription = null, tint = Blue)
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.zoomjo_advanced_connection), color = White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Text(stringResource(R.string.zoomjo_advanced_connection_caption), color = Muted, fontSize = 11.sp)
                }
            }
        }
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun FloatingTabBar(selected: ZoomTab, onSelect: (ZoomTab) -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.navigationBarsPadding().padding(bottom = 9.dp)
            .width(190.dp).height(58.dp),
        shape = RoundedCornerShape(50),
        color = Color(0xFF121C2D),
        border = BorderStroke(1.dp, Color(0xFF24334B)),
        shadowElevation = 8.dp,
    ) {
        Row(Modifier.fillMaxSize().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            TabIcon(Modifier.weight(1f), ZoomTab.HOME, selected, onSelect, Icons.Rounded.Home, R.string.zoomjo_home)
            TabIcon(Modifier.weight(1f), ZoomTab.SERVERS, selected, onSelect, Icons.Rounded.Dns, R.string.zoomjo_servers)
            TabIcon(Modifier.weight(1f), ZoomTab.SETTINGS, selected, onSelect, Icons.Rounded.Tune, R.string.zoomjo_settings)
        }
    }
}

@Composable
private fun TabIcon(
    modifier: Modifier,
    tab: ZoomTab,
    selected: ZoomTab,
    onSelect: (ZoomTab) -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: Int,
) {
    Box(
        modifier = modifier.fillMaxHeight().clickable { onSelect(tab) },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier.size(42.dp).clip(CircleShape)
                .background(if (tab == selected) Blue.copy(alpha = 0.14f) else Color.Transparent),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                icon,
                contentDescription = stringResource(description),
                tint = if (tab == selected) Blue else Muted,
                modifier = Modifier.size(23.dp),
            )
        }
    }
}

@Composable
private fun backendLabel(backend: TransportBackend): String = stringResource(
    when (backend) {
        TransportBackend.AETHER -> R.string.zoomjo_mode_aether
        TransportBackend.AETHER_PSIPHON -> R.string.zoomjo_mode_aether_psiphon
        TransportBackend.TOR -> R.string.zoomjo_mode_tor
        TransportBackend.AETHER_TOR -> R.string.zoomjo_mode_aether_tor
        TransportBackend.TOR_PSIPHON -> R.string.zoomjo_mode_tor_psiphon
        TransportBackend.TOR_AETHER -> R.string.zoomjo_mode_tor_aether
        TransportBackend.LANTERN -> R.string.zoomjo_mode_lantern
        TransportBackend.LANTERN_PSIPHON -> R.string.zoomjo_mode_lantern_psiphon
    },
)

@Composable
private fun protocolLabel(protocol: Protocol): String = when (protocol) {
    Protocol.AUTO -> stringResource(R.string.zoomjo_protocol_auto)
    Protocol.MASQUE -> "MASQUE"
    Protocol.WIREGUARD -> "WireGuard"
    Protocol.GOOL -> "GOOL"
    Protocol.MIM -> "MASQUE × 2"
}


private fun formatElapsed(milliseconds: Long): String {
    val totalSeconds = (milliseconds.coerceAtLeast(0L) / 1_000L)
    val hours = totalSeconds / 3_600L
    val minutes = (totalSeconds % 3_600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0) {
        "%d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%02d:%02d".format(minutes, seconds)
    }
}
