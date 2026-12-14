package com.spring.controller;

import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.spring.dto.QuizQuestionForm;
import com.spring.dto.UserDTO;
import com.spring.service.QuizService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/classroom/quiz")
@RequiredArgsConstructor
public class QuizController {

    private final QuizService quizService;

    @PostMapping("/question/add")
    public String addQuestion(@RequestParam("assignmentId") Long assignmentId,
                              @ModelAttribute QuizQuestionForm form,
                              HttpSession session) {
        UserDTO user = getLoggedInUser(session);
        if (user == null) {
            return "redirect:/login";
        }
        try {
            quizService.addQuestion(assignmentId, form, user.getUserId());
        } catch (RuntimeException e) {
            return "redirect:/classroom/classwork?id=" + assignmentId + "&error=questionFailed";
        }
        return "redirect:/classroom/classwork?id=" + assignmentId + "&updated=1";
    }

    @PostMapping("/question/update")
    public String updateQuestion(@RequestParam("assignmentId") Long assignmentId,
                                 @RequestParam("questionId") Long questionId,
                                 @ModelAttribute QuizQuestionForm form,
                                 HttpSession session) {
        UserDTO user = getLoggedInUser(session);
        if (user == null) {
            return "redirect:/login";
        }
        form.setQuestionId(questionId);
        try {
            quizService.updateQuestion(questionId, form, user.getUserId());
        } catch (RuntimeException e) {
            return "redirect:/classroom/classwork?id=" + assignmentId + "&error=questionFailed";
        }
        return "redirect:/classroom/classwork?id=" + assignmentId + "&updated=1";
    }

    @PostMapping("/question/delete")
    public String deleteQuestion(@RequestParam("assignmentId") Long assignmentId,
                                 @RequestParam("questionId") Long questionId,
                                 HttpSession session) {
        UserDTO user = getLoggedInUser(session);
        if (user == null) {
            return "redirect:/login";
        }
        try {
            quizService.deleteQuestion(questionId, user.getUserId());
        } catch (RuntimeException ignored) {
            // best effort
        }
        return "redirect:/classroom/classwork?id=" + assignmentId + "&updated=1";
    }

    @PostMapping("/submit")
    public String submit(@RequestParam("assignmentId") Long assignmentId,
                         HttpServletRequest request,
                         HttpSession session) {
        UserDTO user = getLoggedInUser(session);
        if (user == null) {
            return "redirect:/login";
        }
        Map<Long, String> answers = new HashMap<>();
        Map<Long, Long> options = new HashMap<>();
        for (Map.Entry<String, String[]> entry : request.getParameterMap().entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue() == null || entry.getValue().length == 0
                    ? null : entry.getValue()[0];
            if (value == null || value.isBlank()) {
                continue;
            }
            try {
                if (key.startsWith("answer_")) {
                    answers.put(Long.parseLong(key.substring("answer_".length())), value);
                } else if (key.startsWith("option_")) {
                    options.put(Long.parseLong(key.substring("option_".length())), Long.parseLong(value));
                }
            } catch (NumberFormatException ignored) {
                // ignore malformed fields
            }
        }
        try {
            quizService.submitAttempt(assignmentId, user.getUserId(), answers, options);
        } catch (RuntimeException e) {
            return "redirect:/classroom/classwork?id=" + assignmentId + "&error=quizSubmitFailed";
        }
        return "redirect:/classroom/classwork?id=" + assignmentId + "&updated=1";
    }

    @PostMapping("/grade-answer")
    public String gradeAnswer(@RequestParam("assignmentId") Long assignmentId,
                              @RequestParam("answerId") Long answerId,
                              @RequestParam(value = "points", required = false) Integer points,
                              @RequestParam(value = "feedback", required = false) String feedback,
                              HttpSession session) {
        UserDTO user = getLoggedInUser(session);
        if (user == null) {
            return "redirect:/login";
        }
        try {
            quizService.gradeAnswer(answerId, user.getUserId(), points, feedback);
        } catch (RuntimeException e) {
            return "redirect:/classroom/classwork?id=" + assignmentId + "&error=gradeFailed";
        }
        return "redirect:/classroom/classwork?id=" + assignmentId + "&updated=1";
    }

    @PostMapping("/return")
    public String returnAttempt(@RequestParam("assignmentId") Long assignmentId,
                                @RequestParam("attemptId") Long attemptId,
                                @RequestParam(value = "score", required = false) Integer score,
                                @RequestParam(value = "feedback", required = false) String feedback,
                                HttpSession session) {
        UserDTO user = getLoggedInUser(session);
        if (user == null) {
            return "redirect:/login";
        }
        try {
            quizService.returnAttempt(attemptId, user.getUserId(), score, feedback);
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
