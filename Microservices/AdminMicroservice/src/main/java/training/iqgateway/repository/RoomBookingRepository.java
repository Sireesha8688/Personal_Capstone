package training.iqgateway.repository;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;


import training.iqgateway.entities.RoomBooking;

public interface RoomBookingRepository extends  MongoRepository<RoomBooking, ObjectId>{

}
