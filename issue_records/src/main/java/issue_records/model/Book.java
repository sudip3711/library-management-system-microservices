package issue_records.model;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class Book {
    private Long id;

    private String title;
    private String author;

    private String isbn;

    private Boolean available = true;
}

