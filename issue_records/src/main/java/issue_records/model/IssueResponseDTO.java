package issue_records.model;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class IssueResponseDTO {
    private Long issueId;
    private Object member;
    private List<Object> books;

    private LocalDate issueDate;
    private LocalDate returnDate;
}
