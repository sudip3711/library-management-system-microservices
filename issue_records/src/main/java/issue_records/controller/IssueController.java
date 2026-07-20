package issue_records.controller;


import issue_records.model.IssueRecord;
import issue_records.model.IssueResponseDTO;
import issue_records.service.IssueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/issue")
public class IssueController {

    @Autowired
    private IssueService issueService;

    @PostMapping("/add")
    public ResponseEntity<String> issueBook(@RequestBody IssueRecord req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(issueService.issueBook(req));
    }

    @PostMapping("/return")
    public ResponseEntity<String> returnBooks(@RequestBody List<String> isbns) {
        return ResponseEntity.ok(issueService.returnBooks(isbns));
    }

    @GetMapping("/fine/{isbn}")
    public ResponseEntity<Double> fine(@PathVariable String isbn) {
        return ResponseEntity.ok(issueService.calculateFineUsingIsbn(isbn));
    }

    @GetMapping("/{memberId}")
    public ResponseEntity<List<IssueResponseDTO>> findIssueRecord(@PathVariable Long memberId){
        return ResponseEntity.ok(issueService.findIssueRecord(memberId));
    }

}
