package edu.itvo.ejercicio1_biblioteca_solid


import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.LocalDate

class LibraryTest {

    private lateinit var library: Library
    private lateinit var librarySystem: LibrarySystem

    private lateinit var user: User
    private lateinit var book1: Book
    private lateinit var book2: Book
    private lateinit var book3: Book
    private lateinit var book4: Book

    @BeforeEach
    fun setup() {
        library = Library()
        librarySystem = LibrarySystem(library)

        user = User(
            id = 1,
            name = "Ambrosio"
        )

        book1 = Book("Clean Code", "Robert C. Martin", "ISBN-1")
        book2 = Book("Effective Kotlin", "Marcin Moskala", "ISBN-2")
        book3 = Book("Kotlin in Action", "Dmitry Jemerov", "ISBN-3")
        book4 = Book("Refactoring", "Martin Fowler", "ISBN-4")

        library.addUser(user)
        library.addBook(book1)
        library.addBook(book2)
        library.addBook(book3)
        library.addBook(book4)
    }

    @Test
    fun `user can borrow a book if available`() {
        librarySystem.borrowBook(user, book1)

        val booksOnLoan = library.getBooksOnLoan()

        assertEquals(1, booksOnLoan.size)
        assertTrue(book1 in booksOnLoan)
    }

    @Test
    fun `cannot borrow a book already loaned`() {
        librarySystem.borrowBook(user, book1)

        val exception = assertThrows(IllegalStateException::class.java) {
            librarySystem.borrowBook(user, book1)
        }

        assertTrue(exception.message!!.contains("already loaned"))
    }

    @Test
    fun `user cannot borrow more than 3 books`() {
        librarySystem.borrowBook(user, book1)
        librarySystem.borrowBook(user, book2)
        librarySystem.borrowBook(user, book3)

        val exception = assertThrows(IllegalStateException::class.java) {
            librarySystem.borrowBook(user, book4)
        }

        assertTrue(exception.message!!.contains("loan limit"))
    }

    @Test
    fun `library shows available books correctly`() {
        librarySystem.borrowBook(user, book1)
        librarySystem.borrowBook(user, book2)

        val availableBooks = library.getAvailableBooks()

        assertEquals(2, availableBooks.size)
        assertTrue(book3 in availableBooks)
        assertTrue(book4 in availableBooks)
    }

    @Test
    fun `library shows books on loan correctly`() {
        librarySystem.borrowBook(user, book1)

        val booksOnLoan = library.getBooksOnLoan()

        assertEquals(1, booksOnLoan.size)
        assertEquals(book1, booksOnLoan.first())
    }

    @Test
    fun `loan is active when returnDate is null`() {
        librarySystem.borrowBook(user, book1)

        val loan = library.getLoans().first()

        assertTrue(loan.isActive())
    }

    @Test
    fun `loan becomes inactive after return`() {
        librarySystem.borrowBook(user, book1)

        val loan = library.getLoans().first()
        loan.returnDate = LocalDate.now()

        assertFalse(loan.isActive())
    }
}

