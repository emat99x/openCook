/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.ui.settings

import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material3.RadioButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.food.opencook.R
import com.food.opencook.data.settings.SettingsRepository
import com.food.opencook.ui.onboarding.OnboardingScreen
import com.food.opencook.ui.onboarding.OnboardingStep
import com.food.opencook.ui.onboarding.OnboardingViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

const val CONNECT_ROUTE = "settings_connect"
const val CONNECT_SETUP_ROUTE = "settings_connect_setup/{mode}"

fun connectSetupRoute(step: OnboardingStep) = "settings_connect_setup/${step.name}"

@HiltViewModel
class ForkConnectViewModel @Inject constructor(private val settings: SettingsRepository) : ViewModel() {
    val joined = combine(settings.householdId, settings.householdCode) { id, code ->
        !id.isNullOrBlank() && !code.isNullOrBlank()
    }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    private var urlBefore: String? = null
    private var remembered = false

    fun rememberServer() = viewModelScope.launch {
        if (!remembered) {
            urlBefore = settings.serverUrlOnce()
            remembered = true
        }
    }

    /** Setup left without joining: a server address typed on the way is not kept. */
    fun restoreServer(done: () -> Unit) = viewModelScope.launch {
        if (remembered && !joined.value) settings.setServerUrl(urlBefore.orEmpty())
        done()
    }
}

/** More → Connect to a server, for a phone that is on its own: the choice, with the current one marked. */
@Composable
fun ForkConnectScreen(onBack: () -> Unit, onSetUp: (OnboardingStep) -> Unit) {
    SettingsSubScreen(stringResource(R.string.settings_connect_server), onBack) {
        SettingsIntro(stringResource(R.string.settings_connect_server_hint))
        SettingsRow(
            icon = Icons.Outlined.Smartphone,
            title = stringResource(R.string.onboarding_mode_local_title),
            subtitle = stringResource(R.string.connect_current),
            trailing = { RadioButton(selected = true, onClick = null) },
        )
        SettingsRow(
            icon = Icons.Outlined.Dns,
            title = stringResource(R.string.onboarding_mode_server_title),
            subtitle = stringResource(R.string.onboarding_mode_server_subtitle),
            onClick = { onSetUp(OnboardingStep.SERVER) },
            trailing = { RadioButton(selected = false, onClick = null) },
        )
        SettingsRow(
            icon = Icons.Outlined.Devices,
            title = stringResource(R.string.onboarding_mode_serverless_title),
            subtitle = stringResource(R.string.onboarding_mode_serverless_subtitle),
            onClick = { onSetUp(OnboardingStep.PEERS) },
            trailing = { RadioButton(selected = false, onClick = null) },
        )
    }
}

/** The setup steps of the first start, opened from the settings, with a way back. */
@Composable
fun ForkConnectSetup(step: OnboardingStep, onBack: () -> Unit, onJoined: () -> Unit) {
    val activity = LocalActivity.current as ComponentActivity
    // Activity-wide like on the first start: founding a household must outlive this page.
    val onboarding: OnboardingViewModel = hiltViewModel(viewModelStoreOwner = activity)
    val viewModel: ForkConnectViewModel = hiltViewModel()
    val joined by viewModel.joined.collectAsStateWithLifecycle()
    val leave = { viewModel.restoreServer(onBack); Unit }

    LaunchedEffect(Unit) { viewModel.rememberServer() }
    LaunchedEffect(joined) { if (joined) onJoined() }
    BackHandler(onBack = leave)
    OnboardingScreen(onboarding, start = step, onExit = leave)
}
