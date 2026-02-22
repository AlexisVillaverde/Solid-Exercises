package edu.itvo.ejercicio2solid_student

import org.junit.Test
import org.junit.Before
import org.junit.Assert.*
import org.mockito.kotlin.*

class CourseSystemTest {

    private lateinit var courseRepository: CourseRepository
    private lateinit var studentRepository: StudentRepository
    private lateinit var registrationService: RegistrationService
    private lateinit var courseSystem: CourseSystem

    @Before
    fun setUp() {
        courseRepository = mock()
        studentRepository = mock()
        registrationService = mock()
        courseSystem = CourseSystem(courseRepository, studentRepository, registrationService)
    }

    @Test
    fun `enrollCourse should add course to repository`() {
        // Arrange
        val course = mock<Course>()

        // Act
        courseSystem.enrollCourse(course)

        // Assert
        verify(courseRepository).add(course)
    }

    @Test
    fun `enrollStudent should add student to repository`() {
        // Arrange
        val student = mock<Student>()

        // Act
        courseSystem.enrollStudent(student)

        // Assert
        verify(studentRepository).add(student)
    }

    @Test
    fun `enrollStudentInCourse should successfully enroll student when registration succeeds`() {
        // Arrange
        val studentId = "S001"
        val courseCode = "CS101"
        val student = mock<Student>()

        whenever(studentRepository.getById(studentId)).thenReturn(student)
        whenever(registrationService.enroll(student, courseCode)).thenReturn(true)

        // Act
        courseSystem.enrollStudentInCourse(studentId, courseCode)

        // Assert
        verify(studentRepository).getById(studentId)
        verify(registrationService).enroll(student, courseCode)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `enrollStudentInCourse should throw IllegalArgumentException when student not found`() {
        // Arrange
        val studentId = "S999"
        val courseCode = "CS101"

        whenever(studentRepository.getById(studentId)).thenReturn(null)

        // Act
        courseSystem.enrollStudentInCourse(studentId, courseCode)
    }

    @Test
    fun `enrollStudentInCourse should print error message when registration fails`() {
        // Arrange
        val studentId = "S001"
        val courseCode = "CS101"
        val student = mock<Student>()

        whenever(studentRepository.getById(studentId)).thenReturn(student)
        whenever(registrationService.enroll(student, courseCode)).thenReturn(false)

        // Act
        courseSystem.enrollStudentInCourse(studentId, courseCode)

        // Assert
        verify(studentRepository).getById(studentId)
        verify(registrationService).enroll(student, courseCode)
        // Note: El mensaje se imprime pero no se puede verificar fácilmente sin capturar stdout
    }

    @Test
    fun `showStudentsForCourse should display course and students when course exists`() {
        // Arrange
        val courseCode = "CS101"
        val course = mock<Course>()
        val student1 = mock<Student>()
        val student2 = mock<Student>()
        val students = setOf(student1, student2)

        whenever(courseRepository.getByCode(courseCode)).thenReturn(course)
        whenever(course.description).thenReturn("Programming 101")
        whenever(course.getStudents()).thenReturn(students)
        whenever(student1.name).thenReturn("Juan Pérez")
        whenever(student2.name).thenReturn("María García")

        // Act
        courseSystem.showStudentsForCourse(courseCode)

        // Assert
        verify(courseRepository).getByCode(courseCode)
        verify(course).description
        verify(course).getStudents()
        verify(student1).name
        verify(student2).name
    }

    @Test
    fun `showStudentsForCourse should do nothing when course not found`() {
        // Arrange
        val courseCode = "CS999"

        whenever(courseRepository.getByCode(courseCode)).thenReturn(null)

        // Act
        courseSystem.showStudentsForCourse(courseCode)

        // Assert
        verify(courseRepository).getByCode(courseCode)
        verifyNoMoreInteractions(courseRepository)
    }

    @Test
    fun `showStudentsForCourse should handle empty student list`() {
        // Arrange
        val courseCode = "CS101"
        val course = mock<Course>()
        val emptyStudents = emptySet<Student>()

        whenever(courseRepository.getByCode(courseCode)).thenReturn(course)
        whenever(course.description).thenReturn("Programming 101")
        whenever(course.getStudents()).thenReturn(emptyStudents)

        // Act
        courseSystem.showStudentsForCourse(courseCode)

        // Assert
        verify(courseRepository).getByCode(courseCode)
        verify(course).description
        verify(course).getStudents()
    }
}