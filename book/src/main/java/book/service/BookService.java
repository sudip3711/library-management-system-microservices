package book.service;

import book.model.Book;
import book.repo.BookRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BookService {

    @Autowired
    private BookRepo bookRepo;

    //addBook
    public Book addBook(Book book) {
        return bookRepo.save(book);
    }

    //updateBook
    public Book updateBook(String isbn, Book updatedBook) {

        Book existingBook = bookRepo.findByIsbn(isbn);

        if (existingBook == null) {
            throw new RuntimeException("Book not found with isbn " + isbn);
        }

        existingBook.setTitle(updatedBook.getTitle());
        existingBook.setAuthor(updatedBook.getAuthor());

        return bookRepo.save(existingBook);
    }

    //deleteBook
    public String deleteBook(String isbn) {
        try {
            Book book = bookRepo.findByIsbn(isbn);
            if (book != null && book.getAvailable()) {
                bookRepo.delete(book);
                return "Book with ISBN " + isbn + " deleted successfully";
            } else {
                return "Book not found with isbn " + isbn;
            }
        } catch (Exception e) {
            return "Error deleting book: " + e.getMessage();
        }
    }

    //getAllBooks
    public List<Book> getAllBooks() {
        return bookRepo.findAll();
    }

    //getAllIssuedBooks
    public List<Book> getAllIssuedBooks() {
        Optional<List<Book>> issuedBooks = bookRepo.AllIssueBook();
        if (issuedBooks.isPresent()) {
            return issuedBooks.get();
        } else {
            throw new RuntimeException("No issued books found");
        }
    }

    public Book getBook(String isbn) {
        return bookRepo.findByIsbn(isbn);
    }

    public String updateAvailability(String isbn, boolean available) {

        Book book = bookRepo.findByIsbn(isbn);

        if (book == null) {
            throw new RuntimeException("Book not found");
        }

        book.setAvailable(available);
        bookRepo.save(book);

        return "Book availability updated";
    }
}
