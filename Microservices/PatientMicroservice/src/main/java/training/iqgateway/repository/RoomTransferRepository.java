package training.iqgateway.repository;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import training.iqgateway.entities.RoomTransfer;

@Repository
public interface RoomTransferRepository extends MongoRepository<RoomTransfer, ObjectId> {
	RoomTransfer findTopByPatientidOrderByRequestedDateDesc(String patientid);
}
