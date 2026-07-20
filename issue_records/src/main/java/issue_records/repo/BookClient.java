package issue_records.repo;

import issue_records.model.Book;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;


@FeignClient("BOOK-SERVICE")
public interface BookClient {

    @GetMapping("/book/{isbn}")
    Book getBook(@PathVariable String isbn);

    @PutMapping("/book/{isbn}/availability")
    void updateAvailability(@PathVariable String isbn,
                            @RequestParam boolean available);
}
