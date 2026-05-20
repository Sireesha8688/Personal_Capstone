package training.iqgateway.controller;

import java.util.List;
import java.util.Map;

import org.bson.types.ObjectId;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import training.iqgateway.entities.Notification;
import training.iqgateway.service.NotificationService;

@RestController
@RequestMapping("/api/patient/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    @Autowired
    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    // Get all notifications for a patient by patientId
    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<Notification>> getNotificationsByPatientId(@PathVariable String patientId) {
        List<Notification> notifications = notificationService.getNotificationsByPatientId(patientId);
        return ResponseEntity.ok(notifications);
    }

    // Mark a notification as read by notificationId
    @PutMapping("/{notificationId}/read")
    public ResponseEntity<Notification> markAsRead(@PathVariable String notificationId) {
        Notification updated = notificationService.markAsRead(new ObjectId(notificationId));
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }

    // Optionally mark all notifications as read for given patientId
    @PutMapping("/patient/{patientId}/readall")
    public ResponseEntity<Void> markAllAsRead(@PathVariable String patientId) {
        notificationService.markAllAsReadByPatientId(patientId);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/patient/{patientId}/unreadCount")
    public ResponseEntity<Map<String, Long>> getUnreadCount(@PathVariable String patientId) {
        long unreadCount = notificationService.countUnreadByPatientId(patientId);
        return ResponseEntity.ok(Map.of("unreadCount", unreadCount));
    }

}
