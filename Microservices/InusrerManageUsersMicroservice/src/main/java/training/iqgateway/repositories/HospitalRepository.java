package training.iqgateway.repositories;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import training.iqgateway.entities.HospitalEO;


@Repository
public interface HospitalRepository extends MongoRepository<HospitalEO, ObjectId> {

}
