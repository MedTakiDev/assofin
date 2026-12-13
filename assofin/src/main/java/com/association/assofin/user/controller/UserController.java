package com.association.assofin.user.controller;


import com.association.assofin.user.service.UserService;
import com.association.assofin.user.dto.response.UserProfileResponseDTO;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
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
    public ResponseEntity<UserProfileResponseDTO> getConnectedUserProfile(Authentication authentication) {
        String username = authentication.getName();
        UserProfileResponseDTO profile = userService.getProfileByUsername(username);
        return ResponseEntity.ok(profile);
    }


}
