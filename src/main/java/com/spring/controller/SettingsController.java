package com.spring.controller;

import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpSession;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.spring.dto.UserDTO;
import com.spring.service.UserService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/classroom/settings")
@RequiredArgsConstructor
public class SettingsController {

    private final UserService userService;

    private static final String SETTINGS =
        "redirect:/classroom/dashboard?page=settings";

    private final Path uploadDir = Paths.get(
        System.getProperty("user.home"),
        ".googleclassroom",
        "profiles"
    );

    @GetMapping
    public String settings() {
        return SETTINGS;
    }

    @PostMapping("/profile")
    public String updateProfile(
            @RequestParam("fullName") String fullName,
            HttpSession session) {

        UserDTO user = currentUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        try {

            userService.updateProfile(
                user.getUserId(), fullName
            );

            refreshSession(session, user.getUserId());

            return SETTINGS + "&success=profile";

        } catch (IllegalArgumentException e) {

            return SETTINGS + "&settingsError=name";
        }
    }

    @PostMapping("/password")
    public String changePassword(
            @RequestParam("currentPassword")
            String currentPassword,

            @RequestParam("newPassword")
            String newPassword,

            @RequestParam("confirmPassword")
            String confirmPassword,

            HttpSession session) {

        UserDTO user = currentUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        if (!newPassword.equals(confirmPassword)) {
            return SETTINGS + "&settingsError=mismatch";
        }

        boolean updated = userService.changePassword(
            user.getUserId(),
            currentPassword,
            newPassword
        );

        if (updated) {
            refreshSession(session, user.getUserId());
        }

        return updated
            ? SETTINGS + "&success=password"
            : SETTINGS + "&settingsError=password";
    }

    @PostMapping("/notification")
    public String updateNotification(
            @RequestParam(
                value = "enabled",
                defaultValue = "false"
            ) boolean enabled,

            HttpSession session) {

        UserDTO user = currentUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        userService.updateNotification(
            user.getUserId(), enabled
        );

        refreshSession(session, user.getUserId());

        return SETTINGS + "&success=notification";
    }

    @PostMapping("/picture")
    public String updatePicture(
            @RequestParam("file") MultipartFile file,
            HttpSession session) {

        UserDTO user = currentUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        if (file.isEmpty() ||
            file.getSize() > 5 * 1024 * 1024) {

            return SETTINGS + "&settingsError=picture";
        }

        try {

            BufferedImage image;

            try (var input = file.getInputStream()) {
                image = ImageIO.read(input);
            }

            if (image == null ||
                image.getWidth() > 4096 ||
                image.getHeight() > 4096) {

                return SETTINGS + "&settingsError=picture";
            }

            Files.createDirectories(uploadDir);

            String filename =
                UUID.randomUUID().toString() + ".png";

            Path target = uploadDir.resolve(filename);

            if (!ImageIO.write(
                    image, "png", target.toFile())) {

                return SETTINGS + "&settingsError=picture";
            }

            userService.updateProfilePicture(
                user.getUserId(), filename
            );

            refreshSession(session, user.getUserId());

            return SETTINGS + "&success=picture";

        } catch (Exception e) {

            return SETTINGS + "&settingsError=picture";
        }
    }

    @GetMapping("/picture")
    public ResponseEntity<Resource> profilePicture(
            HttpSession session) {

        UserDTO user = currentUser(session);

        if (user == null) {
            return ResponseEntity.status(401).build();
        }

        UserDTO freshUser =
            userService.getUserById(user.getUserId());

        if (freshUser == null ||
            freshUser.getProfilePicture() == null) {

            return ResponseEntity.notFound().build();
        }

        try {

            String filename = freshUser.getProfilePicture();

            if (!filename.matches("[a-f0-9-]{36}\\.png")) {
                return ResponseEntity.notFound().build();
            }

            Path path = uploadDir.resolve(filename);

            Resource resource =
                new UrlResource(path.toUri());

            if (!resource.exists()) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .body(resource);

        } catch (Exception e) {

            return ResponseEntity.notFound().build();
        }
    }

    private UserDTO currentUser(HttpSession session) {

        return (UserDTO) session.getAttribute(
            "loggedInUser"
        );
    }

    private void refreshSession(
            HttpSession session, Long userId) {

        session.setAttribute(
            "loggedInUser",
            userService.getUserById(userId)
        );
    }
}




