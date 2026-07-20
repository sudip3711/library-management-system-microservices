package book.repo;

import book.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookRepo extends JpaRepository<Book, Long> {
    Book findByIsbn(String isbn);

    @Query("SELECT b FROM Book b WHERE b.available = false")
    Optional<List<Book>> AllIssueBook();
}
