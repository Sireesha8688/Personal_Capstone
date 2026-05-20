package training.iqgateway.serviceImpl;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Criteria;


import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import training.iqgateway.entities.Notification;
import training.iqgateway.entities.RoomBooking;
import training.iqgateway.repository.RoomBookingRepository;
import training.iqgateway.service.NotificationService;
import training.iqgateway.service.RoomBookingService;

@Service
public class RoomBookingServiceImpl implements RoomBookingService {

    private final RoomBookingRepository repository;

    private final NotificationService notificationService;

    private final ReactiveMongoTemplate reactiveMongoTemplate;
    @Autowired
    public RoomBookingServiceImpl(RoomBookingRepository repository,
            NotificationService notificationService,
            ReactiveMongoTemplate reactiveMongoTemplate) {
this.repository = repository;
this.notificationService = notificationService;
this.reactiveMongoTemplate = reactiveMongoTemplate;
}

    @Override
    public List<RoomBooking> getAll() {
        return repository.findAll();
    }

    @Override
    public RoomBooking getById(ObjectId id) {
        Optional<RoomBooking> booking = repository.findById(id);
        return booking.orElse(null);
    }

    @Override
    public RoomBooking create(RoomBooking booking) {
        booking.set_id(null);

        if (booking.getPatientid() == null || booking.getPatientid().trim().isEmpty()) {
            throw new IllegalArgumentException("patientid must be provided");
        }
        if (booking.getRequestedDate() == null) {
            throw new IllegalArgumentException("RequestedDate must be provided");
        }

        // Define the start and end of day to check for overlapping bookings
        Instant requestedDate = booking.getRequestedDate();
        Instant startOfDay = requestedDate.truncatedTo(ChronoUnit.DAYS);
        Instant endOfDay = startOfDay.plus(1, ChronoUnit.DAYS).minusNanos(1);

        // Check if there is any existing booking for the patient on the same date
        List<RoomBooking> existingBookings = findBookingsByPatientIdAndDateRange(
            booking.getPatientid(), startOfDay, endOfDay);

        if (!existingBookings.isEmpty()) {
            throw new IllegalArgumentException("Booking a room for the same patient on the same date is not allowed.");
        }

        return repository.save(booking);
    }

    @Override
    public RoomBooking update(ObjectId id, RoomBooking booking) {
        Optional<RoomBooking> existingBookingOpt = repository.findById(id);
        if (existingBookingOpt.isPresent()) {
            RoomBooking existingBooking = existingBookingOpt.get();

            // Store old status for comparison
            String oldStatus = existingBooking.getStatus();

            existingBooking.setPatientid(booking.getPatientid());
            existingBooking.setPatientName(booking.getPatientName());
            existingBooking.setRoomType(booking.getRoomType());
            existingBooking.setRoomId(booking.getRoomId());
            existingBooking.setBedId(booking.getBedId());
            existingBooking.setRequestedDate(booking.getRequestedDate());
            existingBooking.setStatus(booking.getStatus());
            existingBooking.setBookingType(booking.getBookingType());

            RoomBooking savedBooking = repository.save(existingBooking);

            // If status changed to Approved, create notification
            if ((oldStatus == null || !oldStatus.equalsIgnoreCase("approved"))
                    && "approved".equalsIgnoreCase(savedBooking.getStatus())) {
                try {
                    Notification notification = new Notification();
                    notification.setNotificationId(savedBooking.getPatientid());
                    notification.setPatientId(savedBooking.getPatientid());
                    notification.setTitle("Booking Approved");
                    notification.setMessage("Your booking request for " + savedBooking.getPatientName() + " has been approved.");
                    notification.setType("BOOKING_APPROVED");
                    notification.setRead(false);
                    notification.setCreatedAt(new Date());

                    notificationService.createNotification(notification);
                    System.out.println("Notification successfully created for patientId: " + savedBooking.getPatientid());
                } catch (Exception e) {
                    // Log exception but do not block booking update
                    System.err.println("Error creating notification: " + e.getMessage());
                }
            }
            return savedBooking;
        } else {
            return null;
        }
    }

    @Override
    public void delete(ObjectId id) {
        repository.deleteById(id);
    }

    @Override
    public RoomBooking getLatestByPatientId(String patientId) {
        return repository.findTopByPatientidOrderByRequestedDateDesc(patientId);
    }

    @Override
    public List<RoomBooking> findBookingsByPatientIdAndDateRange(String patientId, Instant start, Instant end) {
        if (patientId == null || start == null || end == null) {
            return List.of();
        }

        // Build query: patientid == patientId AND RequestedDate between start and end
        Query query = new Query();
        query.addCriteria(Criteria.where("patientid").is(patientId));
        query.addCriteria(Criteria.where("RequestedDate").gte(start).lte(end));

        // Blocking call to reactive query, make sure reactiveMongoTemplate bean is configured
        return reactiveMongoTemplate.find(query, RoomBooking.class).collectList().block();
    }
}



