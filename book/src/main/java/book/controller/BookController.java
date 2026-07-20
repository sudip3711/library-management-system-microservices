package book.controller;

import book.model.Book;
import book.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/book")
public class BookController {

    @Autowired
    private BookService bookService;


    @PostMapping("/add")
    public ResponseEntity<?> addBook(@RequestBody Book book) {
        try {
            Book savedBook = bookService.addBook(book);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedBook);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Book not added: " + e.getMessage());
        }
    }

    @PutMapping("/{isbn}")
    public ResponseEntity<?> updateBook(@RequestBody Book book,
                                        @PathVariable String isbn) {
        try {
            Book updatedBook = bookService.updateBook(isbn, book);
            return ResponseEntity.ok(updatedBook); // 200 OK
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage()); // 404 if book not found
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error updating book: " + e.getMessage());
        }
    }

    //deleteBook
    @DeleteMapping("/{isbn}")
    public ResponseEntity<String> deleteBook(@PathVariable String isbn) {
        return ResponseEntity.status(HttpStatus.OK).body(bookService.deleteBook(isbn));
    }

    //getAllBooks
    @GetMapping("/all")
    public ResponseEntity<List<Book>> getAllBooks() {
        return ResponseEntity.ok(bookService.getAllBooks());
    }

    //getAllIssuedBooks
    @GetMapping("/issued")
    public ResponseEntity<List<Book>> getAllIssuedBooks() {
            return ResponseEntity.ok(bookService.getAllIssuedBooks());
    }

    @GetMapping("/{isbn}")
    public ResponseEntity<Book> getBook(@PathVariable String isbn) {
        return ResponseEntity.status(HttpStatus.OK).body(bookService.getBook(isbn));
    }

    @PutMapping("/{isbn}/availability")
    public ResponseEntity<String> updateAvailability(@PathVariable String isbn,
                                                     @RequestParam boolean available) {

        return ResponseEntity.ok(bookService.updateAvailability(isbn, available));
    }
}
