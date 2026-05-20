package training.iqgateway.repositories;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

import training.iqgateway.entities.HospitalEO;

public interface HospitalRepository extends MongoRepository<HospitalEO, ObjectId> {

}
