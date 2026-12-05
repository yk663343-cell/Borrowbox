package jar.controller;

import jar.model.BorrowRequest;
import jar.service.BorrowRequestService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/borrow")
public class BorrowRequestController {

    private final BorrowRequestService borrowRequestService;

    public BorrowRequestController(BorrowRequestService borrowRequestService) {
        this.borrowRequestService = borrowRequestService;
    }

    @PostMapping("/request")
    public ResponseEntity<?> createRequest(
            @RequestBody BorrowRequest request,
            HttpSession session) {

        String email = (String) session.getAttribute("userEmail");

        if (email == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please login first"));
        }

        request.setBorrowerEmail(email);

        return ResponseEntity.ok(
                borrowRequestService.createRequest(request)
        );
    }

    @GetMapping("/my-requests")
    public ResponseEntity<?> getMyRequests(HttpSession session) {

        String email = (String) session.getAttribute("userEmail");

        if (email == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please login first"));
        }

        List<BorrowRequest> requests =
                borrowRequestService.getRequestsByEmail(email);

        return ResponseEntity.ok(requests);
    }
}