
package com.vishingshield.ai.navigation

import android.content.Context
import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch

import com.vishingshield.ai.AppLocale
import com.vishingshield.ai.R
import com.vishingshield.ai.call.callBlockingRequestIntent
import com.vishingshield.ai.call.isCallBlockingEnabled
import com.vishingshield.ai.data.AnalysisHistoryStore
import com.vishingshield.ai.data.AnalysisRecord
import com.vishingshield.ai.data.NumberReportStore
import com.vishingshield.ai.model.CallRecord
import com.vishingshield.ai.model.ProtectionState
import com.vishingshield.ai.model.protectionState
import com.vishingshield.ai.model.stats
import com.vishingshield.ai.ui.MainViewModel
import com.vishingshield.ai.ui.MainViewModelFactory
import com.vishingshield.ai.ui.components.BottomNavBar
import com.vishingshield.ai.ui.screens.about.AboutScreen
import com.vishingshield.ai.ui.screens.blocked.BlockedNumbersScreen
import com.vishingshield.ai.ui.screens.callprotection.CallProtectionScreen
import com.vishingshield.ai.ui.screens.calls.CallsScreen
import com.vishingshield.ai.ui.screens.details.CallDetailsScreen
import com.vishingshield.ai.ui.screens.help.HelpSupportScreen
import com.vishingshield.ai.ui.screens.home.HomeScreen
import com.vishingshield.ai.ui.screens.messages.MessagesScreen
import com.vishingshield.ai.ui.screens.permissions.PermissionsScreen
import com.vishingshield.ai.ui.screens.privacy.PrivacyScreen
import com.vishingshield.ai.ui.screens.profile.EditProfileScreen
import com.vishingshield.ai.ui.screens.profile.ProfileScreen
import com.vishingshield.ai.ui.screens.recording.AnalyzingScreen
import com.vishingshield.ai.ui.screens.recording.HistoryScreen
import com.vishingshield.ai.ui.screens.recording.RecordingFile
import com.vishingshield.ai.ui.screens.recording.ResultScreen
import com.vishingshield.ai.ui.screens.recording.UploadRecordingScreen
import com.vishingshield.ai.ui.screens.settings.SettingsPage
import com.vishingshield.ai.ui.screens.settings.SettingsScreen
import com.vishingshield.ai.ui.screens.settings.legal.PrivacyPolicyScreen
import com.vishingshield.ai.ui.screens.settings.legal.TermsOfUseScreen
import com.vishingshield.ai.ui.screens.settings.notifications.NotificationsScreen
import com.vishingshield.ai.ui.screens.settings.numbers.MyNumbersScreen
import com.vishingshield.ai.ui.screens.settings.preferences.LanguageScreen
import com.vishingshield.ai.ui.screens.settings.preferences.ThemeScreen
import com.vishingshield.ai.ui.screens.settings.support.ContactUsScreen
import com.vishingshield.ai.ui.screens.settings.support.FAQScreen
import com.vishingshield.ai.ui.screens.settings.support.HowToUseScreen
import com.vishingshield.ai.ui.screens.settings.support.ReportIssueScreen
import com.vishingshield.ai.ui.screens.settings.support.ReportSentScreen
import com.vishingshield.ai.ui.screens.signup.PhoneSetup2Screen
import com.vishingshield.ai.ui.screens.signup.PhoneVerificationScreen
import com.vishingshield.ai.ui.theme.LocalAppColors

// التابات بنفس ترتيب BottomNavBar
private val Tabs = listOf(
    "tab_home",
    "tab_calls",
    "tab_messages",
    "tab_settings"
)

/*
 * كل الصفحات اللي بعد تسجيل الدخول. ليها NavHost لوحدها،
 * والشريط السفلي بيظهر في التابات الأربعة بس.
 */
@Composable
fun MainShell(onLogOut: () -> Unit) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val nav = rememberNavController()

    val viewModel: MainViewModel =
        viewModel(factory = MainViewModelFactory(context))

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val historyStore = remember { AnalysisHistoryStore(context) }
    val history by historyStore.records.collectAsStateWithLifecycle(
        emptyList<AnalysisRecord>()
    )

    val reportStore = remember { NumberReportStore(context) }
    val reported by reportStore.reported.collectAsStateWithLifecycle(
        emptySet<String>()
    )

    // التسجيل المختار، والتحليل المفتوح دلوقتي
    var recordingUri by rememberSaveable {
        androidx.compose.runtime.mutableStateOf<String?>(null)
    }

    var recordId by rememberSaveable {
        androidx.compose.runtime.mutableStateOf<String?>(null)
    }

    // بنعيد فحص الصلاحيات لما المستخدم يرجع للتطبيق
    var refresh by remember { mutableIntStateOf(0) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        refresh++
    }

    val hasCallLog = remember(refresh) {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CALL_LOG
        ) == PackageManager.PERMISSION_GRANTED
    }

    val blockingEnabled = remember(refresh) {
        context.isCallBlockingEnabled()
    }

    val protection = protectionState(state.isProtected, hasCallLog)

    val roleLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        refresh++
    }

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.setProfilePhoto(uri.toString())
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.photoFailed.collect {
            Toast.makeText(
                context,
                R.string.profile_photo_error,
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun pickPhoto() = photoPicker.launch(
        PickVisualMediaRequest(
            ActivityResultContracts.PickVisualMedia.ImageOnly
        )
    )

    fun open(route: String) =
        nav.navigate(route) {
            launchSingleTop = true
        }

    // لو الزرار اتداس مرتين بسرعة مانشيلش آخر صفحة ونسيب شاشة فاضية
    fun back() {
        if (nav.previousBackStackEntry != null) {
            nav.popBackStack()
        }
    }

    fun openTab(route: String) =
        nav.navigate(route) {
            popUpTo(nav.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }

    fun openCall(call: CallRecord) =
        open("call/${Uri.encode(call.number)}/${call.timestamp}")

    fun openPage(page: SettingsPage) =
        open("page_${page.name}")

    val currentRoute =
        nav.currentBackStackEntryAsState().value?.destination?.route

    val tabIndex = Tabs.indexOf(currentRoute)

    Column(
        Modifier
            .fillMaxSize()
            .background(LocalAppColors.current.background)
    ) {

        Box(Modifier.weight(1f)) {

            NavHost(
                navController = nav,
                startDestination = Tabs[0]
            ) {

                // ---------- التابات ----------

                composable(Tabs[0]) {
                    HomeScreen(
                        calls = state.calls,
                        isProtected = state.isProtected,
                        isChecking = protection == ProtectionState.On &&
                                state.detection.checksNumbers,
                        needsPermission = protection ==
                                ProtectionState.NeedsPermission,
                        analysisCount = history.size,
                        onViewAll = { openTab(Tabs[1]) },
                        onProfileClick = { open("profile") },
                        onProtectionClick = {
                            when (protection) {
                                ProtectionState.On ->
                                    viewModel.setProtection(false)

                                ProtectionState.NeedsPermission ->
                                    openPage(SettingsPage.Permissions)

                                ProtectionState.Off -> {
                                    viewModel.setProtection(true)
                                    if (!hasCallLog) {
                                        openPage(SettingsPage.Permissions)
                                    }
                                }
                            }
                        },
                        onCallClick = { openCall(it) },
                        onAnalyzeRecording = {
                            recordingUri = null
                            open("upload")
                        },
                        onAnalysisHistory = {
                            open("history")
                        }
                    )
                }

                composable(Tabs[1]) {
                    CallsScreen(
                        calls = state.calls,
                        onCallClick = { openCall(it) },
                        onProfileClick = { open("profile") }
                    )
                }

                composable(Tabs[2]) {
                    MessagesScreen(
                        messages = state.messages,
                        onProfileClick = { open("profile") }
                    )
                }

                composable(Tabs[3]) {
                    SettingsScreen(
                        isCallProtectionOn = protection == ProtectionState.On,
                        profile = state.profile,
                        onOpenPage = { openPage(it) },
                        onProfileClick = { open("profile") },
                        onLogOut = onLogOut
                    )
                }

                // ---------- البروفايل والمكالمة ----------

                composable("profile") {
                    ProfileScreen(
                        profile = state.profile,
                        stats = state.calls.stats(),
                        analysisScores = history.map { it.score },
                        isProtected = protection == ProtectionState.On,
                        onBack = { back() },
                        onEdit = { open("edit_profile") },
                        onChangePhoto = { pickPhoto() },
                        onLogOut = onLogOut
                    )
                }

                composable("edit_profile") {
                    EditProfileScreen(
                        profile = state.profile,
                        onBack = { back() },
                        onSave = {
                            viewModel.updateProfile(it)
                            back()
                        },
                        onChangePhoto = { pickPhoto() },
                        onRemovePhoto = {
                            viewModel.setProfilePhoto(null)
                        }
                    )
                }

                composable("call/{number}/{timestamp}") { entry ->

                    val number = entry.arguments?.getString("number")
                    val time = entry.arguments
                        ?.getString("timestamp")
                        ?.toLongOrNull()

                    val call = state.calls.find {
                        it.number == number && it.timestamp == time
                    }

                    if (call != null) {
                        CallDetailsScreen(
                            call = call,
                            onBack = { back() },
                            onBlockToggle = {
                                viewModel.setCallBlocked(
                                    call.number,
                                    !call.isBlocked
                                )
                            },
                            isReported = call.number in reported,
                            onReport = {
                                scope.launch {
                                    reportStore.report(call.number)
                                }
                            }
                        )
                    }
                }

                // ---------- تحليل التسجيلات ----------

                composable("upload") {
                    UploadRecordingScreen(
                        uri = recordingUri,
                        onUriChange = { recordingUri = it },
                        onBack = { back() },
                        onHistory = { open("history") },
                        onStart = {
                            recordId = null
                            open("analyzing")
                        }
                    )
                }

                composable("analyzing") {
                    val uri = recordingUri ?: return@composable

                    AnalyzingScreen(
                        uri = uri,
                        onBack = { back() },
                        onViewResult = {
                            if (recordId != null) {
                                nav.navigate("result") {
                                    popUpTo("analyzing") {
                                        inclusive = true
                                    }
                                }
                            }
                        },
                        onFinished = { file, response ->

                            val record = AnalysisRecord(
                                uri = uri,
                                name = file.name,
                                durationMs = file.durationMs,
                                sizeBytes = file.sizeBytes,
                                score = response.score,
                                patterns = response.transcript.count {
                                    it.type != null
                                },
                                response = response
                            )

                            recordId = record.id

                            scope.launch {
                                historyStore.add(record)
                            }
                        }
                    )
                }

                composable("result") {
                    val record = history.find {
                        it.id == recordId
                    }

                    if (record != null) {
                        ResultScreen(
                            uri = record.uri,
                            response = record.response,
                            savedFile = RecordingFile(
                                record.name,
                                record.sizeBytes,
                                record.durationMs
                            ),
                            onBack = { back() },
                            onDone = {
                                nav.popBackStack(
                                    Tabs[0],
                                    inclusive = false
                                )
                            },
                            onAnalyzeAnother = {
                                recordingUri = null
                                nav.navigate("upload") {
                                    popUpTo(Tabs[0])
                                }
                            }
                        )
                    }
                }

                composable("history") {
                    HistoryScreen(
                        records = history,
                        onBack = { back() },
                        onOpen = {
                            recordId = it.id
                            open("result")
                        },
                        onDelete = {
                            scope.launch {
                                historyStore.delete(it.id)
                            }
                        },
                        onAnalyze = {
                            recordingUri = null
                            open("upload")
                        }
                    )
                }

                // ---------- صفحات Settings ----------

                composable("page_${SettingsPage.CallProtection.name}") {
                    CallProtectionScreen(
                        state = protection,
                        detection = state.detection,
                        onBack = { back() },
                        onTurnOn = {
                            viewModel.setProtection(true)
                            if (!hasCallLog) {
                                openPage(SettingsPage.Permissions)
                            }
                        },
                        onTurnOff = {
                            viewModel.setProtection(false)
                        },
                        onDetectionChange = {
                            viewModel.updateDetection(it)
                        }
                    )
                }

                composable("page_${SettingsPage.BlockedNumbers.name}") {
                    BlockedNumbersScreen(
                        calls = state.calls,
                        blockedNumbers = state.blockedNumbers,
                        blockingEnabled = blockingEnabled,
                        onEnableBlocking = {
                            context.callBlockingRequestIntent()?.let {
                                roleLauncher.launch(it)
                            }
                        },
                        onBack = { back() },
                        onBlock = {
                            viewModel.setCallBlocked(it, true)
                        },
                        onUnblock = {
                            viewModel.setCallBlocked(it, false)
                        }
                    )
                }

                composable("page_${SettingsPage.Permissions.name}") {
                    PermissionsScreen(
                        onBack = { back() }
                    )
                }

                composable("page_${SettingsPage.Privacy.name}") {
                    PrivacyScreen(
                        onBack = { back() },
                        onOpenPage = { openPage(it) },
                        onPrivacyPolicyClick = {
                            open("privacy_policy")
                        },
                        onDeleteData = {
                            viewModel.deleteAllData()
                            scope.launch {
                                historyStore.clear()
                            }
                        }
                    )
                }

                composable("page_${SettingsPage.About.name}") {
                    AboutScreen(
                        onBack = { back() },
                        onPrivacyClick = {
                            open("privacy_policy")
                        },
                        onTermsClick = {
                            open("terms")
                        },
                        onContactClick = {
                            open("contact")
                        }
                    )
                }

                composable("page_${SettingsPage.Help.name}") {
                    HelpSupportScreen(
                        onBack = { back() },
                        onFaq = { open("faq") },
                        onHowTo = { open("how_to") },
                        onReport = { open("report") }
                    )
                }

                composable("page_${SettingsPage.MyNumbers.name}") {
                    MyNumbersScreen(
                        onBackClick = { back() },
                        onAddNumberClick = {
                            open("add_number")
                        },
                        onVerifyClick = { phoneNumber ->
                            open(
                                "verify_number/${Uri.encode(phoneNumber)}"
                            )
                        }
                    )
                }

                composable("add_number") {
                    PhoneSetup2Screen(
                        onAddNumberClick = { phone, _ ->
                            open(
                                "verify_number/${Uri.encode("+20$phone")}"
                            )
                        },
                        onSkipClick = { back() }
                    )
                }

                composable("verify_number/{phone}") { entry ->
                    PhoneVerificationScreen(
                        phoneNumber = entry.arguments
                            ?.getString("phone")
                            .orEmpty(),
                        onVerifyClick = {
                            nav.popBackStack(
                                "page_${SettingsPage.MyNumbers.name}",
                                inclusive = false
                            )
                        }
                    )
                }

                composable("page_${SettingsPage.Notifications.name}") {
                    NotificationsScreen(
                        onBackClick = { back() }
                    )
                }

                // ---------- Language ----------

                composable("page_${SettingsPage.Language.name}") {
                    LanguageScreen(
                        onBackClick = { back() },
                        onApplyClick = { selectedLanguage ->

                            AppLocale.saveLanguage(
                                context,
                                selectedLanguage
                            )

                            (context as? Activity)?.recreate()
                        }
                    )
                }

                composable("page_${SettingsPage.Theme.name}") {
                    ThemeScreen(
                        onBackClick = { back() },
                        onApplyClick = { selectedTheme ->

                            context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
                                .edit()
                                .putString("app_theme", selectedTheme)
                                .apply()

                            (context as? Activity)?.recreate()
                        }
                    )
                }

                // ---------- الصفحات القانونية ----------

                composable("privacy_policy") {
                    PrivacyPolicyScreen(
                        onBackClick = { back() },
                        onContactSupportClick = {
                            open("contact")
                        }
                    )
                }

                composable("terms") {
                    TermsOfUseScreen(
                        onBackClick = { back() }
                    )
                }

                // ---------- المساعدة ----------

                composable("faq") {
                    FAQScreen(
                        onBackClick = { back() },
                        onContactUsClick = {
                            open("contact")
                        }
                    )
                }

                composable("how_to") {
                    HowToUseScreen(
                        onBackClick = { back() }
                    )
                }

                composable("contact") {
                    ContactUsScreen(
                        onBackClick = { back() },
                        onReportIssueClick = {
                            open("report")
                        }
                    )
                }

                composable("report") {
                    ReportIssueScreen(
                        onBackClick = { back() },
                        onSubmitClick = {
                            nav.navigate("report_sent") {
                                popUpTo("report") {
                                    inclusive = true
                                }
                            }
                        }
                    )
                }

                composable("report_sent") {
                    ReportSentScreen(
                        onDoneClick = { back() }
                    )
                }
            }
        }

        if (tabIndex >= 0) {
            BottomNavBar(
                selectedIndex = tabIndex,
                onTabSelected = {
                    openTab(Tabs[it])
                }
            )
        }
    }
}
