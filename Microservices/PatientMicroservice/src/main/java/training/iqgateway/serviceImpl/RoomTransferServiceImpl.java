package training.iqgateway.serviceImpl;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import training.iqgateway.entities.Notification;
import training.iqgateway.entities.RoomTransfer;
import training.iqgateway.repository.RoomTransferRepository;
import training.iqgateway.service.NotificationService;
import training.iqgateway.service.RoomTransferService;

@Service
public class RoomTransferServiceImpl implements RoomTransferService {

    private final RoomTransferRepository repository;

    @Autowired
    private NotificationService notificationService;  // Inject NotificationService

    @Autowired
    public RoomTransferServiceImpl(RoomTransferRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<RoomTransfer> getAll() {
        return repository.findAll();
    }

    @Override
    public RoomTransfer getById(ObjectId id) {
        Optional<RoomTransfer> roomTransfer = repository.findById(id);
        return roomTransfer.orElse(null);
    }

    @Override
    public RoomTransfer create(RoomTransfer roomTransfer) {
        roomTransfer.set_id(null); // Let Mongo create ID
        return repository.save(roomTransfer);
    }

    @Override
    public RoomTransfer update(ObjectId id, RoomTransfer roomTransfer) {
        Optional<RoomTransfer> existingOpt = repository.findById(id);
        if (existingOpt.isPresent()) {
            RoomTransfer existing = existingOpt.get();

            String oldStatus = existing.getStatus();

            existing.setFromRoomId(roomTransfer.getFromRoomId());
            existing.setToRoomId(roomTransfer.getToRoomId());
            existing.setStatus(roomTransfer.getStatus());
            existing.setReason(roomTransfer.getReason());
            existing.setRequestedDate(roomTransfer.getRequestedDate());
            existing.setPatientid(roomTransfer.getPatientid());
            existing.setPatientName(roomTransfer.getPatientName());
            existing.setBedId(roomTransfer.getBedId());
            existing.setFromBedId(roomTransfer.getFromBedId());

            RoomTransfer updated = repository.save(existing);

            // Check if status changed to "APPROVED"
            if ("APPROVED".equalsIgnoreCase(updated.getStatus()) &&
                (oldStatus == null || !oldStatus.equalsIgnoreCase("APPROVED"))) {

                createTransferApprovedNotification(updated);
            }

            return updated;
        }
        return null; // or throw exception
    }

    @Override
    public void delete(ObjectId id) {
        repository.deleteById(id);
    }

    @Override
    public RoomTransfer getLatestByPatientId(String patientId) {
        return repository.findTopByPatientidOrderByRequestedDateDesc(patientId);
    }

    // Create notification for transfer approval
    private void createTransferApprovedNotification(RoomTransfer transfer) {
        Notification notification = new Notification();
        notification.setPatientId(transfer.getPatientid());
        notification.setTitle("Room Transfer Approved");
        notification.setMessage("Your room transfer request from room " 
                + transfer.getFromBedId()+ " to room " + transfer.getBedId() + " has been approved.");
        notification.setType("TRANSFER_APPROVED");
        notification.setRead(false);
        notification.setCreatedAt(new Date());

        notificationService.createNotification(notification);
    }
}
