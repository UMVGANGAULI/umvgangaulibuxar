package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.SchoolDatabase
import com.example.data.model.McqTestResult
import com.example.data.model.Student
import com.example.data.repository.BsebMcqDataProvider
import com.example.data.repository.SchoolRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SchoolRepositoryTest {

    private lateinit var db: SchoolDatabase
    private lateinit var repository: SchoolRepository

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, SchoolDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = SchoolRepository(db.studentDao())
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun testStudentRegistrationAndLoginWithMobile() = runBlocking {
        val student = Student(
            fullName = "राहुल कुमार",
            fatherName = "श्री सुरेश कुमार",
            motherName = "श्रीमती सरिता देवी",
            studentClass = "कक्षा 10",
            stream = "सामान्य (General)",
            section = "A",
            rollNumber = "25",
            gender = "छात्र (Male)",
            dob = "10/05/2010",
            mobileNumber = "9876500001",
            villageAddress = "गंगौली, सिमरी, बक्सर",
            category = "सामान्य (General)",
            bloodGroup = "O+"
        )

        val regResult = repository.registerStudent(student)
        assertTrue(regResult.isSuccess)

        // Login using mobile number in both username and password
        val loginResult = repository.login("9876500001", "9876500001")
        assertTrue(loginResult.isSuccess)

        val loggedInStudent = loginResult.getOrNull()
        assertNotNull(loggedInStudent)
        assertEquals("राहुल कुमार", loggedInStudent?.fullName)
        assertEquals("कक्षा 10", loggedInStudent?.studentClass)
        assertEquals("9876500001", loggedInStudent?.mobileNumber)
    }

    @Test
    fun testLoginFailsWhenUsernameAndPasswordMismatch() = runBlocking {
        val result = repository.login("9876500001", "1234567890")
        assertTrue(result.isFailure)
    }

    @Test
    fun testBsebTenYearsPapersGenerated() {
        val papers10th = BsebMcqDataProvider.getTenYearsPapers("कक्षा 10", "science_10")
        assertEquals(10, papers10th.size)
        assertEquals(2025, papers10th.first().year)
        assertEquals(2016, papers10th.last().year)

        val papers12th = BsebMcqDataProvider.getTenYearsPapers("कक्षा 12", "physics_12")
        assertEquals(10, papers12th.size)
    }

    @Test
    fun testSaveAndRetrieveMcqResult() = runBlocking {
        val result = McqTestResult(
            studentMobile = "9876500001",
            studentName = "राहुल कुमार",
            studentClass = "कक्षा 10",
            subjectName = "विज्ञान",
            year = 2024,
            totalQuestions = 10,
            correctCount = 9,
            wrongCount = 1,
            scorePercentage = 90
        )
        val id = repository.saveMcqResult(result)
        assertTrue(id > 0)

        val results = repository.getMcqResults("9876500001").first()
        assertEquals(1, results.size)
        assertEquals(90, results[0].scorePercentage)
        assertEquals(2024, results[0].year)
    }

    @Test
    fun testAdminLoginSuccessWithExactCredentials() = runBlocking {
        val result = repository.authenticate("8948165666", "18112023")
        assertTrue(result.isSuccess)
        val auth = result.getOrNull()
        assertTrue(auth is com.example.data.repository.AuthResult.AdminAuth)
    }

    @Test
    fun testAdminLoginFailsWithWrongPassword() = runBlocking {
        val result = repository.authenticate("8948165666", "wrong_pass")
        assertTrue(result.isFailure)
    }

    @Test
    fun testTeacherRegistrationAndAuth() = runBlocking {
        val teacher = com.example.data.model.Teacher(
            fullName = "श्री मुकेश कुमार",
            mobileNumber = "9876543299",
            assignedSubjectId = "maths_10",
            assignedSubjectName = "गणित (Mathematics)",
            assignedClasses = "कक्षा 9, कक्षा 10",
            qualification = "M.Sc, B.Ed"
        )
        val regResult = repository.registerTeacher(teacher)
        assertTrue(regResult.isSuccess)

        val authResult = repository.authenticate("9876543299", "9876543299")
        assertTrue(authResult.isSuccess)
        val auth = authResult.getOrNull()
        assertTrue(auth is com.example.data.repository.AuthResult.TeacherAuth)
        assertEquals("maths_10", (auth as com.example.data.repository.AuthResult.TeacherAuth).teacher.assignedSubjectId)
    }
}
