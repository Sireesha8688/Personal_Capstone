package training.iqgateway.repository;

import java.time.Instant;
import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

import training.iqgateway.entities.RoomBooking;

public interface RoomBookingRepository extends  MongoRepository<RoomBooking, ObjectId>{

	
	RoomBooking findTopByPatientidOrderByRequestedDateDesc(String patientid);

	 List<RoomBooking> findByPatientidAndRequestedDateBetween(String patientid, Instant start, Instant end);
}
