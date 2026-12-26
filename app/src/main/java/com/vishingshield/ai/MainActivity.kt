package com.vishingshield.ai

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.vishingshield.ai.model.ProtectionState
import com.vishingshield.ai.model.protectionState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vishingshield.ai.data.NumberReportStore
import com.vishingshield.ai.call.callBlockingRequestIntent
import com.vishingshield.ai.call.isCallBlockingEnabled
import com.vishingshield.ai.ui.screens.blocked.BlockedNumbersScreen
import com.vishingshield.ai.model.CallRecord
import com.vishingshield.ai.model.CallStatus
import com.vishingshield.ai.model.MessageType
import com.vishingshield.ai.model.stats
import com.vishingshield.ai.model.status
import com.vishingshield.ai.ui.MainViewModel
import com.vishingshield.ai.ui.MainViewModelFactory
import com.vishingshield.ai.ui.components.BottomNavBar
import com.vishingshield.ai.ui.screens.calls.CallsScreen
import com.vishingshield.ai.ui.screens.details.CallDetailsScreen
import com.vishingshield.ai.ui.screens.home.HomeScreen
import com.vishingshield.ai.ui.screens.messages.MessagesScreen
import com.vishingshield.ai.ui.screens.profile.EditProfileScreen
import com.vishingshield.ai.ui.screens.profile.ProfileScreen
import com.vishingshield.ai.ui.screens.settings.SettingsScreen
import com.vishingshield.ai.ui.theme.AppColors
import com.vishingshield.ai.ui.theme.VishingShieldTheme
import com.vishingshield.ai.ui.screens.callprotection.CallProtectionScreen
import com.vishingshield.ai.ui.screens.permissions.PermissionsScreen
import com.vishingshield.ai.ui.screens.privacy.PrivacyScreen
import com.vishingshield.ai.ui.screens.settings.SettingsPage
import com.vishingshield.ai.ui.screens.about.AboutScreen
import com.vishingshield.ai.ui.screens.help.HelpSupportScreen
import com.vishingshield.ai.ui.screens.recording.RecordingPage
import com.vishingshield.ai.ui.screens.recording.UploadRecordingScreen
import com.vishingshield.ai.ui.screens.recording.AnalyzingScreen
import com.vishingshield.ai.ui.screens.recording.ResultScreen
import com.vishingshield.ai.ui.screens.recording.HistoryScreen
import com.vishingshield.ai.ui.screens.recording.RecordingFile
import com.vishingshield.ai.data.AnalysisHistoryStore
import com.vishingshield.ai.data.AnalysisRecord
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // غيريها لـ false عشان التطبيق يشتغل Light
        val darkTheme = false

        // أيقونات شريط الحالة والتنقل: فاتحة في الـ Dark وغامقة في الـ Light
        val barStyle = if (darkTheme) {
            SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        } else {
            SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
        }
        enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)

        setContent {
            VishingShieldTheme(darkTheme = darkTheme) {
                MainScreen()
            }
        }
    }
}

// مفتاح بسيط بيحدد المكالمة (لحد ما يبقى لكل مكالمة id حقيقي من الـ Server)
private fun CallRecord.key(): String = "$number|$timestamp"

/*
 ============================================================
 الشاشة الأم: فيها الشريط السفلي مرة واحدة بس، والمحتوى فوقه بيتبدل.
 عشان كده حركة الكبسولة بتشتغل: نفس الـ BottomNavBar عايشة طول الوقت
 والـ selectedIndex بس هو اللي بيتغير.

 0 = Home, 1 = Calls, 2 = Messages, 3 = Settings

 لما تدوسي على مكالمة بتفتح صفحة التفاصيل فوق التابات (من غير الشريط السفلي)،
 وزرار Back أو السهم يرجّعك لنفس المكان.
 ============================================================
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MainScreen(
    viewModel: MainViewModel = viewModel(
        factory = MainViewModelFactory(LocalContext.current.applicationContext)
    )
) {
    // الداتا من الـ ViewModel، والشاشات بتاخدها جاهزة
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // صلاحية Call Log الفعلية. بنقراها تاني كل ما نرجع للتطبيق (من نافذة الطلب أو من الإعدادات)
    val permissionContext = LocalContext.current
    fun readCallLogGranted() = ContextCompat.checkSelfPermission(
        permissionContext, Manifest.permission.READ_CALL_LOG
    ) == PackageManager.PERMISSION_GRANTED
    var hasCallLogPermission by remember { mutableStateOf(readCallLogGranted()) }
    var isBlockingEnabled by remember { mutableStateOf(permissionContext.isCallBlockingEnabled()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        hasCallLogPermission = readCallLogGranted()
        isBlockingEnabled = permissionContext.isCallBlockingEnabled()
    }

    val blockingRoleLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { isBlockingEnabled = permissionContext.isCallBlockingEnabled() }
    val enableBlocking = {
        val intent = permissionContext.callBlockingRequestIntent()
        if (intent != null) blockingRoleLauncher.launch(intent)
        else Toast.makeText(permissionContext, R.string.blocking_unsupported, Toast.LENGTH_LONG).show()
    }

    val protection = protectionState(uiState.isProtected, hasCallLogPermission)
    val isProtectionActive = protection == ProtectionState.On
    val isChecking = isProtectionActive && uiState.detection.checksNumbers

    // rememberSaveable: التاب المختار ما يضيعش لو الشاشة اتلفت
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    // المكالمة المفتوحة في صفحة التفاصيل (null = مفيش). بنخزن المفتاح بس وندور عليها في الداتا،
    // فلو حالتها اتغيرت (اتحظرت مثلاً) الصفحة بتتحدث لوحدها.
    var selectedCallKey by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedCall = uiState.calls.firstOrNull { it.key() == selectedCallKey }

    // صفحة البروفايل (بتفتح من أيقونة الشخص فوق في Home و Calls و Messages)
    var showProfile by rememberSaveable { mutableStateOf(false) }
    var showEditProfile by rememberSaveable { mutableStateOf(false) }

    // صفحة Settings الفرعية المفتوحة (null = مفيش). صفحة واحدة بس في المرة،
    // وصفحة جديدة بتتضاف في SettingsPage وفي when تحت.
    var settingsPage by rememberSaveable { mutableStateOf<SettingsPage?>(null) }

    // الصفحة اللي فتحتنا (مثلاً Privacy بتفتح Permissions): Back بيرجّع لها بدل Settings.
    // null = جينا من Settings نفسها.
    var settingsOrigin by rememberSaveable { mutableStateOf<SettingsPage?>(null) }
    val closeSettingsPage = {
        settingsPage = settingsOrigin
        settingsOrigin = null
    }

    // صفحة تحليل التسجيلات المفتوحة من Home (null = مفيش)
    var recordingPage by rememberSaveable { mutableStateOf<RecordingPage?>(null) }
    var recordingUri by rememberSaveable { mutableStateOf<String?>(null) }
    // الصفحة اللي فتحتنا (History بتتفتح من Home أو من Upload)
    var recordingOrigin by rememberSaveable { mutableStateOf<RecordingPage?>(null) }
    // سجل التحليلات، والتحليل القديم المفتوح منه (null = مفيش)
    val appContext = LocalContext.current.applicationContext
    val historyStore = remember { AnalysisHistoryStore(appContext) }
    val analyses by historyStore.records.collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()
    val reportStore = remember { NumberReportStore(appContext) }
    val reportedNumbers by reportStore.reported.collectAsStateWithLifecycle(initialValue = emptySet())
    var openedAnalysisId by rememberSaveable { mutableStateOf<String?>(null) }
    var latestAnalysisId by rememberSaveable { mutableStateOf<String?>(null) }

    val closeRecordingPage: () -> Unit = {
        when (recordingPage) {
            RecordingPage.Analyzing, RecordingPage.Result -> recordingPage = RecordingPage.Upload
            RecordingPage.History -> {
                recordingPage = recordingOrigin
                recordingOrigin = null
            }
            else -> {
                recordingPage = null
                recordingUri = null
            }
        }
    }

    // اختيار صورة من المعرض (Photo Picker بتاع النظام، مش محتاج صلاحيات)
    // لو الصورة ماتقراتش (الصلاحية اتسحبت مثلاً) نقول للمستخدم بدل ما نتجاهل من غير ما يعرف
    val context = LocalContext.current
    LaunchedEffect(viewModel) {
        viewModel.photoFailed.collect {
            Toast.makeText(context, R.string.profile_photo_error, Toast.LENGTH_LONG).show()
        }
    }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) viewModel.setProfilePhoto(uri.toString())
    }
    val pickPhoto = {
        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    // زرار Back: من أي تاب غير Home يرجّع لـ Home الأول، ولو إحنا في Home يقفل التطبيق عادي
    BackHandler(enabled = selectedTab != 0) { selectedTab = 0 }

    // لو صفحة التفاصيل مفتوحة، Back يقفلها الأول (ده مكتوب بعد اللي فوق عشان ياخد الأولوية)
    BackHandler(enabled = selectedCall != null) { selectedCallKey = null }

    // نفس الكلام للبروفايل
    BackHandler(enabled = showProfile) { showProfile = false }

    // صفحة تعديل البروفايل فوق البروفايل: Back بيقفلها الأول (مكتوبة بعد اللي قبلها عشان ياخد الأولوية)
    BackHandler(enabled = showEditProfile) { showEditProfile = false }

    // Back بيقفل صفحة Settings الفرعية (ويرجّع للصفحة اللي فتحتها لو في)
    BackHandler(enabled = settingsPage != null) { closeSettingsPage() }

    BackHandler(enabled = recordingPage != null) { closeRecordingPage() }
    BackHandler(enabled = openedAnalysisId != null) { openedAnalysisId = null }

    // بيحفظ حالة كل شاشة (فلتر/بحث في Calls مثلاً) لما نروح لتاب تاني ونرجع
    val stateHolder = rememberSaveableStateHolder()

    // بنخفي الشريط لما الكيبورد يفتح عشان ما يطلعش فوقه
    val isKeyboardVisible = WindowInsets.isImeVisible

    Scaffold(
        containerColor = AppColors.Background,
        contentWindowInsets = WindowInsets(0),   // كل شاشة بتتعامل مع الـ insets بتاعتها
        bottomBar = {
            // الشريط مش بيظهر مع الكيبورد ولا في صفحة التفاصيل ولا البروفايل
            AnimatedVisibility(visible = !isKeyboardVisible && selectedCall == null && !showProfile && !showEditProfile && settingsPage == null && recordingPage == null) {
                BottomNavBar(
                    selectedIndex = selectedTab,
                    onTabSelected = { selectedTab = it }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            if (showEditProfile) {
                EditProfileScreen(
                    profile = uiState.profile,
                    onBack = { showEditProfile = false },
                    onSave = {
                        viewModel.updateProfile(it)
                        showEditProfile = false
                    },
                    onChangePhoto = pickPhoto,
                    onRemovePhoto = { viewModel.setProfilePhoto(null) }
                )
            } else if (showProfile) {
                ProfileScreen(
                    profile = uiState.profile,
                    stats = uiState.calls.stats(),
                    analysisScores = analyses.map { it.score },
                    isProtected = isChecking,
                    onBack = { showProfile = false },
                    onEdit = { showEditProfile = true },
                    onChangePhoto = pickPhoto
                )
            } else if (settingsPage != null) {
                when (settingsPage) {
                    SettingsPage.BlockedNumbers -> BlockedNumbersScreen(
                        calls = uiState.calls,
                        blockedNumbers = uiState.blockedNumbers,
                        blockingEnabled = isBlockingEnabled,
                        onEnableBlocking = enableBlocking,
                        onBack = closeSettingsPage,
                        onBlock = {
                            viewModel.setCallBlocked(number = it, blocked = true)
                            if (!isBlockingEnabled) enableBlocking()
                        },
                        onUnblock = { viewModel.setCallBlocked(number = it, blocked = false) }
                    )
                    SettingsPage.CallProtection -> CallProtectionScreen(
                        state = protection,
                        detection = uiState.detection,
                        onBack = closeSettingsPage,
                        onTurnOn = {
                            viewModel.setProtection(true)
                            // من غير الصلاحية الحماية مش هتشتغل، فنودّي المستخدم يسمح بيها
                            if (!hasCallLogPermission) {
                                settingsOrigin = SettingsPage.CallProtection
                                settingsPage = SettingsPage.Permissions
                            }
                        },
                        onTurnOff = { viewModel.setProtection(false) },
                        onDetectionChange = viewModel::updateDetection
                    )
                    SettingsPage.Permissions -> PermissionsScreen(
                        onBack = closeSettingsPage
                    )
                    SettingsPage.Privacy -> PrivacyScreen(
                        onBack = closeSettingsPage,
                        onOpenPage = {
                            settingsOrigin = SettingsPage.Privacy
                            settingsPage = it
                        },
                        onDeleteData = {
                            viewModel.deleteAllData()
                            scope.launch { historyStore.clear() }
                            Toast.makeText(context, R.string.privacy_deleted, Toast.LENGTH_SHORT).show()
                        }
                    )
                    SettingsPage.About -> AboutScreen(onBack = closeSettingsPage)
                    SettingsPage.Help -> HelpSupportScreen(onBack = closeSettingsPage)
                    null -> Unit
                }
            } else if (recordingPage != null) {
                when (val page = recordingPage) {
                    RecordingPage.Upload -> UploadRecordingScreen(
                        uri = recordingUri,
                        onUriChange = { recordingUri = it },
                        onBack = closeRecordingPage,
                        onHistory = {
                            recordingOrigin = RecordingPage.Upload
                            recordingPage = RecordingPage.History
                        },
                        onStart = { recordingPage = RecordingPage.Analyzing }
                    )
                    RecordingPage.Analyzing -> AnalyzingScreen(
                        uri = recordingUri.orEmpty(),
                        onBack = closeRecordingPage,
                        onViewResult = { recordingPage = RecordingPage.Result },
                        onFinished = { file, response ->
                            val id = java.util.UUID.randomUUID().toString()
                            openedAnalysisId = null
                            latestAnalysisId = id
                            scope.launch {
                                historyStore.add(
                                    AnalysisRecord(
                                        id = id,
                                        uri = recordingUri.orEmpty(),
                                        name = file.name,
                                        durationMs = file.durationMs,
                                        sizeBytes = file.sizeBytes,
                                        score = response.score,
                                        patterns = response.findings.size,
                                        response = response
                                    )
                                )
                            }
                        }
                    )
                    RecordingPage.Result -> analyses.firstOrNull { it.id == latestAnalysisId }?.let { latest ->
                        ResultScreen(
                            response = latest.response,
                            uri = recordingUri.orEmpty(),
                            onBack = closeRecordingPage,
                            onDone = {
                                recordingPage = null
                                recordingUri = null
                            },
                            onAnalyzeAnother = {
                                recordingUri = null
                                recordingPage = RecordingPage.Upload
                            }
                        )
                    } ?: Unit
                    RecordingPage.History -> {
                        val opened = analyses.firstOrNull { it.id == openedAnalysisId }
                        if (opened != null) {
                            ResultScreen(
                                uri = opened.uri,
                                response = opened.response,
                                savedFile = RecordingFile(opened.name, opened.sizeBytes, opened.durationMs),
                                onBack = { openedAnalysisId = null },
                                onDone = { openedAnalysisId = null },
                                onAnalyzeAnother = {
                                    openedAnalysisId = null
                                    recordingUri = null
                                    recordingOrigin = null
                                    recordingPage = RecordingPage.Upload
                                }
                            )
                        } else {
                            HistoryScreen(
                                records = analyses,
                                onBack = closeRecordingPage,
                                onOpen = { openedAnalysisId = it.id },
                                onDelete = { scope.launch { historyStore.delete(it.id) } },
                                onAnalyze = {
                                    recordingOrigin = null
                                    recordingPage = RecordingPage.Upload
                                }
                            )
                        }
                    }
                    null -> Unit
                }
            } else if (selectedCall != null) {
                CallDetailsScreen(
                    call = selectedCall,
                    onBack = { selectedCallKey = null },
                    onBlockToggle = {
                        val block = selectedCall.status != CallStatus.Blocked
                        viewModel.setCallBlocked(number = selectedCall.number, blocked = block)
                        if (block && !isBlockingEnabled) enableBlocking()
                    },
                    isReported = selectedCall.number in reportedNumbers,
                    onReport = { scope.launch { reportStore.report(selectedCall.number) } }
                )
            } else {
                // الجديدة بتبدأ تظهر فوراً (من غير delay) والقديمة بتختفي في نفس الوقت،
                // فمفيش لحظة بتبقى فيها الشاشة فاضية.
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        val enter = fadeIn(
                            animationSpec = tween(220, easing = LinearOutSlowInEasing)
                        ) + scaleIn(
                            initialScale = 0.98f,
                            animationSpec = tween(220, easing = LinearOutSlowInEasing)
                        )
                        val exit = fadeOut(animationSpec = tween(120, easing = FastOutLinearInEasing))
                        enter togetherWith exit
                    },
                    label = "tabContent"
                ) { tab ->
                    stateHolder.SaveableStateProvider(tab) {
                        if (uiState.isLoading) {
                            LoadingScreen()
                        } else {
                            when (tab) {
                                0 -> HomeScreen(
                                    calls = uiState.calls,
                                    isProtected = isProtectionActive,
                                    needsPermission = protection == ProtectionState.NeedsPermission,
                                    analysisCount = analyses.size,
                                    isChecking = isChecking,
                                    onViewAll = { selectedTab = 1 },   // View All يفتح Calls
                                    onProfileClick = { showProfile = true },
                                    onProtectionClick = {
                                        // مستني الصلاحية: الاختيار "شغال" أصلاً، فما نعملش toggle (كان هيقفلها)
                                        if (protection != ProtectionState.NeedsPermission) viewModel.toggleProtection()
                                        if (protection != ProtectionState.On && !hasCallLogPermission) {
                                            settingsOrigin = null
                                            settingsPage = SettingsPage.Permissions
                                        }
                                    },
                                    onCallClick = { selectedCallKey = it.key() },
                                    onAnalyzeRecording = { recordingPage = RecordingPage.Upload },
                                    onAnalysisHistory = {
                                        recordingOrigin = null
                                        recordingPage = RecordingPage.History
                                    }
                                )
                                1 -> CallsScreen(
                                    calls = uiState.calls,
                                    onProfileClick = { showProfile = true },
                                    onCallClick = { selectedCallKey = it.key() }
                                )
                                2 -> MessagesScreen(
                                    messages = uiState.messages.filter {
                                        // رسالة "الفحص شغال" متظهرش لو الفحص مقفول
                                        it.type != MessageType.Protection || isChecking
                                    },
                                    onProfileClick = { showProfile = true }
                                )
                                3 -> SettingsScreen(
                                    isCallProtectionOn = isProtectionActive,
                                    onOpenPage = {
                                        settingsOrigin = null
                                        settingsPage = it
                                    },
                                    profile = uiState.profile,
                                    onProfileClick = { showProfile = true }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// بتظهر لحظة لحد ما الداتا توصل
@Composable
private fun LoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = AppColors.Teal)
    }
}