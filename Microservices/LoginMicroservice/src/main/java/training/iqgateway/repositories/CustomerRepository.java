package training.iqgateway.repositories;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

import training.iqgateway.entities.CustomerEO;

public interface CustomerRepository extends MongoRepository<CustomerEO, ObjectId> {

}
