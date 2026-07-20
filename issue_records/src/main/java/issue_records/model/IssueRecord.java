package issue_records.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;


@Entity
@Data
@NoArgsConstructor
public class IssueRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long memberId; // only store ID

    @ElementCollection
    private List<String> isbns; // or List<String> if multiple

    private LocalDate issueDate;
    private LocalDate returnDate;
}