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

    // Get notifications by patientId
    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<Notification>> getNotificationsByPatientId(@PathVariable String patientId) {
        List<Notification> notifications = notificationService.getNotificationsByPatientId(patientId);
        if (notifications == null || notifications.isEmpty()) {
            return ResponseEntity.ok(List.of());
        }
        return ResponseEntity.ok(notifications);
    }

    // Mark a single notification as read
    @PutMapping("/{notificationObjectId}/read")
    public ResponseEntity<Notification> markNotificationRead(@PathVariable String notificationObjectId) {
        Notification notification = notificationService.markAsRead(new ObjectId(notificationObjectId));
        if (notification != null) {
            return ResponseEntity.ok(notification);
        }
        return ResponseEntity.notFound().build();
    }

    // Mark all notifications as read for a patient
    @PutMapping("/patient/{patientId}/readall")
    public ResponseEntity<Void> markAllAsRead(@PathVariable String patientId) {
        notificationService.markAllAsReadByPatientId(patientId);
        return ResponseEntity.noContent().build();
    }

    // Optional - get all notifications for admin/debug (no change)
    @GetMapping("/all")
    public ResponseEntity<List<Notification>> getAllNotifications() {
        List<Notification> all = notificationService.getAllNotifications();
        return ResponseEntity.ok(all);
    }
    
    @GetMapping("/patient/{patientId}/unreadCount")
    public ResponseEntity<Map<String, Long>> getUnreadCount(@PathVariable String patientId) {
        long unreadCount = notificationService.countUnreadByPatientId(patientId);
        return ResponseEntity.ok(Map.of("unreadCount", unreadCount));
    }

}
