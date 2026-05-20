package training.iqgateway.repository;

import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import training.iqgateway.entities.Notification;

@Repository
public interface NotificationRepository extends MongoRepository<Notification, ObjectId> {

    List<Notification> findByNotificationIdOrderByCreatedAtDesc(String notificationId);

    List<Notification> findByPatientIdOrderByCreatedAtDesc(String patientId);
    long countByPatientIdAndReadFalse(String patientId);

}
