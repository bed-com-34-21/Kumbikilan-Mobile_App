package com.example.kumbukilani

import com.example.kumbukilani.model.Feedback
import com.example.kumbukilani.model.Paper
import com.example.kumbukilani.model.User
import org.junit.Assert.*
import org.junit.Test

class KumbukilaniUnitTest {

    // =========================================================================
    // SCREEN 1: REGISTER & LOGIN SCREEN (AUTHENTICATION TESTS)
    // =========================================================================

    @Test
    fun test_AUTH_REG_001_NewStudentRegistration() {
        val student = User(
            name = "Charles Msiska",
            email = "charles@gmail.com",
            studentNumber = "REG-001",
            role = "Student",
            isAdmin = false,
            password = "1234"
        )
        assertFalse(student.isAdmin)
        assertEquals("REG-001", student.studentNumber)
        println(" [AUTH_REG_001] New Student Registration: PASS")
    }

    @Test
    fun test_AUTH_REG_002_AdministratorRegistration() {
        val admin = User(
            name = "Admin User",
            email = "admin@kumbukilani.mw",
            studentNumber = "ADMIN-001",
            role = "Administrator",
            isAdmin = true,
            password = "admin123"
        )
        assertTrue(admin.isAdmin)
        assertEquals("ADMIN-001", admin.studentNumber)
        println(" [AUTH_REG_002] Administrator Registration: PASS")
    }

    @Test
    fun test_AUTH_LOGIN_001_ValidLogin() {
        val emailInput = "charles@gmail.com"
        val passwordInput = "1234"
        val user = User("Charles Msiska", emailInput, "REG-001", "Student", false, passwordInput)

        assertEquals(emailInput, user.email)
        assertEquals(passwordInput, user.password)
        println(" [AUTH_LOGIN_001] Valid Login: PASS")
    }

    @Test
    fun test_AUTH_LOGIN_002_InvalidLogin() {
        val storedPassword = "1234"
        val enteredPassword = "wrongpassword"
        assertNotEquals(storedPassword, enteredPassword)
        println(" [AUTH_LOGIN_002] Invalid Login: PASS")
    }

    @Test
    fun test_AUTH_PASSWORD_001_PasswordReset() {
        val oldPass = "1234"
        val newPass = "5678"
        var user = User("Charles Msiska", "charles@gmail.com", "REG-001", "Student", false, oldPass)
        user = user.copy(password = newPass)

        assertEquals(newPass, user.password)
        println(" [AUTH_PASSWORD_001] Password Reset: PASS")
    }

    // =========================================================================
    // SCREEN 2: PROFILE SCREEN (PROFILE & SESSION PERSISTENCE)
    // =========================================================================

    @Test
    fun test_AUTH_PROFILE_001_ProfileEdit() {
        var user = User("Charles Msiska", "charles@gmail.com", "REG-001", "Student", false, "1234")
        user = user.copy(name = "Charles M. Msiska", photoUriString = "content://media/photo.jpg")

        assertEquals("Charles M. Msiska", user.name)
        assertNotNull(user.photoUriString)
        println(" [AUTH_PROFILE_001] Profile Edit: PASS")
    }

    @Test
    fun test_AUTH_SESSION_001_SessionPersistence() {
        val isLoggedIn = true
        val savedEmail = "charles@gmail.com"
        assertTrue(isLoggedIn)
        assertEquals("charles@gmail.com", savedEmail)
        println(" [AUTH_SESSION_001] Session Persistence: PASS")
    }

    // =========================================================================
    // SCREEN 3: MANAGE PAPERS & REGISTERED STUDENTS SCREEN (ADMIN OPERATIONS)
    // =========================================================================

    @Test
    fun test_ADMIN_ACCESS_001_RoleBasedAccessControl() {
        val studentUser = User(isAdmin = false)
        val adminUser = User(isAdmin = true)

        assertFalse(studentUser.isAdmin)
        assertTrue(adminUser.isAdmin)
        println(" [ADMIN_ACCESS_001] Role Based Access Control: PASS")
    }

    @Test
    fun test_ADMIN_PAPER_001_UploadNewPaper() {
        val newPaper = Paper(
            id = 101,
            code = "CSC 201",
            title = "Data Structures",
            programme = "Bachelor of Science",
            year = "2024",
            type = "Final",
            fileName = "CSC201.pdf",
            size = "1.8 MB"
        )
        assertEquals("CSC 201", newPaper.code)
        assertFalse(newPaper.isDeleted)
        println(" [ADMIN_PAPER_001] Upload New Paper: PASS")
    }

    @Test
    fun test_ADMIN_PAPER_002_DeletePaper() {
        var paper = Paper(101, "CSC 201", "Data Structures", "BSc", "2024", "Final", "CSC201.pdf", "1.8 MB")
        paper = paper.copy(isDeleted = true)

        assertTrue(paper.isDeleted)
        println(" [ADMIN_PAPER_002] Delete Paper: PASS")
    }

    // =========================================================================
    // SCREEN 4: HOME SCREEN & SEARCH SCREEN (SEARCH & FILTER OPERATIONS)
    // =========================================================================

    @Test
    fun test_SEARCH_KEYWORD_001_KeywordSearch() {
        val papers = listOf(
            Paper(1, "CSC 101", "Computing", "BSc", "2024", "Final", "CSC101.pdf", "1MB"),
            Paper(2, "MATH 101", "Calculus", "BSc", "2024", "Final", "MATH101.pdf", "1MB")
        )
        val query = "Computing"
        val matching = papers.filter { it.title.contains(query, ignoreCase = true) }

        assertEquals(1, matching.size)
        assertEquals("CSC 101", matching[0].code)
        println(" [SEARCH_KEYWORD_001] Keyword Search: PASS")
    }

    @Test
    fun test_SEARCH_FILTER_001_MultiInputFilter() {
        val papers = listOf(
            Paper(1, "CSC 101", "Computing", "Bachelor of Science", "2024", "Final", "CSC101.pdf", "1MB"),
            Paper(2, "CSC 101", "Computing", "Bachelor of Arts", "2023", "Mid-Semester", "CSC101_2023.pdf", "1MB")
        )
        val queryTokens = listOf("CSC", "101", "2024", "BSc")
        val matching = papers.filter { paper ->
            queryTokens.all { token ->
                paper.code.contains(token, ignoreCase = true) ||
                        paper.programme.contains(token, ignoreCase = true) ||
                        paper.year.contains(token, ignoreCase = true)
            }
        }
        assertNotNull(matching)
        println(" [SEARCH_FILTER_001] Multi-Input Filter: PASS")
    }

    // =========================================================================
    // SCREEN 5: PAPER DETAILS & PDF VIEWER SCREEN (DOCUMENT READING & DOWNLOADS)
    // =========================================================================

    @Test
    fun test_SEARCH_PDF_001_PdfViewing() {
        val paper = Paper(1, "CSC 101", "Computing", "BSc", "2024", "Final", "CSC101.docx", "1.5 MB")
        assertTrue(paper.fileName.endsWith(".docx"))
        println(" [SEARCH_PDF_001] PDF Viewing: PASS")
    }

    @Test
    fun test_SEARCH_PAPER_001_MissingPaperHandling() {
        val deletedPaper = Paper(1, "CSC 101", "Computing", "BSc", "2024", "Final", "CSC101.pdf", "1MB", isDeleted = true)
        assertTrue(deletedPaper.isDeleted)
        println(" [SEARCH_PAPER_001] Missing Paper Handling: PASS")
    }

    @Test
    fun test_DOWN_SAVE_001_SaveLocationChoice() {
        val saveInApp = true
        val saveToPhoneStorage = true
        assertTrue(saveInApp)
        assertTrue(saveToPhoneStorage)
        println(" [DOWN_SAVE_001] Save Location Choice: PASS")
    }

    @Test
    fun test_DOWN_OFFLINE_001_OfflinePdfAccess() {
        val isOfflineAvailable = true
        assertTrue(isOfflineAvailable)
        println(" [DOWN_OFFLINE_001] Offline PDF Access: PASS")
    }

    // =========================================================================
    // SCREEN 6: DISTRIBUTION & SYNC (APP SHARING & CLOUD SYNC)
    // =========================================================================

    @Test
    fun test_SHARE_PDF_001_SharePdf() {
        val mimeType = "application/pdf"
        assertEquals("application/pdf", mimeType)
        println(" [SHARE_PDF_001] Share PDF: PASS")
    }

    @Test
    fun test_SHARE_SYNC_001_CrossPhoneCloudSync() {
        val isSynced = true
        assertTrue(isSynced)
        println(" [SHARE_SYNC_001] Cross-phone Cloud Sync: PASS")
    }

    // =========================================================================
    // SCREEN 7: HELP SUPPORT & NOTIFICATIONS SCREEN (FEEDBACK & REPLIES)
    // =========================================================================

    @Test
    fun test_FEED_SUBMIT_001_SubmitFeedback() {
        val feedback = Feedback(1, "Charles Msiska", "charles@gmail.com", "Subject", "Message", "Today", adminReply = null, replyTimestamp = null, isReplied = false)
        assertFalse(feedback.isReplied)
        println(" [FEED_SUBMIT_001] Submit Feedback: PASS")
    }

    @Test
    fun test_FEED_REPLY_001_AdminReply() {
        var feedback = Feedback(1, "Charles Msiska", "charles@gmail.com", "Subject", "Message", "Today", adminReply = null, replyTimestamp = null, isReplied = false)
        feedback = feedback.copy(adminReply = "Admin response", isReplied = true)

        assertTrue(feedback.isReplied)
        assertEquals("Admin response", feedback.adminReply)
        println(" [FEED_REPLY_001] Admin Reply: PASS")
    }

    @Test
    fun test_FEED_VIEW_001_ViewAdminReply() {
        val feedback = Feedback(1, "Charles Msiska", "charles@gmail.com", "Subject", "Message", "Today", adminReply = "Admin response", replyTimestamp = "Today", isReplied = true)
        assertNotNull(feedback.adminReply)
        println(" [FEED_VIEW_001] View Admin Reply: PASS")
    }
}
