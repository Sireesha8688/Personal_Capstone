package training.iqgateway.serviceImpl;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import training.iqgateway.entities.Notification;
import training.iqgateway.repository.NotificationRepository;
import training.iqgateway.service.NotificationService;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;

    @Override
    public Notification createNotification(Notification notification) {
        if (notification.getCreatedAt() == null) {
            notification.setCreatedAt(new Date());
        }
        notification.setRead(false);
        return notificationRepository.save(notification);
    }

    @Override
    public List<Notification> getNotificationsByPatientId(String patientId) {
        return notificationRepository.findByPatientIdOrderByCreatedAtDesc(patientId);
    }

    @Override
    public Notification markAsRead(ObjectId notificationObjectId) {
        Optional<Notification> notificationOpt = notificationRepository.findById(notificationObjectId);
        if (notificationOpt.isPresent()) {
            Notification notification = notificationOpt.get();
            notification.setRead(true);
            notification.setReadAt(new Date());
            return notificationRepository.save(notification);
        }
        return null;
    }

    @Override
    public void markAllAsReadByPatientId(String patientId) {
        List<Notification> notifications = notificationRepository.findByPatientIdOrderByCreatedAtDesc(patientId);
        for (Notification notification : notifications) {
            if (!notification.isRead()) {
                notification.setRead(true);
                notification.setReadAt(new Date());
                notificationRepository.save(notification);
            }
        }
    }
    
    @Override
    public long countUnreadByPatientId(String patientId) {
        return notificationRepository.countByPatientIdAndReadFalse(patientId);
    }

	@Override
	public List<Notification> getAllNotifications() {
		// TODO Auto-generated method stub
		
		return notificationRepository.findAll();
	}

}
