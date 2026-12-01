package jar.controller;

import jar.model.BorrowRequest;
import jar.service.BorrowRequestService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/borrow")
public class BorrowRequestController {

    private final BorrowRequestService borrowRequestService;

    public BorrowRequestController(BorrowRequestService borrowRequestService) {
        this.borrowRequestService = borrowRequestService;
    }

    @PostMapping("/request")
    public BorrowRequest createRequest(@RequestBody BorrowRequest request) {
        return borrowRequestService.createRequest(request);
    }

    @GetMapping("/my-requests")
    public List<BorrowRequest> getMyRequests(@RequestParam String email) {
        return borrowRequestService.getRequestsByEmail(email);
    }
}