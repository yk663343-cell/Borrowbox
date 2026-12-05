package jar.controller;

import jar.model.User;
import jar.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public String register(@RequestBody User user) {
        return userService.registerUser(user);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody User user,
            HttpSession session) {

        User authenticatedUser = userService.authenticateUser(
                user.getEmail(),
                user.getPassword()
        );

        if (authenticatedUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid email or password"));
        }

        session.setAttribute("userId", authenticatedUser.getId());
        session.setAttribute("userEmail", authenticatedUser.getEmail());
        session.setAttribute("userRole", authenticatedUser.getRole());

        return ResponseEntity.ok(Map.of(
                "message", "Login successful!",
                "name", authenticatedUser.getName(),
                "email", authenticatedUser.getEmail(),
                "role", authenticatedUser.getRole()
        ));
    }

    @GetMapping("/me")
    public ResponseEntity<?> getProfile(HttpSession session) {

        String email = (String) session.getAttribute("userEmail");

        if (email == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please login first"));
        }

        User user = userService.getUserByEmail(email);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "User not found"));
        }

        return ResponseEntity.ok(Map.of(
                "name", user.getName(),
                "email", user.getEmail(),
                "role", user.getRole()
        ));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {
        session.invalidate();

        return ResponseEntity.ok(
                Map.of("message", "Logout successful!")
        );
    }
}