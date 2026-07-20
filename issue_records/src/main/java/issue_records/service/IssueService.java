package issue_records.service;

import issue_records.model.Book;
import issue_records.model.IssueRecord;
import issue_records.model.IssueResponseDTO;
import issue_records.model.Member;
import issue_records.repo.BookClient;
import issue_records.repo.IssueRepo;
import issue_records.repo.MemberClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class IssueService {

    @Autowired
    private IssueRepo issueRepo;

    @Autowired
    private BookClient bookClient;

    @Autowired
    private MemberClient memberClient;

    // ================= COMMON FINE =================
    private double calculateFine(LocalDate returnDate) {

        LocalDate currentDate = LocalDate.now();

        if (returnDate != null && currentDate.isAfter(returnDate)) {
            long daysLate = java.time.temporal.ChronoUnit
                    .DAYS.between(returnDate, currentDate);

            return daysLate * 10;
        }

        return 0.0;
    }

    // ================= ISSUE BOOK =================
//    public String issueBook(IssueRecord req) {
//
//        // Validate Member
//        if (req.getMemberId() == null) {
//            return "Member ID missing";
//        }
//
//        Member member = memberClient.getMember(req.getMemberId());
//
//        if (member.getFineAmount() > 0) {
//            return "Pending fine ₹" + member.getFineAmount();
//        }
//
//        // Validate Books
//        if (req.getIsbns() == null || req.getIsbns().isEmpty()) {
//            return "No books selected";
//        }
//
//        if (req.getIsbns().size() > 5) {
//            return "Cannot issue more than 5 books";
//        }
//
//        // Check each book
//        for (String isbn : req.getIsbns()) {
//
//            Book book = bookClient.getBook(isbn);
//
//            if (!book.getAvailable()) {
//                return "Book already issued: " + isbn;
//            }
//
//            // mark unavailable
//            bookClient.updateAvailability(isbn, false);
//        }
//
//        req.setIssueDate(LocalDate.now());
//        req.setReturnDate(LocalDate.now().plusDays(10));
//
//        issueRepo.save(req);
//
//        return "Books issued successfully";
//    }

    // RETURN BOOK
//    public String returnBook(String isbn) {
//
//        // find issue by isbn
//        IssueRecord issue = issueRepo.findByIsbns(isbn);
//
//        if (issue == null) {
//            return "Issue not found";
//        }
//
//        double fine = calculateFine(issue.getReturnDate());
//
//        // update book
//        bookClient.updateAvailability(isbn, true);
//
//        // update member fine
//        if (fine > 0) {
//            Member member = memberClient.getMember(issue.getMemberId());
//            double newFine = member.getFineAmount() + fine;
//
//            memberClient.updateFine(issue.getMemberId(), newFine);
//        }
//
//        // remove isbn from list
//        issue.getIsbns().remove(isbn);
//
//        if (issue.getIsbns().isEmpty()) {
//            issueRepo.delete(issue);
//        } else {
//            issueRepo.save(issue);
//        }
//
//        return "Book returned successfully. Fine ₹: " + fine;
//    }



    public String issueBook(IssueRecord req) {

        // Validate Member
        if (req.getMemberId() == null) {
            return "Member ID missing";
        }

        Member member = memberClient.getMember(req.getMemberId());

        if (member == null) {
            return "Member not found";
        }
        if (member.getFineAmount() > 0) {
            return "Pending fine ₹" + member.getFineAmount();
        }

        // Check previous records fine
        List<IssueRecord> oldIssues = issueRepo.findByMemberId(req.getMemberId());

        double totalFine = 0;

        for (IssueRecord issue : oldIssues) {

            if (issue.getIsbns() != null && !issue.getIsbns().isEmpty()) {
                double fine = calculateFine(issue.getReturnDate());
                totalFine += fine;
            }
        }

        if (totalFine > 0) {
            return "Pending fine ₹" + totalFine + ". Please clear dues first.";
        }

        // Validate Books
        if (req.getIsbns() == null || req.getIsbns().isEmpty()) {
            return "No books selected";
        }

        if (req.getIsbns().size() > 5) {
            return "Cannot issue more than 5 books";
        }

        // Check each book
        for (String isbn : req.getIsbns()) {

            Book book = bookClient.getBook(isbn);

            if (!book.getAvailable()) {
                return "Book already issued: " + isbn;
            }

            // mark unavailable
            bookClient.updateAvailability(isbn, false);
        }

        req.setIssueDate(LocalDate.now());
        req.setReturnDate(LocalDate.now().plusDays(10));

        issueRepo.save(req);

        return "Books issued successfully";
    }


    //FINE USING ISBN
    public Double calculateFineUsingIsbn(String isbn) {

        IssueRecord issue = issueRepo.findByIsbns(isbn);

        if (issue == null) {
            throw new RuntimeException("Issue not found");
        }

        return calculateFine(issue.getReturnDate());
    }

    // ================= PAY FINE =================
    public String payFine(Long memberId, double amount) {

        Member member = memberClient.getMember(memberId);

        double fine = member.getFineAmount();

        if (amount > fine) {
            return "Amount exceeds fine";
        }

        double remaining = fine - amount;

        memberClient.updateFine(memberId, remaining);

        return "Remaining fine ₹: " + remaining;
    }

    public List<IssueResponseDTO> findIssueRecord(Long memberId) {

        //Get all issue records of member
        List<IssueRecord> issues = issueRepo.findByMemberId(memberId);

        if (issues.isEmpty()) {
            return null;
        }

        //Call Member Service (ONLY ONCE)
        Object member = memberClient.getMember(memberId);

        List<IssueResponseDTO> responseList = new ArrayList<>();

        for (IssueRecord issue : issues) {

            List<Object> books = new ArrayList<>();

            //Call Book Service for each ISBN
            for (String isbn : issue.getIsbns()) {
                books.add(bookClient.getBook(isbn));
            }

            IssueResponseDTO dto = new IssueResponseDTO();
            dto.setIssueId(issue.getId());
            dto.setMember(member);
            dto.setBooks(books);
            dto.setIssueDate(issue.getIssueDate());
            dto.setReturnDate(issue.getReturnDate());

            responseList.add(dto);
        }

        return responseList;
    }

    public String returnBooks(List<String> isbns) {

        if (isbns == null || isbns.isEmpty()) {
            return "No books provided";
        }

        StringBuilder result = new StringBuilder();

        for (String isbn : isbns) {

            // find issue by isbn
            IssueRecord issue = issueRepo.findByIsbns(isbn);

            if (issue == null) {
                result.append("Issue not found: ").append(isbn).append("\n");
                continue;
            }

            // check already returned
            if (!issue.getIsbns().contains(isbn)) {
                result.append("Already returned: ").append(isbn).append("\n");
                continue;
            }

            // 🔥 calculate fine
            double fine = calculateFine(issue.getReturnDate());

            // 🔥 update book availability
            bookClient.updateAvailability(isbn, true);

            // 🔥 update member fine
            if (fine > 0) {
                Member member = memberClient.getMember(issue.getMemberId());

                if (member != null) {
                    double newFine = member.getFineAmount() + fine;
                    memberClient.updateFine(issue.getMemberId(), newFine);
                } else {
                    result.append("Member not found for ISBN: ").append(isbn).append("\n");
                    continue;
                }
            }

            // 🔥 remove isbn from issue list
            issue.getIsbns().remove(isbn);

            // 🔥 delete or update record
            if (issue.getIsbns().isEmpty()) {
                issueRepo.delete(issue);
            } else {
                issueRepo.save(issue);
            }

            result.append("Returned: ").append(isbn)
                    .append(" | Fine ₹: ").append(fine).append("\n");
        }

        return result.toString();
    }
}
