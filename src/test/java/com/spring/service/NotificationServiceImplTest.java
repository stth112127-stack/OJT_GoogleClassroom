package com.spring.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.spring.entity.ClassMember;
import com.spring.entity.Notification;
import com.spring.entity.User;
import com.spring.repository.ClassroomRepository;
import com.spring.repository.NotificationRepository;
import com.spring.repository.UserRepository;

class NotificationServiceImplTest {

    private NotificationRepository notificationRepository;
    private UserRepository userRepository;
    private ClassroomRepository classroomRepository;
    private NotificationServiceImpl service;

    @BeforeEach
    void setUp() {
        notificationRepository = mock(NotificationRepository.class);
        userRepository = mock(UserRepository.class);
        classroomRepository = mock(ClassroomRepository.class);
        service = new NotificationServiceImpl(notificationRepository, userRepository,
                classroomRepository);
    }

    @Test
    void duplicateDedupeKeyIsNotStoredTwice() {
        when(notificationRepository.existsByUserAndDedupeKey(5L, "classwork:1:published"))
                .thenReturn(true);

        service.notifyUser(5L, 1L, "CLASSWORK", "Title", "Message", "/link",
                "classwork:1:published");

        verify(notificationRepository, never()).save(any());
        verify(userRepository, never()).findById(anyLong());
    }

    @Test
    void newNotificationIsSanitisedAndStored() {
        User user = user(5L, "Sam");
        when(notificationRepository.existsByUserAndDedupeKey(5L, "key")).thenReturn(false);
        when(userRepository.findById(5L)).thenReturn(user);

        StringBuilder longType = new StringBuilder();
        while (longType.length() <= 40) {
            longType.append('x');
        }
        StringBuilder longTitle = new StringBuilder();
        while (longTitle.length() <= 200) {
            longTitle.append('t');
        }

        service.notifyUser(5L, 1L, longType.toString(), longTitle.toString(),
                "Message", "/link", "key");

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());
        Notification saved = captor.getValue();
        assertEquals("INFO", saved.getType(), "unknown/too long types become INFO");
        assertEquals(200, saved.getTitle().length(), "title is truncated to the column size");
        assertEquals(user, saved.getUser());
        assertEquals("key", saved.getDedupeKey());
    }

    @Test
    void missingUserIsIgnored() {
        service.notifyUser(null, 1L, "INFO", "t", "m", "/l", "k");
        service.notifyUser(5L, 1L, "INFO", "t", "m", "/l", "k");

        verify(notificationRepository, never()).save(any());
    }

    @Test
    void classroomBroadcastExcludesActorAndUsesPerUserDedupeKeys() {
        User alice = user(20L, "Alice");
        User bob = user(21L, "Bob");

        ClassMember aliceMember = member(alice);
        ClassMember bobMember = member(bob);
        ClassMember emptyMember = new ClassMember();

        when(classroomRepository.findMembersByClassroomId(1L))
                .thenReturn(List.of(aliceMember, bobMember, emptyMember));
        when(notificationRepository.existsByUserAndDedupeKey(anyLong(), anyString()))
                .thenReturn(false);
        when(userRepository.findById(20L)).thenReturn(alice);
        when(userRepository.findById(21L)).thenReturn(bob);

        service.notifyClassroomMembers(1L, 20L, "CLASSWORK", "New work",
                "Posted", "/link", "classwork:1");

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository, times(1)).save(captor.capture());
        Notification saved = captor.getValue();
        assertEquals(21L, saved.getUser().getUserId(), "the actor is not notified");
        assertEquals("classwork:1:u21", saved.getDedupeKey());
    }

    private User user(long id, String name) {
        User user = new User();
        user.setUserId(id);
        user.setFullName(name);
        return user;
    }

    private ClassMember member(User student) {
        ClassMember member = new ClassMember();
        member.setStudent(student);
        return member;
    }
}
