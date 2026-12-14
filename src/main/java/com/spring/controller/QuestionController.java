package com.spring.controller;

import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.spring.dto.UserDTO;
import com.spring.service.QuestionService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/classroom/question")
@RequiredArgsConstructor
public class QuestionController {

    private final QuestionService questionService;

    @PostMapping("/respond")
    public String respond(@RequestParam("assignmentId") Long assignmentId,
                          @RequestParam(value = "responseText", required = false) String responseText,
                          @RequestParam(value = "optionId", required = false) Long optionId,
                          HttpSession session) {
        UserDTO user = getLoggedInUser(session);
        if (user == null) {
            return "redirect:/login";
        }
        try {
            questionService.submitResponse(assignmentId, user.getUserId(), responseText, optionId);
        } catch (RuntimeException e) {
            return "redirect:/classroom/classwork?id=" + assignmentId + "&error=responseFailed";
        }
        return "redirect:/classroom/classwork?id=" + assignmentId + "&updated=1";
    }

    @PostMapping("/grade")
    public String grade(@RequestParam("assignmentId") Long assignmentId,
                        @RequestParam("responseId") Long responseId,
                        @RequestParam(value = "grade", required = false) Integer grade,
                        @RequestParam(value = "feedback", required = false) String feedback,
                        HttpSession session) {
        UserDTO user = getLoggedInUser(session);
        if (user == null) {
            return "redirect:/login";
        }
        try {
            questionService.gradeResponse(responseId, user.getUserId(), grade, feedback);
        } catch (RuntimeException e) {
            return "redirect:/classroom/classwork?id=" + assignmentId + "&error=gradeFailed";
        }
        return "redirect:/classroom/classwork?id=" + assignmentId + "&updated=1";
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
