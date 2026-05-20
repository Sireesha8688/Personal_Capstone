package training.iqgateway.service;

import java.util.List;

import org.bson.types.ObjectId;
import training.iqgateway.entities.Notification;

public interface NotificationService {

    Notification createNotification(Notification notification);

    List<Notification> getNotificationsByNotificationId(String notificationId);

    List<Notification> getNotificationsByPatientId(String patientId);

    Notification markAsRead(ObjectId notificationObjectId);
List<Notification> getAllNotifications();

void markAllAsReadByPatientId(String patientId);
long countUnreadByPatientId(String patientId);

}
