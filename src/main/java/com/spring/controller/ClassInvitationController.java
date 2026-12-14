package com.spring.controller;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.spring.dto.UserDTO;
import com.spring.dto.ClassInvitationDTO;

import com.spring.service.ClassInvitationService;
import com.spring.service.InvitationUserSearchService;

@Controller
@RequestMapping("/classroom/invitations")
public class ClassInvitationController {

    @Autowired
    private ClassInvitationService invitationService;

    @Autowired
    private InvitationUserSearchService searchService;

    @GetMapping("/search")
    @ResponseBody
    public List<Map<String, Object>> searchUsers(

            @RequestParam("classroomId")
            Long classroomId,

            @RequestParam("keyword")
            String keyword,

            HttpSession session) {

        Long userId = requireLogin(session);

        return searchService.searchUsers(
                classroomId,
                userId,
                keyword);
    }



    @PostMapping("/send")
    @ResponseBody
    public Map<String, Object> sendInvitation(

            @RequestParam("classroomId")
            Long classroomId,

            @RequestParam("studentIds")
            List<Long> studentIds,

            HttpSession session) {

        Long teacherId = requireLogin(session);

        invitationService.inviteStudents(
                classroomId,
                teacherId,
                studentIds);

        return success(
                "Invitation request processed successfully.");
    }


    @GetMapping("/classroom/{classroomId}")
    @ResponseBody
    public List<ClassInvitationDTO>
            getClassroomInvitations(

            @PathVariable("classroomId")
            Long classroomId,

            HttpSession session) {

        Long teacherId = requireLogin(session);

        return invitationService
                .getClassroomInvitations(
                        classroomId,
                        teacherId);
    }


    @GetMapping("/pending")
    @ResponseBody
    public List<ClassInvitationDTO>
            getPendingInvitations(

            HttpSession session) {

        Long userId = requireLogin(session);

        return invitationService
                .getPendingInvitations(userId);
    }



    @PostMapping("/accept")
    @ResponseBody
    public Map<String, Object> acceptInvitation(

            @RequestParam("invitationId")
            Integer invitationId,

            HttpSession session) {

        Long userId = requireLogin(session);

        invitationService.acceptInvitation(
                invitationId,
                userId);

        return success(
                "You have joined the classroom.");
    }


    @PostMapping("/decline")
    @ResponseBody
    public Map<String, Object> declineInvitation(

            @RequestParam("invitationId")
            Integer invitationId,

            HttpSession session) {

        Long userId = requireLogin(session);

        invitationService.declineInvitation(
                invitationId,
                userId);

        return success("Invitation declined.");
    }



    @PostMapping("/cancel")
    @ResponseBody
    public Map<String, Object> cancelInvitation(

            @RequestParam("invitationId")
            Integer invitationId,

            HttpSession session) {

        Long teacherId = requireLogin(session);

        invitationService.cancelInvitation(
                invitationId,
                teacherId);

        return success("Invitation cancelled.");
    }


    private Long requireLogin(HttpSession session) {

        UserDTO user = (UserDTO)
                session.getAttribute("loggedInUser");

        if (user == null || user.getUserId() == null) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Please login first.");
        }

        return user.getUserId();
    }

    private Map<String, Object> success(
            String message) {

        Map<String, Object> result =
                new LinkedHashMap<>();

        result.put("success", true);
        result.put("message", message);

        return result;
    }



    private ResponseEntity<Map<String, Object>>
            errorResponse(
                    HttpStatus status,
                    String message) {

        Map<String, Object> result =
                new LinkedHashMap<>();

        result.put("success", false);
        result.put("message", message);

        return ResponseEntity
                .status(status)
                .body(result);
    }


    @ExceptionHandler(SecurityException.class)
    @ResponseBody
    public ResponseEntity<Map<String, Object>>
            handleSecurityException(
                    SecurityException e) {

        return errorResponse(
                HttpStatus.FORBIDDEN,
                e.getMessage());
    }



    @ExceptionHandler({
            IllegalArgumentException.class,
            IllegalStateException.class
    })
    @ResponseBody
    public ResponseEntity<Map<String, Object>>
            handleValidationException(
                    RuntimeException e) {

        return errorResponse(
                HttpStatus.BAD_REQUEST,
                e.getMessage());
    }



    @ExceptionHandler(ResponseStatusException.class)
    @ResponseBody
    public ResponseEntity<Map<String, Object>>
            handleResponseStatusException(
                    ResponseStatusException e) {

        return errorResponse(
                e.getStatus(),
                e.getReason());
    }
}