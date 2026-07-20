package issue_records.model;

import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
public class Member {

    private Long id;

    private String name;
    private String email;
    private String phone;

    private double fineAmount = 0.0;

}
