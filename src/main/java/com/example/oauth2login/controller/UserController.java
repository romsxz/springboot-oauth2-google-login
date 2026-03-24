package com.example.oauth2login.controller;

import com.example.oauth2login.dto.ApiResponse;
import com.example.oauth2login.dto.UserDto;
import com.example.oauth2login.security.CurrentUser;
import com.example.oauth2login.security.UserPrincipal;
import com.example.oauth2login.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User profile and management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @Operation(
        summary = "Get Current User Profile",
        description = "Returns the profile of the currently authenticated Google user."
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "User profile returned"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Not authenticated — login with Google first"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<ApiResponse<UserDto>> getCurrentUser(
            @Parameter(hidden = true) @CurrentUser UserPrincipal currentUser) {
        UserDto userDto = userService.getUserById(currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success(userDto));
    }

    @GetMapping("/{id}")
    @Operation(
        summary = "Get User by ID",
        description = "Fetches a specific user by their ID."
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "User found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Not authenticated"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<ApiResponse<UserDto>> getUserById(@PathVariable Long id) {
        UserDto userDto = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.success(userDto));
    }

    @GetMapping
    @Operation(
        summary = "List All Users",
        description = "Returns all registered users. Requires Google login."
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "User list returned"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Not authenticated — login with Google first")
    })
    public ResponseEntity<ApiResponse<List<UserDto>>> getAllUsers() {
        List<UserDto> users = userService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success(
                "Found " + users.size() + " users", users));
    }

    @GetMapping("/stats")
    @Operation(
        summary = "Get User Statistics",
        description = "Returns total user count. Requires Google login."
    )
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUserStats() {
        long totalUsers = userService.getTotalUserCount();
        return ResponseEntity.ok(ApiResponse.success(
                Map.of("totalUsers", totalUsers)
        ));
    }
}
