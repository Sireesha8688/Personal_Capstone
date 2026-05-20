package training.iqgateway.service;

import java.util.List;

import org.bson.types.ObjectId;

import training.iqgateway.entities.Notification;

public interface NotificationService {

    Notification createNotification(Notification notification);

    List<Notification> getNotificationsByPatientId(String patientId);

    Notification markAsRead(ObjectId notificationObjectId);

    void markAllAsReadByPatientId(String patientId);

	List<Notification> getAllNotifications();
	long countUnreadByPatientId(String patientId);
	
}
