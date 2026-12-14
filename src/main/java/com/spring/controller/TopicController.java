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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.spring.dto.TopicDTO;
import com.spring.dto.UserDTO;
import com.spring.service.TopicService;

@Controller
@RequestMapping("/classroom/topic")
public class TopicController {

    @Autowired
    private TopicService topicService;

   

    @PostMapping("/create")
    public String createTopic(
            @RequestParam("classroomId") Long classroomId,
            @RequestParam("topicName") String topicName,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Long userId = getLoginUserId(session);

        if (userId == null) {
            return "redirect:/login";
        }

        try {

            TopicDTO dto = new TopicDTO();
            dto.setClassroomId(classroomId);
            dto.setTopicName(topicName);

            topicService.createTopic(dto, userId);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Topic created successfully.");

        } catch (IllegalArgumentException | SecurityException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
        }

        return redirectToClasswork(classroomId);
    }

  

    @PostMapping("/api/create")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> createTopicAjax(
            @RequestParam("classroomId") Long classroomId,
            @RequestParam("topicName") String topicName,
            HttpSession session) {

        Map<String, Object> response = new LinkedHashMap<>();

        Long userId = getLoginUserId(session);

        if (userId == null) {

            response.put("success", false);
            response.put("message", "Please login first.");

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(response);
        }

        try {

            TopicDTO dto = new TopicDTO();
            dto.setClassroomId(classroomId);
            dto.setTopicName(topicName);

            Long topicId = topicService.createTopic(dto, userId);

            TopicDTO savedTopic =
                    topicService.getTopicById(topicId, userId);

            response.put("success", true);
            response.put("message", "Topic created successfully.");
            response.put("topicId", savedTopic.getTopicId());
            response.put("topicName", savedTopic.getTopicName());
            response.put("classroomId", savedTopic.getClassroomId());

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(response);

        } catch (SecurityException e) {

            response.put("success", false);
            response.put("message", e.getMessage());

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(response);

        } catch (IllegalArgumentException e) {

            response.put("success", false);
            response.put("message", e.getMessage());

            return ResponseEntity
                    .badRequest()
                    .body(response);
        }
    }

  

    @GetMapping("/list/{classroomId}")
    @ResponseBody
    public List<TopicDTO> getTopics(
            @PathVariable("classroomId") Long classroomId,
            HttpSession session) {

        Long userId = requireLoginUserId(session);

        try {

            return topicService.getTopicsByClassroomId(
                    classroomId, userId);

        } catch (SecurityException e) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, e.getMessage());

        } catch (IllegalArgumentException e) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

 

    @GetMapping("/detail/{topicId}")
    @ResponseBody
    public TopicDTO getTopicDetail(
            @PathVariable("topicId") Long topicId,
            HttpSession session) {

        Long userId = requireLoginUserId(session);

        try {

            return topicService.getTopicById(topicId, userId);

        } catch (SecurityException e) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, e.getMessage());

        } catch (IllegalArgumentException e) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, e.getMessage());
        }
    }



    @PostMapping("/rename")
    public String renameTopic(
            @RequestParam("topicId") Long topicId,
            @RequestParam("classroomId") Long classroomId,
            @RequestParam("topicName") String topicName,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Long userId = getLoginUserId(session);

        if (userId == null) {
            return "redirect:/login";
        }

        try {

            TopicDTO topic =
                    topicService.getTopicById(topicId, userId);

            if (!classroomId.equals(topic.getClassroomId())) {
                throw new IllegalArgumentException(
                        "Invalid classroom.");
            }

            topicService.renameTopic(
                    topicId, topicName, userId);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Topic renamed successfully.");

        } catch (IllegalArgumentException | SecurityException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
        }

        return redirectToClasswork(classroomId);
    }

    // DELETE TOPIC

    @PostMapping("/delete")
    public String deleteTopic(
            @RequestParam("topicId") Long topicId,
            @RequestParam("classroomId") Long classroomId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Long userId = getLoginUserId(session);

        if (userId == null) {
            return "redirect:/login";
        }

        try {

            TopicDTO topic =
                    topicService.getTopicById(topicId, userId);

            if (!classroomId.equals(topic.getClassroomId())) {
                throw new IllegalArgumentException(
                        "Invalid classroom.");
            }

            topicService.deleteTopic(topicId, userId);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Topic deleted successfully.");

        } catch (IllegalArgumentException | SecurityException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
        }

        return redirectToClasswork(classroomId);
    }



    private Long getLoginUserId(HttpSession session) {

        Object loggedInUser =
                session.getAttribute("loggedInUser");

        if (!(loggedInUser instanceof UserDTO)) {
            return null;
        }

        UserDTO user = (UserDTO) loggedInUser;

        return user.getUserId();
    }



    private Long requireLoginUserId(HttpSession session) {

        Long userId = getLoginUserId(session);

        if (userId == null) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Please login first.");
        }

        return userId;
    }

  

    private String redirectToClasswork(Long classroomId) {

        return "redirect:/classroom/dashboard"
                + "?page=classroom"
                + "&id=" + classroomId
                + "&tab=classwork";
    }
}