package training.iqgateway.repository;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

import training.iqgateway.entities.Rooms;

public interface RoomRepository extends MongoRepository<Rooms, ObjectId> {

}
