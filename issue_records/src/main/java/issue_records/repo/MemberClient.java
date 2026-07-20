package issue_records.repo;

import issue_records.model.Member;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient("MEMBER-SERVICE")
public interface MemberClient {

    @GetMapping("/member/{id}")
    Member getMember(@PathVariable Long id);

    @PutMapping("/member/{id}/fine")
    void updateFine(@PathVariable Long id, @RequestParam double fine);
}
