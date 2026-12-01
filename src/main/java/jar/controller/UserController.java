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
                "role", authenticatedUser.getRole()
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