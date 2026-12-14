package com.spring.controller;

import javax.servlet.http.HttpSession;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.http.CacheControl;
import org.springframework.web.bind.annotation.ResponseBody;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.spring.dto.UserDTO;
import com.spring.service.ClassroomService;
import com.spring.service.NotificationService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/classroom/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    private final ClassroomService classroomService;

    @GetMapping
    public String list(HttpSession session, Model model) {
        UserDTO user = getLoggedInUser(session);
        if (user == null) {
            return "redirect:/login";
        }
        model.addAttribute("user", user);
        model.addAttribute("classrooms", classroomService.getClassesForUser(user.getUserId()));
        model.addAttribute("notifications", notificationService.listForUser(user.getUserId(), 100));
        model.addAttribute("unreadCount", notificationService.unreadCount(user.getUserId()));
        return "notifications";
    }

    @PostMapping("/read")
    public String markRead(@RequestParam("notificationId") Long notificationId, HttpSession session) {
        UserDTO user = getLoggedInUser(session);
        if (user == null) {
            return "redirect:/login";
        }
        notificationService.markRead(notificationId, user.getUserId());
        return "redirect:/classroom/notifications";
    }

    @PostMapping("/read-all")
    public String markAllRead(HttpSession session) {
        UserDTO user = getLoggedInUser(session);
        if (user == null) {
            return "redirect:/login";
        }
        notificationService.markAllRead(user.getUserId());
        return "redirect:/classroom/notifications";
    }

    @GetMapping("/api")
    @ResponseBody
    public ResponseEntity<?> api(HttpSession session) {
        UserDTO user = getLoggedInUser(session);
        if (user == null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(Map.of(
            "notifications", notificationService.listForUser(user.getUserId(), 100),
            "unreadCount", notificationService.unreadCount(user.getUserId())));
    }

    @PostMapping("/api/read")
    @ResponseBody
    public ResponseEntity<?> apiRead(@RequestParam("notificationId") Long id, HttpSession session) {
        UserDTO user = getLoggedInUser(session);
        if (user == null) return ResponseEntity.status(401).build();
        notificationService.markRead(id, user.getUserId());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/read-all")
    @ResponseBody
    public ResponseEntity<?> apiReadAll(HttpSession session) {
        UserDTO user = getLoggedInUser(session);
        if (user == null) return ResponseEntity.status(401).build();
        notificationService.markAllRead(user.getUserId());
        return ResponseEntity.noContent().build();
    }

    private UserDTO getLoggedInUser(HttpSession session) {
        Object value = session.getAttribute("loggedInUser");
        if (value instanceof UserDTO) {
            return (UserDTO) value;
        }
        if (value != null) {
            session.invalidate();
        }
        return null;
    }
}




