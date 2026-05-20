package training.iqgateway.repository;

import java.util.Optional;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import training.iqgateway.entities.InsurersEO;

@Repository
public interface InsurerRepository extends MongoRepository<InsurersEO,ObjectId>  {

	Optional<InsurersEO> findByEmail(String lowerCase);
	
}
