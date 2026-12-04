package jar.controller;


import jar.repository.UserRepository;
import jar.repository.ItemRepository;
import jar.repository.BorrowRequestRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserRepository userRepository;
    private final ItemRepository itemRepository;
    private final BorrowRequestRepository borrowRequestRepository;

    public AdminController(
            UserRepository userRepository,
            ItemRepository itemRepository,
            BorrowRequestRepository borrowRequestRepository) {

        this.userRepository = userRepository;
        this.itemRepository = itemRepository;
        this.borrowRequestRepository = borrowRequestRepository;
    }

    private boolean isAdmin(HttpSession session) {
        String role = (String) session.getAttribute("userRole");
        return "ADMIN".equals(role);
    }

    @GetMapping("/dashboard")
    public ResponseEntity<?> adminDashboard(HttpSession session) {

        if (!isAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        return ResponseEntity.ok(Map.of(
                "message", "Welcome to the Admin Dashboard!",
                "totalUsers", userRepository.count(),
                "totalItems", itemRepository.count(),
                "totalRequests", borrowRequestRepository.count()
        ));
    }

    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers(HttpSession session) {

        if (!isAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        List<Map<String, Object>> users = userRepository.findAll()
                .stream()
                .map(user -> Map.<String, Object>of(
                        "id", user.getId(),
                        "name", user.getName(),
                        "email", user.getEmail(),
                        "role", user.getRole()
                ))
                .toList();

        return ResponseEntity.ok(users);
    }

    @GetMapping("/items")
    public ResponseEntity<?> getAllItems(HttpSession session) {

        if (!isAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        return ResponseEntity.ok(itemRepository.findAll());
    }

    @GetMapping("/requests")
    public ResponseEntity<?> getAllRequests(HttpSession session) {

        if (!isAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        return ResponseEntity.ok(borrowRequestRepository.findAll());
    }

    @PatchMapping("/requests/{id}/status")
    public ResponseEntity<?> updateRequestStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body,
            HttpSession session) {

        if (!isAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        String status = body.get("status");

        if (!"Approved".equals(status) && !"Rejected".equals(status)) {
            return ResponseEntity.badRequest().body("Invalid status");
        }

        return borrowRequestRepository.findById(id)
                .map(request -> {
                    request.setStatus(status);
                    borrowRequestRepository.save(request);
                    return ResponseEntity.ok(request);
                })
                .orElse(ResponseEntity.notFound().build());
    }
}