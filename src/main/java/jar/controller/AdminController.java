package jar.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @GetMapping("/dashboard")
    public ResponseEntity<?> adminDashboard(HttpSession session) {

        String role = (String) session.getAttribute("userRole");

        if (role == null || !role.equals("ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Access denied! Admin only."));
        }

        return ResponseEntity.ok(
                Map.of("message", "Welcome to the Admin Dashboard!")
        );
    }
}