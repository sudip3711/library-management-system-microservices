package issue_records.repo;

import issue_records.model.IssueRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IssueRepo extends JpaRepository<IssueRecord,Long> {

    IssueRecord findByIsbns(String isbn);

    List<IssueRecord> findByMemberId(Long memberId);
}
