package training.iqgateway.service;

import java.time.Instant;
import java.util.List;

import org.bson.types.ObjectId;

import training.iqgateway.entities.RoomBooking;

public interface RoomBookingService {
    List<RoomBooking> getAll();
    RoomBooking getById(ObjectId id);
    RoomBooking create(RoomBooking booking);
    RoomBooking update(ObjectId id, RoomBooking booking);
    void delete(ObjectId id);
    RoomBooking getLatestByPatientId(String patientId);
    List<RoomBooking> findBookingsByPatientIdAndDateRange(String patientId, Instant start, Instant end);
}
