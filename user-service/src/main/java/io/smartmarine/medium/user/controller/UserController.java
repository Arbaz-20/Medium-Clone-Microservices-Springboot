package io.smartmarine.medium.user.controller;

import io.smartmarine.medium.common.dto.PageQuery;
import io.smartmarine.medium.common.dto.PageResponse;
import io.smartmarine.medium.common.security.SecurityUtils;
import io.smartmarine.medium.user.dto.ProfileResponse;
import io.smartmarine.medium.user.dto.UpdateProfileRequest;
import io.smartmarine.medium.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/{username}")
    public ResponseEntity<ProfileResponse> getUser(@PathVariable String username) {
        return ResponseEntity.ok(
            userService.getByUsername(username, SecurityUtils.currentUser().orElse(null))
        );
    }

    @GetMapping("/{username}/profile")
    public ResponseEntity<ProfileResponse> getProfile(@PathVariable String username) {
        return ResponseEntity.ok(
            userService.getByUsername(username, SecurityUtils.currentUser().orElse(null))
        );
    }

    @PutMapping("/me")
    public ResponseEntity<ProfileResponse> updateMyProfile(@Valid @RequestBody UpdateProfileRequest req) {
        return ResponseEntity.ok(userService.updateMyProfile(SecurityUtils.requireUser().userId(), req));
    }

    @PostMapping("/{username}/follow")
    public ResponseEntity<Void> follow(@PathVariable String username) {
        userService.follow(SecurityUtils.requireUser().userId(), username);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{username}/follow")
    public ResponseEntity<Void> unfollow(@PathVariable String username) {
        userService.unfollow(SecurityUtils.requireUser().userId(), username);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{username}/followers")
    public ResponseEntity<PageResponse<ProfileResponse>> followers(
        @PathVariable String username,
        @RequestParam(required = false) String q,
        @ModelAttribute PageQuery pageQuery
    ) {
        return ResponseEntity.ok(userService.followers(username, q, pageQuery));
    }

    @GetMapping("/{username}/following")
    public ResponseEntity<PageResponse<ProfileResponse>> following(
        @PathVariable String username,
        @RequestParam(required = false) String q,
        @ModelAttribute PageQuery pageQuery
    ) {
        return ResponseEntity.ok(userService.following(username, q, pageQuery));
    }

    @GetMapping("/me/following/ids")
    public ResponseEntity<List<UUID>> myFollowingIds() {
        return ResponseEntity.ok(userService.followingIds(SecurityUtils.requireUser().userId()));
    }
}
