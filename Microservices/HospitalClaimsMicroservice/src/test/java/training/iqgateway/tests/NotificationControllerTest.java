package training.iqgateway.tests;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;

import org.springframework.boot.test.mock.mockito.MockBean;

import org.springframework.http.MediaType;

import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import training.iqgateway.controller.NotificationController;
import training.iqgateway.entities.Notification;
import training.iqgateway.service.NotificationService;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NotificationController.class)
public class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private NotificationService notificationService;

    private ObjectMapper mapper;

    private final String examplePatientId = "patient123";
    private final String exampleNotificationId = "64c198fa3466a72bfadb681c";

    @BeforeEach
    void setup() {
        mapper = new ObjectMapper();
    }

    @Test
    void testGetNotificationsByPatientId() throws Exception {
        Notification notification = new Notification();
        notification.set_id(new ObjectId(exampleNotificationId));
        notification.setPatientId(examplePatientId);
        notification.setTitle("Test Title");
        notification.setMessage("This is a test notification.");
        notification.setRead(false);

        when(notificationService.getNotificationsByPatientId(examplePatientId))
            .thenReturn(List.of(notification));

        mockMvc.perform(get("/api/patient/notifications/patient/{patientId}", examplePatientId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0]._id").value(exampleNotificationId))
            .andExpect(jsonPath("$[0].patientId").value(examplePatientId))
            .andExpect(jsonPath("$[0].title").value("Test Title"))
            .andExpect(jsonPath("$[0].message").value("This is a test notification."))
            .andExpect(jsonPath("$[0].read").value(false));
    }

    @Test
    void testMarkAsRead_Found() throws Exception {
        Notification notification = new Notification();
        notification.set_id(new ObjectId(exampleNotificationId));
        notification.setRead(true);

        when(notificationService.markAsRead(new ObjectId(exampleNotificationId)))
            .thenReturn(notification);

        mockMvc.perform(put("/api/patient/notifications/{notificationId}/read", exampleNotificationId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("read").value(true));
    }

    @Test
    void testMarkAsRead_NotFound() throws Exception {
        when(notificationService.markAsRead(new ObjectId(exampleNotificationId)))
            .thenReturn(null);

        mockMvc.perform(put("/api/patient/notifications/{notificationId}/read", exampleNotificationId))
            .andExpect(status().isNotFound());
    }

    @Test
    void testMarkAllAsRead() throws Exception {
        // Since markAllAsReadByPatientId returns void, just verify no errors and 204 status
        mockMvc.perform(put("/api/patient/notifications/patient/{patientId}/readall", examplePatientId))
            .andExpect(status().isNoContent());
    }

    @Test
    void testGetUnreadCount() throws Exception {
        long unreadCount = 5L;

        when(notificationService.countUnreadByPatientId(examplePatientId))
            .thenReturn(unreadCount);

        mockMvc.perform(get("/api/patient/notifications/patient/{patientId}/unreadCount", examplePatientId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.unreadCount").value(unreadCount));
    }
}
