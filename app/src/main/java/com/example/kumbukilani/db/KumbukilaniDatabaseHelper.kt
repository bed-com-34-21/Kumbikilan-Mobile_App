package com.example.kumbukilani.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.kumbukilani.model.Feedback
import com.example.kumbukilani.model.Paper
import com.example.kumbukilani.model.User

class KumbukilaniDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "kumbukilani_db.db"
        private const val DATABASE_VERSION = 1

        private const val TABLE_USERS = "users"
        private const val TABLE_PAPERS = "papers"
        private const val TABLE_FEEDBACK = "feedback"

        private const val COL_USER_EMAIL = "email"
        private const val COL_USER_NAME = "name"
        private const val COL_USER_STUDENT_NUM = "studentNumber"
        private const val COL_USER_ROLE = "role"
        private const val COL_USER_IS_ADMIN = "isAdmin"
        private const val COL_USER_PASSWORD = "password"
        private const val COL_USER_PHOTO_URI = "photoUriString"

        private const val COL_PAPER_ID = "id"
        private const val COL_PAPER_CODE = "code"
        private const val COL_PAPER_TITLE = "title"
        private const val COL_PAPER_PROGRAMME = "programme"
        private const val COL_PAPER_YEAR = "year"
        private const val COL_PAPER_TYPE = "type"
        private const val COL_PAPER_FILE_NAME = "fileName"
        private const val COL_PAPER_SIZE = "size"
        private const val COL_PAPER_DESC = "description"
        private const val COL_PAPER_PDF_URI = "pdfUriString"
        private const val COL_PAPER_IS_DELETED = "isDeleted"

        private const val COL_FB_ID = "id"
        private const val COL_FB_STUDENT_NAME = "studentName"
        private const val COL_FB_STUDENT_EMAIL = "studentEmail"
        private const val COL_FB_SUBJECT = "subject"
        private const val COL_FB_MSG = "message"
        private const val COL_FB_TIME = "timestamp"
        private const val COL_FB_ADMIN_REPLY = "adminReply"
        private const val COL_FB_REPLY_TIME = "replyTimestamp"
        private const val COL_FB_IS_REPLIED = "isReplied"
    }

    override fun onCreate(db: SQLiteDatabase) {
        try {
            val createUsersTable = """
                CREATE TABLE IF NOT EXISTS $TABLE_USERS (
                    $COL_USER_EMAIL TEXT PRIMARY KEY,
                    $COL_USER_NAME TEXT,
                    $COL_USER_STUDENT_NUM TEXT,
                    $COL_USER_ROLE TEXT,
                    $COL_USER_IS_ADMIN INTEGER,
                    $COL_USER_PASSWORD TEXT,
                    $COL_USER_PHOTO_URI TEXT
                )
            """.trimIndent()
            db.execSQL(createUsersTable)

            val createPapersTable = """
                CREATE TABLE IF NOT EXISTS $TABLE_PAPERS (
                    $COL_PAPER_ID INTEGER PRIMARY KEY,
                    $COL_PAPER_CODE TEXT,
                    $COL_PAPER_TITLE TEXT,
                    $COL_PAPER_PROGRAMME TEXT,
                    $COL_PAPER_YEAR TEXT,
                    $COL_PAPER_TYPE TEXT,
                    $COL_PAPER_FILE_NAME TEXT,
                    $COL_PAPER_SIZE TEXT,
                    $COL_PAPER_DESC TEXT,
                    $COL_PAPER_PDF_URI TEXT,
                    $COL_PAPER_IS_DELETED INTEGER
                )
            """.trimIndent()
            db.execSQL(createPapersTable)

            val createFeedbackTable = """
                CREATE TABLE IF NOT EXISTS $TABLE_FEEDBACK (
                    $COL_FB_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                    $COL_FB_STUDENT_NAME TEXT,
                    $COL_FB_STUDENT_EMAIL TEXT,
                    $COL_FB_SUBJECT TEXT,
                    $COL_FB_MSG TEXT,
                    $COL_FB_TIME TEXT,
                    $COL_FB_ADMIN_REPLY TEXT,
                    $COL_FB_REPLY_TIME TEXT,
                    $COL_FB_IS_REPLIED INTEGER
                )
            """.trimIndent()
            db.execSQL(createFeedbackTable)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        try {
            db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
            db.execSQL("DROP TABLE IF EXISTS $TABLE_PAPERS")
            db.execSQL("DROP TABLE IF EXISTS $TABLE_FEEDBACK")
            onCreate(db)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // ==========================================
    // USER SQLITE OPERATIONS
    // ==========================================

    fun insertOrUpdateUser(user: User): Boolean {
        return try {
            val db = writableDatabase
            val values = ContentValues().apply {
                put(COL_USER_EMAIL, user.email.lowercase())
                put(COL_USER_NAME, user.name)
                put(COL_USER_STUDENT_NUM, user.studentNumber)
                put(COL_USER_ROLE, user.role)
                put(COL_USER_IS_ADMIN, if (user.isAdmin) 1 else 0)
                put(COL_USER_PASSWORD, user.password)
                put(COL_USER_PHOTO_URI, user.photoUriString)
            }
            db.insertWithOnConflict(TABLE_USERS, null, values, SQLiteDatabase.CONFLICT_REPLACE) != -1L
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun getAllUsers(): List<User> {
        val list = mutableListOf<User>()
        try {
            val db = readableDatabase
            val cursor = db.rawQuery("SELECT * FROM $TABLE_USERS", null)
            cursor.use {
                if (it.moveToFirst()) {
                    do {
                        val email = it.getString(it.getColumnIndexOrThrow(COL_USER_EMAIL))
                        val name = it.getString(it.getColumnIndexOrThrow(COL_USER_NAME))
                        val studentNum = it.getString(it.getColumnIndexOrThrow(COL_USER_STUDENT_NUM))
                        val role = it.getString(it.getColumnIndexOrThrow(COL_USER_ROLE))
                        val isAdmin = it.getInt(it.getColumnIndexOrThrow(COL_USER_IS_ADMIN)) == 1
                        val password = it.getString(it.getColumnIndexOrThrow(COL_USER_PASSWORD))
                        val photoUri = it.getString(it.getColumnIndexOrThrow(COL_USER_PHOTO_URI))

                        list.add(User(name, email, studentNum, role, isAdmin, password, photoUri))
                    } while (it.moveToNext())
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun deleteUser(email: String): Boolean {
        return try {
            val db = writableDatabase
            db.delete(TABLE_USERS, "$COL_USER_EMAIL = ?", arrayOf(email.lowercase())) > 0
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // ==========================================
    // PAPER SQLITE OPERATIONS
    // ==========================================

    fun insertOrUpdatePaper(paper: Paper): Boolean {
        return try {
            val db = writableDatabase
            val values = ContentValues().apply {
                put(COL_PAPER_ID, paper.id)
                put(COL_PAPER_CODE, paper.code)
                put(COL_PAPER_TITLE, paper.title)
                put(COL_PAPER_PROGRAMME, paper.programme)
                put(COL_PAPER_YEAR, paper.year)
                put(COL_PAPER_TYPE, paper.type)
                put(COL_PAPER_FILE_NAME, paper.fileName)
                put(COL_PAPER_SIZE, paper.size)
                put(COL_PAPER_DESC, paper.description)
                put(COL_PAPER_PDF_URI, paper.pdfUriString)
                put(COL_PAPER_IS_DELETED, if (paper.isDeleted) 1 else 0)
            }
            db.insertWithOnConflict(TABLE_PAPERS, null, values, SQLiteDatabase.CONFLICT_REPLACE) != -1L
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun getAllPapers(): List<Paper> {
        val list = mutableListOf<Paper>()
        try {
            val db = readableDatabase
            val cursor = db.rawQuery("SELECT * FROM $TABLE_PAPERS", null)
            cursor.use {
                if (it.moveToFirst()) {
                    do {
                        val id = it.getInt(it.getColumnIndexOrThrow(COL_PAPER_ID))
                        val code = it.getString(it.getColumnIndexOrThrow(COL_PAPER_CODE))
                        val title = it.getString(it.getColumnIndexOrThrow(COL_PAPER_TITLE))
                        val programme = it.getString(it.getColumnIndexOrThrow(COL_PAPER_PROGRAMME))
                        val year = it.getString(it.getColumnIndexOrThrow(COL_PAPER_YEAR))
                        val type = it.getString(it.getColumnIndexOrThrow(COL_PAPER_TYPE))
                        val fileName = it.getString(it.getColumnIndexOrThrow(COL_PAPER_FILE_NAME))
                        val size = it.getString(it.getColumnIndexOrThrow(COL_PAPER_SIZE))
                        val desc = it.getString(it.getColumnIndexOrThrow(COL_PAPER_DESC))
                        val pdfUri = it.getString(it.getColumnIndexOrThrow(COL_PAPER_PDF_URI))
                        val isDeleted = it.getInt(it.getColumnIndexOrThrow(COL_PAPER_IS_DELETED)) == 1

                        list.add(Paper(id, code, title, programme, year, type, fileName, size, desc, pdfUri, isDeleted))
                    } while (it.moveToNext())
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    // ==========================================
    // FEEDBACK SQLITE OPERATIONS
    // ==========================================

    fun insertFeedback(feedback: Feedback): Boolean {
        return try {
            val db = writableDatabase
            val values = ContentValues().apply {
                put(COL_FB_STUDENT_NAME, feedback.studentName)
                put(COL_FB_STUDENT_EMAIL, feedback.studentEmail)
                put(COL_FB_SUBJECT, feedback.subject)
                put(COL_FB_MSG, feedback.message)
                put(COL_FB_TIME, feedback.timestamp)
                put(COL_FB_ADMIN_REPLY, feedback.adminReply)
                put(COL_FB_REPLY_TIME, feedback.replyTimestamp)
                put(COL_FB_IS_REPLIED, if (feedback.isReplied) 1 else 0)
            }
            db.insert(TABLE_FEEDBACK, null, values) != -1L
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun getAllFeedback(): List<Feedback> {
        val list = mutableListOf<Feedback>()
        try {
            val db = readableDatabase
            val cursor = db.rawQuery("SELECT * FROM $TABLE_FEEDBACK ORDER BY $COL_FB_ID DESC", null)
            cursor.use {
                if (it.moveToFirst()) {
                    do {
                        val id = it.getInt(it.getColumnIndexOrThrow(COL_FB_ID))
                        val sName = it.getString(it.getColumnIndexOrThrow(COL_FB_STUDENT_NAME))
                        val sEmail = it.getString(it.getColumnIndexOrThrow(COL_FB_STUDENT_EMAIL))
                        val subject = it.getString(it.getColumnIndexOrThrow(COL_FB_SUBJECT))
                        val msg = it.getString(it.getColumnIndexOrThrow(COL_FB_MSG))
                        val time = it.getString(it.getColumnIndexOrThrow(COL_FB_TIME))
                        val reply = it.getString(it.getColumnIndexOrThrow(COL_FB_ADMIN_REPLY))
                        val replyTime = it.getString(it.getColumnIndexOrThrow(COL_FB_REPLY_TIME))
                        val isReplied = it.getInt(it.getColumnIndexOrThrow(COL_FB_IS_REPLIED)) == 1

                        list.add(Feedback(id, sName, sEmail, subject, msg, time, reply, replyTime, isReplied))
                    } while (it.moveToNext())
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun updateFeedbackReply(id: Int, reply: String, time: String): Boolean {
        return try {
            val db = writableDatabase
            val values = ContentValues().apply {
                put(COL_FB_ADMIN_REPLY, reply)
                put(COL_FB_REPLY_TIME, time)
                put(COL_FB_IS_REPLIED, 1)
            }
            db.update(TABLE_FEEDBACK, values, "$COL_FB_ID = ?", arrayOf(id.toString())) > 0
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
