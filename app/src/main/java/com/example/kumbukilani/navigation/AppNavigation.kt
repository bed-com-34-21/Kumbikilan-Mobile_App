package com.example.kumbukilani.navigation

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

import com.example.kumbukilani.db.KumbukilaniDatabaseHelper
import com.example.kumbukilani.model.Feedback
import com.example.kumbukilani.model.Paper
import com.example.kumbukilani.model.SampleData
import com.example.kumbukilani.model.User
import com.example.kumbukilani.screens.*
import com.example.kumbukilani.utils.AssetsPaperScanner
import com.example.kumbukilani.utils.CloudPaperRepository
import java.util.Locale

object Routes {

    const val SPLASH = "splash"
    const val WELCOME = "welcome"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val SEARCH = "search"
    const val FILTER = "filter"
    const val SEARCH_RESULTS = "search_results"
    const val PAPER_DETAILS = "paper_details"
    const val PDF_VIEWER = "pdf_viewer"
    const val MY_PAPERS = "my_papers"
    const val PROFILE = "profile"
    const val MANAGE_PAPERS = "manage_papers"
    const val ALL_PAPERS = "all_papers"
    const val HELP_SUPPORT = "help_support"
    const val ADMIN_STUDENTS = "admin_students"
    const val ADMIN_NOTIFICATIONS = "admin_notifications"
    const val STUDENT_NOTIFICATIONS = "student_notifications"
    const val ERROR = "error"
}


@Composable
fun AppNavigation() {

    val context = LocalContext.current
    val navController = rememberNavController()
    val dbHelper = remember {
        try {
            KumbukilaniDatabaseHelper(context)
        } catch (e: Exception) {
            null
        }
    }

    // SharedPreferences for session & data persistence across phone reboots, updates, and shutdowns
    val prefs = remember { context.getSharedPreferences("kumbukilani_prefs", Context.MODE_PRIVATE) }

    val savedIsLoggedIn = remember { prefs.getBoolean("is_logged_in", false) }
    val savedName = remember { prefs.getString("user_name", "Charles Msiska") ?: "Charles Msiska" }
    val savedEmail = remember { prefs.getString("user_email", "charles@gmail.com") ?: "charles@gmail.com" }
    val savedRegNum = remember { prefs.getString("user_reg_num", "REG(08)-BEd-COM-34-21") ?: "REG(08)-BEd-COM-34-21" }
    val savedRole = remember { prefs.getString("user_role", "Student") ?: "Student" }
    val savedIsAdmin = remember { prefs.getBoolean("user_is_admin", false) }
    val savedPhotoStr = remember { prefs.getString("user_photo_uri", null) }

    var currentUser by remember {
        mutableStateOf(
            User(
                name = savedName,
                email = savedEmail,
                studentNumber = savedRegNum,
                role = savedRole,
                isAdmin = savedIsAdmin,
                photoUriString = savedPhotoStr
            )
        )
    }

    var isLoggedIn by remember { mutableStateOf(savedIsLoggedIn) }

    // Persistent storage functions for Registered Users (Uses commit() for synchronous physical disk write)
    fun loadSavedUsers(): List<User> {
        val savedString = prefs.getString("custom_registered_users", "") ?: ""

        val defaultAccounts = listOf(
            User("Charles Msiska", "charles@gmail.com", "REG-001", "Student", false, "1234"),
            User("Admin User", "admin@kumbukilani.mw", "ADMIN-001", "Administrator", true, "admin123"),
            User("Test Student", "student@kumbukilani.mw", "REG-002", "Student", false, "1234")
        )

        val effectiveString = if (savedString.isBlank()) {
            val serializedDefaults = defaultAccounts.joinToString(";;;") { u ->
                "${u.name}|${u.email}|${u.studentNumber}|${u.role}|${u.isAdmin}|${u.password}|${u.photoUriString ?: ""}"
            }
            prefs.edit().putString("custom_registered_users", serializedDefaults).commit()
            serializedDefaults
        } else {
            savedString
        }

        return try {
            effectiveString.split(";;;").filter { it.isNotBlank() }.map { item ->
                val parts = item.split("|")
                val photoStr = parts.getOrNull(6)
                User(
                    name = parts.getOrElse(0) { "User" },
                    email = parts.getOrElse(1) { "email@gmail.com" },
                    studentNumber = parts.getOrElse(2) { "REG-001" },
                    role = parts.getOrElse(3) { "Student" },
                    isAdmin = parts.getOrElse(4) { "false" }.toBoolean(),
                    password = parts.getOrElse(5) { "1234" },
                    photoUriString = if (photoStr.isNullOrBlank()) null else photoStr
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    val loadedUsers = remember { loadSavedUsers() }

    // List of registered accounts in the system (retrieves all historical accounts ever logged in or registered)
    val registeredUsers = remember {
        mutableStateListOf<User>().apply {
            addAll(loadedUsers)
        }
    }

    fun saveUserPermanently(user: User) {
        try { dbHelper?.insertOrUpdateUser(user) } catch (_: Exception) {}
        val currentList = loadSavedUsers().toMutableList()
        val existingIndex = currentList.indexOfFirst {
            it.email.equals(user.email, true) || it.studentNumber.equals(user.studentNumber, true)
        }
        if (existingIndex != -1) {
            currentList[existingIndex] = user
        } else {
            currentList.add(0, user)
        }
        val serialized = currentList.joinToString(";;;") { u ->
            "${u.name}|${u.email}|${u.studentNumber}|${u.role}|${u.isAdmin}|${u.password}|${u.photoUriString ?: ""}"
        }
        prefs.edit().putString("custom_registered_users", serialized).commit()
    }

    fun deleteUserPermanently(user: User) {
        try { dbHelper?.deleteUser(user.email) } catch (_: Exception) {}
        registeredUsers.removeAll {
            it.email.equals(user.email, ignoreCase = true) || it.studentNumber.equals(user.studentNumber, ignoreCase = true)
        }
    }

    // Persistent storage functions for Student Feedback Messages
    fun loadCustomFeedback(): List<Feedback> {
        val savedString = prefs.getString("custom_feedback_data", "") ?: ""
        if (savedString.isBlank()) return emptyList()
        return try {
            savedString.split(";;;").filter { it.isNotBlank() }.map { item ->
                val parts = item.split("|")
                val reply = parts.getOrNull(6)
                val replyTime = parts.getOrNull(7)
                val isRepliedBool = parts.getOrNull(8)?.toBoolean() ?: !reply.isNullOrBlank()
                Feedback(
                    id = parts.getOrNull(0)?.toIntOrNull() ?: 1,
                    studentName = parts.getOrElse(1) { "Student" },
                    studentEmail = parts.getOrElse(2) { "student@gmail.com" },
                    subject = parts.getOrElse(3) { "Feedback Subject" },
                    message = parts.getOrElse(4) { "Feedback Message" },
                    timestamp = parts.getOrElse(5) { "Today" },
                    adminReply = if (reply.isNullOrBlank()) null else reply,
                    replyTimestamp = if (replyTime.isNullOrBlank()) null else replyTime,
                    isReplied = isRepliedBool
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    val loadedFeedback = remember { loadCustomFeedback() }

    val globalFeedbackList = remember {
        mutableStateListOf<Feedback>().apply {
            addAll(loadedFeedback)
        }
    }

    fun saveAllFeedbackPermanently(list: List<Feedback>) {
        val serialized = list.joinToString(";;;") { f ->
            "${f.id}|${f.studentName}|${f.studentEmail}|${f.subject}|${f.message}|${f.timestamp}|${f.adminReply ?: ""}|${f.replyTimestamp ?: ""}|${f.isReplied}"
        }
        prefs.edit().putString("custom_feedback_data", serialized).commit()
    }

    fun saveFeedbackPermanently(fb: Feedback) {
        try { dbHelper?.insertFeedback(fb) } catch (_: Exception) {}
        globalFeedbackList.add(0, fb)
        saveAllFeedbackPermanently(globalFeedbackList)
    }

    fun replyToFeedbackPermanently(fb: Feedback, replyMsg: String) {
        val index = globalFeedbackList.indexOfFirst { it.id == fb.id }
        if (index != -1) {
            val updated = globalFeedbackList[index].copy(
                adminReply = replyMsg,
                replyTimestamp = "Today",
                isReplied = true
            )
            globalFeedbackList[index] = updated
            try { dbHelper?.updateFeedbackReply(fb.id, replyMsg, "Today") } catch (_: Exception) {}
            saveAllFeedbackPermanently(globalFeedbackList)
        }
    }

    // Persistent storage functions for Added Papers
    fun loadDeletedPaperIds(): Set<Int> {
        val saved = prefs.getStringSet("custom_deleted_paper_ids", emptySet()) ?: emptySet()
        return saved.mapNotNull { it.toIntOrNull() }.toSet()
    }

    fun saveDeletedPaperIdPermanently(id: Int) {
        val current = loadDeletedPaperIds().toMutableSet()
        current.add(id)
        prefs.edit().putStringSet("custom_deleted_paper_ids", current.map { it.toString() }.toSet()).commit()
    }

    fun loadCustomPapers(): List<Paper> {
        val savedString = prefs.getString("custom_saved_papers", "") ?: ""
        val deletedIds = loadDeletedPaperIds()
        if (savedString.isBlank()) return emptyList()
        return try {
            savedString.split(";;;").filter { it.isNotBlank() }.map { item ->
                val parts = item.split("|")
                val id = parts.getOrNull(0)?.toIntOrNull() ?: 100
                val uriStr = parts.getOrNull(9)
                Paper(
                    id = id,
                    code = parts.getOrElse(1) { "CODE" },
                    title = parts.getOrElse(2) { "Title" },
                    programme = parts.getOrElse(3) { "BSc" },
                    year = parts.getOrElse(4) { "2024" },
                    type = parts.getOrElse(5) { "Final" },
                    fileName = parts.getOrElse(6) { "Document.pdf" },
                    size = parts.getOrElse(7) { "1.5 MB" },
                    description = parts.getOrElse(8) { "Paper description" },
                    pdfUriString = if (uriStr.isNullOrBlank()) null else uriStr,
                    isDeleted = id in deletedIds
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    val deletedPaperIds = remember { loadDeletedPaperIds() }

    // Global shared papers list across the whole app (Includes custom + bundled SampleData papers)
    val globalPapersList = remember {
        mutableStateListOf<Paper>().apply {
            val custom = loadCustomPapers()
            val deletedIds = loadDeletedPaperIds()

            addAll(custom)

            SampleData.papers.forEach { defaultPaper ->
                if (none { it.id == defaultPaper.id || (it.code.equals(defaultPaper.code, true) && it.fileName.equals(defaultPaper.fileName, true)) }) {
                    add(defaultPaper.copy(isDeleted = defaultPaper.id in deletedIds))
                }
            }
        }
    }

    fun saveAllPapersPermanently(papers: List<Paper>) {
        try { papers.forEach { dbHelper?.insertOrUpdatePaper(it) } } catch (_: Exception) {}
        val serialized = papers.joinToString(";;;") { p ->
            "${p.id}|${p.code}|${p.title}|${p.programme}|${p.year}|${p.type}|${p.fileName}|${p.size}|${p.description}|${p.pdfUriString ?: ""}"
        }
        // commit() guarantees synchronous disk write on physical phone
        prefs.edit().putString("custom_saved_papers", serialized).commit()
    }

    fun saveCustomPaperPermanently(paper: Paper) {
        try { dbHelper?.insertOrUpdatePaper(paper) } catch (_: Exception) {}
        val currentCustom = loadCustomPapers().toMutableList()
        val existingIndex = currentCustom.indexOfFirst {
            it.id == paper.id || (it.code == paper.code && it.fileName == paper.fileName)
        }
        if (existingIndex != -1) {
            currentCustom[existingIndex] = paper
        } else {
            currentCustom.add(0, paper)
        }
        val serialized = currentCustom.joinToString(";;;") { p ->
            "${p.id}|${p.code}|${p.title}|${p.programme}|${p.year}|${p.type}|${p.fileName}|${p.size}|${p.description}|${p.pdfUriString ?: ""}"
        }
        prefs.edit().putString("custom_saved_papers", serialized).commit()
    }

    var selectedPaperId by remember { mutableIntStateOf(1) }
    var searchText by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        AssetsPaperScanner.scanAndImportAssetsPapers(context, globalPapersList, dbHelper) { newlyImportedPaper ->
            saveCustomPaperPermanently(newlyImportedPaper)
            CloudPaperRepository.publishPaperToCloud(context, newlyImportedPaper) { _, _ -> }
        }

        CloudPaperRepository.syncPapersFromCloud(context, prefs, deletedPaperIds) { syncedPapers, _ ->
            if (syncedPapers.isNotEmpty()) {
                syncedPapers.forEach { p ->
                    if (globalPapersList.none { it.id == p.id }) {
                        globalPapersList.add(0, p)
                    }
                }
            }
        }
    }

    fun saveSession(user: User, loggedIn: Boolean) {
        currentUser = user
        isLoggedIn = loggedIn
        prefs.edit().apply {
            putBoolean("is_logged_in", loggedIn)
            putString("user_name", user.name)
            putString("user_email", user.email)
            putString("user_reg_num", user.studentNumber)
            putString("user_role", user.role)
            putBoolean("user_is_admin", user.isAdmin)
            putString("user_photo_uri", user.photoUriString)
        }.commit()
    }

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {

        // ------------------------------------------------
        // 1. SPLASH SCREEN
        // ------------------------------------------------

        composable(Routes.SPLASH) {

            SplashScreen(
                onFinished = {
                    if (isLoggedIn) {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.SPLASH) {
                                inclusive = true
                            }
                        }
                    } else {
                        navController.navigate(Routes.WELCOME) {
                            popUpTo(Routes.SPLASH) {
                                inclusive = true
                            }
                        }
                    }
                }
            )
        }


        // ------------------------------------------------
        // 2. WELCOME SCREEN
        // ------------------------------------------------

        composable(Routes.WELCOME) {

            WelcomeScreen(
                onGetStarted = {
                    navController.navigate(Routes.LOGIN)
                }
            )
        }


        // ------------------------------------------------
        // 3. LOGIN SCREEN
        // ------------------------------------------------

        composable(Routes.LOGIN) {

            LoginScreen(
                onLogin = { loginId, password, rememberMe, onError ->
                    val matchedUser = registeredUsers.firstOrNull { user ->
                        (user.email.equals(loginId, ignoreCase = true) ||
                                user.studentNumber.equals(loginId, ignoreCase = true)) &&
                                user.password == password
                    }

                    if (matchedUser != null) {
                        saveUserPermanently(matchedUser)
                        val isFirst = prefs.getBoolean("first_login_${matchedUser.email}", true)
                        if (isFirst) {
                            prefs.edit().putBoolean("first_login_${matchedUser.email}", false).commit()
                            Toast.makeText(context, "First logged in successfully! Welcome, ${matchedUser.name}.", Toast.LENGTH_LONG).show()
                        } else {
                            Toast.makeText(context, "Logged in successfully!", Toast.LENGTH_SHORT).show()
                        }

                        saveSession(matchedUser, true)
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.LOGIN) {
                                inclusive = true
                            }
                        }
                    } else {
                        onError("Invalid credentials or account not registered. You must register an account first before logging in.")
                    }
                },

                onResetPassword = { resetId, newPassword, onError, onSuccess ->
                    val index = registeredUsers.indexOfFirst { user ->
                        user.email.equals(resetId, ignoreCase = true) ||
                                user.studentNumber.equals(resetId, ignoreCase = true)
                    }
                    if (index != -1) {
                        val updatedUser = registeredUsers[index].copy(password = newPassword)
                        registeredUsers[index] = updatedUser
                        saveUserPermanently(updatedUser)
                        onSuccess()
                    } else {
                        onError("Account not registered. Please register an account first.")
                    }
                },

                onRegister = {
                    navController.navigate(Routes.REGISTER)
                },

                onForgot = {
                    // Handled inside LoginScreen reset dialog
                },

                onBack = {
                    navController.navigate(Routes.WELCOME) {
                        popUpTo(Routes.LOGIN) {
                            inclusive = true
                        }
                    }
                }
            )
        }


        // ------------------------------------------------
        // 4. REGISTER SCREEN
        // ------------------------------------------------

        composable(Routes.REGISTER) {

            RegisterScreen(
                onRegister = { fullName, email, password, userType, photoUriStr ->
                    val cleanEmail = email.trim().lowercase()

                    // Check if email is already registered or in historical/deleted accounts memory
                    val historicalEmails = prefs.getStringSet("historical_registered_emails", emptySet()) ?: emptySet()
                    val isAlreadyRegistered = registeredUsers.any { it.email.equals(cleanEmail, ignoreCase = true) }
                    val isHistoricalOrDeleted = historicalEmails.any { it.equals(cleanEmail, ignoreCase = true) }

                    if (isAlreadyRegistered) {
                        Toast.makeText(context, "An account with email '$cleanEmail' is already registered. Please log in.", Toast.LENGTH_LONG).show()
                        navController.navigate(Routes.LOGIN)
                        return@RegisterScreen
                    }

                    if (isHistoricalOrDeleted) {
                        Toast.makeText(context, "Email '$cleanEmail' was previously registered/deleted. System remembered this account.", Toast.LENGTH_LONG).show()
                        navController.navigate(Routes.LOGIN)
                        return@RegisterScreen
                    }

                    var finalRole = userType
                    var isAdminUser = finalRole == "Administrator"

                    // Security check: Only one master administrator account permitted (admin@kumbukilani.mw)
                    if (isAdminUser && !cleanEmail.equals("admin@kumbukilani.mw", ignoreCase = true)) {
                        finalRole = "Student"
                        isAdminUser = false
                        Toast.makeText(context, "Administrator registration is restricted. Registered as Student.", Toast.LENGTH_LONG).show()
                    }

                    val adminCount = registeredUsers.count { it.isAdmin }
                    val studentCount = registeredUsers.count { !it.isAdmin }
                    val generatedId = if (isAdminUser) {
                        String.format(Locale.getDefault(), "ADMIN-%03d", adminCount + 1)
                    } else {
                        String.format(Locale.getDefault(), "REG-%03d", studentCount + 1)
                    }

                    val newUser = User(
                        name = fullName,
                        email = cleanEmail,
                        studentNumber = generatedId,
                        role = finalRole,
                        isAdmin = isAdminUser,
                        password = password,
                        photoUriString = photoUriStr
                    )

                    // Remember registered email in historical memory permanently
                    val updatedHistorical = historicalEmails.toMutableSet()
                    updatedHistorical.add(cleanEmail)
                    prefs.edit().putStringSet("historical_registered_emails", updatedHistorical).commit()

                    // Save registered user to runtime list & persistent storage
                    registeredUsers.add(0, newUser)
                    saveUserPermanently(newUser)
                    prefs.edit().putBoolean("first_login_${newUser.email}", false).commit()
                    Toast.makeText(context, "First logged in successfully! Welcome to Kumbukilani.", Toast.LENGTH_LONG).show()
                    saveSession(newUser, true)

                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.REGISTER) {
                            inclusive = true
                        }
                    }
                },

                onLogin = {
                    navController.navigate(Routes.LOGIN)
                },

                onBack = {
                    navController.navigate(Routes.LOGIN)
                }
            )
        }


        // ------------------------------------------------
        // 5. HOME SCREEN
        // ------------------------------------------------

        composable(Routes.HOME) {

            HomeScreen(
                userName = currentUser.name,
                isAdmin = currentUser.isAdmin,
                papers = globalPapersList,

                onSearch = {
                    searchText = ""
                    navController.navigate(Routes.SEARCH)
                },

                onFilter = {
                    navController.navigate(Routes.FILTER)
                },

                onPaper = { paperId ->
                    selectedPaperId = paperId
                    navController.navigate(Routes.PAPER_DETAILS)
                },

                onHome = {
                    // Already on Home
                },

                onPapers = {
                    navController.navigate(Routes.MY_PAPERS)
                },

                onProfile = {
                    navController.navigate(Routes.PROFILE)
                },

                onManagePapers = {
                    navController.navigate(Routes.MANAGE_PAPERS)
                },

                onAllPapers = {
                    navController.navigate(Routes.ALL_PAPERS)
                },

                onHelpSupport = {
                    navController.navigate(Routes.HELP_SUPPORT)
                },

                onAdminNotifications = {
                    navController.navigate(Routes.ADMIN_NOTIFICATIONS)
                },

                onStudentNotifications = {
                    navController.navigate(Routes.STUDENT_NOTIFICATIONS)
                }
            )
        }


        // ------------------------------------------------
        // 6. SEARCH SCREEN
        // ------------------------------------------------

        composable(Routes.SEARCH) {

            SearchScreen(

                text = searchText,

                onTextChange = {
                    searchText = it
                },

                onSearch = {
                    navController.navigate(Routes.SEARCH_RESULTS)
                },

                onFilter = {
                    navController.navigate(Routes.FILTER)
                },

                onBack = {
                    navController.popBackStack()
                },

                onResult = { paperId ->

                    selectedPaperId = paperId

                    navController.navigate(Routes.PAPER_DETAILS)
                }
            )
        }


        // ------------------------------------------------
        // 7. FILTER SCREEN
        // ------------------------------------------------

        composable(Routes.FILTER) {

            FilterScreen(
                onApplyFilter = { code, program, year, type ->
                    val queryParts = listOf(code, program, year, type).filter { it.isNotBlank() }
                    searchText = queryParts.joinToString(" ")
                },

                onApply = {
                    navController.navigate(Routes.SEARCH_RESULTS)
                },

                onReset = {
                    searchText = ""
                },

                onBack = {
                    navController.popBackStack()
                }
            )
        }


        // ------------------------------------------------
        // 8. SEARCH RESULTS SCREEN
        // ------------------------------------------------

        composable(Routes.SEARCH_RESULTS) {

            SearchResultsScreen(

                query = if (searchText.isBlank()) {
                    "All Papers"
                } else {
                    searchText
                },

                papers = globalPapersList,

                onBack = {
                    navController.popBackStack()
                },

                onPaper = { paperId ->

                    selectedPaperId = paperId

                    navController.navigate(Routes.PAPER_DETAILS)
                }
            )
        }


        // ------------------------------------------------
        // 9. PAPER DETAILS SCREEN
        // ------------------------------------------------

        composable(Routes.PAPER_DETAILS) {

            val paper = globalPapersList.firstOrNull {
                it.id == selectedPaperId
            } ?: globalPapersList.firstOrNull() ?: Paper(
                id = 0,
                code = "CSC 101",
                title = "Introduction to Computing",
                programme = "Bachelor of Science",
                year = "2024",
                type = "Mid-Semester",
                fileName = "CSC101_2024.pdf",
                size = "1.5 MB",
                description = "Past paper uploaded by administrator."
            )

            PaperDetailsScreen(

                paper = paper,

                onOpen = {
                    navController.navigate(Routes.PDF_VIEWER)
                },

                onDownload = {
                    // Download action
                },

                onBack = {
                    navController.popBackStack()
                }
            )
        }


        // ------------------------------------------------
        // 10. PDF VIEWER SCREEN
        // ------------------------------------------------

        composable(Routes.PDF_VIEWER) {

            val paper = globalPapersList.firstOrNull {
                it.id == selectedPaperId
            } ?: globalPapersList.firstOrNull() ?: Paper(
                id = 0,
                code = "CSC 101",
                title = "Introduction to Computing",
                programme = "Bachelor of Science",
                year = "2024",
                type = "Mid-Semester",
                fileName = "CSC101_2024.pdf",
                size = "1.5 MB",
                description = "Past paper uploaded by administrator."
            )

            PdfViewerScreen(

                paper = paper,

                onBack = {
                    navController.popBackStack()
                },

                onMissing = {
                    navController.navigate(Routes.ERROR)
                }
            )
        }


        // ------------------------------------------------
        // 11. MY PAPERS SCREEN
        // ------------------------------------------------

        composable(Routes.MY_PAPERS) {

            MyPapersScreen(
                isAdmin = currentUser.isAdmin,
                papers = globalPapersList,

                onPaper = { paperId ->

                    selectedPaperId = paperId

                    navController.navigate(Routes.PAPER_DETAILS)
                },

                onHome = {
                    navController.navigate(Routes.HOME)
                },

                onPapers = {
                    // Already on My Papers
                },

                onProfile = {
                    navController.navigate(Routes.PROFILE)
                },

                onSearch = {
                    searchText = ""
                    navController.navigate(Routes.SEARCH)
                },

                onFilter = {
                    navController.navigate(Routes.FILTER)
                },

                onManagePapers = {
                    navController.navigate(Routes.MANAGE_PAPERS)
                },

                onAllPapers = {
                    navController.navigate(Routes.ALL_PAPERS)
                }
            )
        }


        // ------------------------------------------------
        // 12. PROFILE SCREEN
        // ------------------------------------------------

        composable(Routes.PROFILE) {

            ProfileScreen(
                currentUser = currentUser,

                onUpdateUser = { updatedUser ->
                    saveSession(updatedUser, true)
                    saveUserPermanently(updatedUser)
                },

                onBack = {
                    navController.popBackStack()
                },

                onHome = {
                    navController.navigate(Routes.HOME)
                },

                onPapers = {
                    navController.navigate(Routes.MY_PAPERS)
                },

                onProfile = {
                    // Already on Profile
                },

                onManage = {
                    navController.navigate(Routes.MANAGE_PAPERS)
                },

                showAdminAction = currentUser.isAdmin,

                onHelpSupport = {
                    navController.navigate(Routes.HELP_SUPPORT)
                },

                onLogout = {
                    saveSession(currentUser, false)
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) {
                            inclusive = true
                        }
                    }
                },

                onAdminStudents = {
                    navController.navigate(Routes.ADMIN_STUDENTS)
                },

                onNotifications = {
                    if (currentUser.isAdmin) {
                        navController.navigate(Routes.ADMIN_NOTIFICATIONS)
                    } else {
                        navController.navigate(Routes.STUDENT_NOTIFICATIONS)
                    }
                }
            )
        }


        // ------------------------------------------------
        // 13. MANAGE PAPERS SCREEN
        // ------------------------------------------------

        composable(Routes.MANAGE_PAPERS) {

            ManagePapersScreen(
                isAdmin = currentUser.isAdmin,
                papersList = globalPapersList,
                onAddPaper = { newPaper ->
                    saveCustomPaperPermanently(newPaper)
                    saveAllPapersPermanently(globalPapersList)
                },
                onDeletePaper = { deletedId ->
                    saveDeletedPaperIdPermanently(deletedId)
                    val index = globalPapersList.indexOfFirst { it.id == deletedId }
                    if (index != -1) {
                        globalPapersList[index] = globalPapersList[index].copy(isDeleted = true)
                    }
                    saveAllPapersPermanently(globalPapersList)
                },

                onBack = {
                    navController.popBackStack()
                },

                onViewAll = {
                    navController.navigate(Routes.ALL_PAPERS)
                },

                onSave = {
                    saveAllPapersPermanently(globalPapersList)
                },

                onUpload = {
                    // Upload paper
                },

                onHome = {
                    navController.navigate(Routes.HOME)
                },

                onProfile = {
                    navController.navigate(Routes.PROFILE)
                },

                onPapers = {
                    navController.navigate(Routes.MY_PAPERS)
                },

                onSearch = {
                    searchText = ""
                    navController.navigate(Routes.SEARCH)
                },

                onFilter = {
                    navController.navigate(Routes.FILTER)
                }
            )
        }


        // ------------------------------------------------
        // 14. ALL PAPERS SCREEN
        // ------------------------------------------------

        composable(Routes.ALL_PAPERS) {

            AllPapersScreen(
                papers = globalPapersList,
                isAdmin = currentUser.isAdmin,

                onBack = {
                    navController.popBackStack()
                },

                onPaper = { paperId ->

                    selectedPaperId = paperId

                    navController.navigate(Routes.PAPER_DETAILS)
                },

                onHome = {
                    navController.navigate(Routes.HOME)
                },

                onPapers = {
                    navController.navigate(Routes.MY_PAPERS)
                },

                onProfile = {
                    navController.navigate(Routes.PROFILE)
                },

                onSearch = {
                    searchText = ""
                    navController.navigate(Routes.SEARCH)
                },

                onFilter = {
                    navController.navigate(Routes.FILTER)
                },

                onManagePapers = {
                    navController.navigate(Routes.MANAGE_PAPERS)
                },

                onHelpSupport = {
                    navController.navigate(Routes.HELP_SUPPORT)
                }
            )
        }


        // ------------------------------------------------
        // 15. HELP & SUPPORT SCREEN
        // ------------------------------------------------

        composable(Routes.HELP_SUPPORT) {

            HelpSupportScreen(
                currentUser = currentUser,
                onSubmitFeedback = { newFeedback ->
                    saveFeedbackPermanently(newFeedback)
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }


        // ------------------------------------------------
        // 16. ADMIN STUDENTS VIEW SCREEN
        // ------------------------------------------------

        composable(Routes.ADMIN_STUDENTS) {

            AdminStudentsScreen(
                registeredUsers = registeredUsers,
                onDeleteUser = { userToDelete ->
                    deleteUserPermanently(userToDelete)
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }


        // ------------------------------------------------
        // 17. ADMIN NOTIFICATIONS SCREEN
        // ------------------------------------------------

        composable(Routes.ADMIN_NOTIFICATIONS) {

            AdminNotificationsScreen(
                feedbackList = globalFeedbackList,
                onReplyFeedback = { feedback, replyText ->
                    replyToFeedbackPermanently(feedback, replyText)
                },
                onClearAll = {
                    globalFeedbackList.clear()
                    prefs.edit().remove("custom_feedback_data").commit()
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }


        // ------------------------------------------------
        // 18. STUDENT NOTIFICATIONS SCREEN
        // ------------------------------------------------

        composable(Routes.STUDENT_NOTIFICATIONS) {

            StudentNotificationsScreen(
                currentUser = currentUser,
                feedbackList = globalFeedbackList,
                onBack = {
                    navController.popBackStack()
                }
            )
        }


        // ------------------------------------------------
        // 19. ERROR SCREEN
        // ------------------------------------------------

        composable(Routes.ERROR) {

            ErrorScreen(

                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
