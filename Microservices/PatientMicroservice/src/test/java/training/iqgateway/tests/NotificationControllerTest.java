package training.iqgateway.tests;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import java.util.Date;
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

    private ObjectMapper objectMapper;

    private final String validPatientId = "patient123";
    private final String validNotificationId = new ObjectId().toHexString();
    private final ObjectId validNotificationObjectId = new ObjectId(validNotificationId);

    @BeforeEach
    void setup() {
        objectMapper = new ObjectMapper();
    }

    private Notification createSampleNotification() {
        Notification notification = new Notification();
        notification.set_id(validNotificationObjectId);
        notification.setNotificationId("notifId123");
        notification.setPatientId(validPatientId);
        notification.setTitle("Test Notification");
        notification.setMessage("This is a test notification message.");
        notification.setType("BOOKING_APPROVED");
        notification.setRead(false);
        notification.setCreatedAt(new Date());
        return notification;
    }

    @Test
    void testGetNotificationsByPatientId_ReturnsList() throws Exception {
        Notification notif1 = createSampleNotification();
        Notification notif2 = createSampleNotification();
        notif2.set_id(new ObjectId());
        notif2.setTitle("Another notification");

        when(notificationService.getNotificationsByPatientId(validPatientId)).thenReturn(List.of(notif1, notif2));

        mockMvc.perform(get("/api/patient/notifications/patient/{patientId}", validPatientId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value(notif1.getTitle()))
                .andExpect(jsonPath("$[1].title").value(notif2.getTitle()));
    }

    @Test
    void testGetNotificationsByPatientId_NoNotifications_ReturnsEmptyList() throws Exception {
        when(notificationService.getNotificationsByPatientId(validPatientId)).thenReturn(List.of());

        mockMvc.perform(get("/api/patient/notifications/patient/{patientId}", validPatientId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void testMarkNotificationRead_Success() throws Exception {
        Notification notification = createSampleNotification();
        notification.setRead(true);
        notification.setReadAt(new Date());

        when(notificationService.markAsRead(validNotificationObjectId)).thenReturn(notification);

        mockMvc.perform(put("/api/patient/notifications/{notificationObjectId}/read", validNotificationId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.read").value(true))
                .andExpect(jsonPath("$.id").value(validNotificationId));
    }

    @Test
    void testMarkNotificationRead_NotFound() throws Exception {
        when(notificationService.markAsRead(validNotificationObjectId)).thenReturn(null);

        mockMvc.perform(put("/api/patient/notifications/{notificationObjectId}/read", validNotificationId))
                .andExpect(status().isNotFound());
    }

    @Test
    void testMarkAllAsRead_ReturnsNoContent() throws Exception {
        doNothing().when(notificationService).markAllAsReadByPatientId(validPatientId);

        mockMvc.perform(put("/api/patient/notifications/patient/{patientId}/readall", validPatientId))
                .andExpect(status().isNoContent());

        verify(notificationService, times(1)).markAllAsReadByPatientId(validPatientId);
    }

    @Test
    void testGetAllNotifications_ReturnsList() throws Exception {
        Notification notification = createSampleNotification();

        when(notificationService.getAllNotifications()).thenReturn(List.of(notification));

        mockMvc.perform(get("/api/patient/notifications/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value(notification.getTitle()));
    }

    @Test
    void testGetUnreadCount_ReturnsCount() throws Exception {
        long unreadCount = 5L;
        when(notificationService.countUnreadByPatientId(validPatientId)).thenReturn(unreadCount);

        mockMvc.perform(get("/api/patient/notifications/patient/{patientId}/unreadCount", validPatientId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unreadCount").value(unreadCount));
    }
}
