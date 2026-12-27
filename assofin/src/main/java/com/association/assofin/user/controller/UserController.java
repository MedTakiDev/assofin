package com.association.assofin.user.controller;

import com.association.assofin.shared.security.permission.RequiresPermission;
import com.association.assofin.user.dto.request.CreateUserRequestDTO;
import com.association.assofin.user.dto.response.UserProfileResponseDTO;
import com.association.assofin.user.dto.response.UserResponseDTO;
import com.association.assofin.user.permissions.UserPermissions;
import com.association.assofin.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("users")
@RequiredArgsConstructor
@Tag(name = "users")
public class UserController {

    private final UserService userService;

    /**
     * Returns the profile of the authenticated user. Anonymous callers never get here: the security
     * filter chain answers 401 first.
     */
    @GetMapping("/me")
    public UserProfileResponseDTO getConnectedUserProfile(Authentication authentication) {
        return userService.getProfileByUsername(authentication.getName());
    }

    /**
     * Creates an account (step 1.6): 201 with the new user. 400 for an invalid body, 403 without
     * {@code user:create} or when the role grants more than the caller holds, 404 for an unknown
     * role, 409 when the email is taken. No {@code Location} header: there is no {@code GET
     * /users/{id}} to point to.
     */
    @Operation(summary = "Create an account")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @RequiresPermission(UserPermissions.Names.CREATE)
    public UserResponseDTO createUser(@RequestBody @Valid CreateUserRequestDTO request) {
        return userService.createUser(request);
    }
}
