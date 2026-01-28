package in.co.princesingh.athlyx.auth.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import in.co.princesingh.athlyx.auth.repository.UserRepository;

@RestController
@RequestMapping("/auth")
public class AuthValidationController {

    private final UserRepository users;

    public AuthValidationController(UserRepository users) {
        this.users = users;
    }

    @GetMapping("/check-username")
    public Map<String, Boolean> checkUsername(@RequestParam String username) {
        boolean exists = users.existsByUsername(username);
        return Map.of("exists", exists);
    }

    @GetMapping("/check-email")
    public Map<String, Boolean> checkEmail(@RequestParam String email) {
        boolean exists = users.existsByEmail(email);
        return Map.of("exists", exists);
    }
}
