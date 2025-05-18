package baas.auth.controller;

import baas.auth.dto.UserCreateRequest;
import baas.auth.dto.UserResponse;
import baas.auth.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Validated
public class UserController {

    private final UserService userService;

    @PostMapping
    public ResponseEntity<UserResponse> createUser(
            @RequestBody @Valid UserCreateRequest req) {
        UserResponse created = userService.createUser(req);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(created);
    }

    @GetMapping("/{username}")
    public ResponseEntity<UserResponse> getUser(
            @PathVariable String username) {
        return ResponseEntity.ok(userService.getByUsername(username));
    }
}
