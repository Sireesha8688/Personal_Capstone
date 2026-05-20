package training.iqgateway.repository;

import java.util.Optional;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import training.iqgateway.entities.AdminsEO;


@Repository
public interface AdminRepository extends MongoRepository<AdminsEO, ObjectId> {
    // You can define custom query methods here if needed
	
	    Optional<AdminsEO> findByEmail(String email);

	    @Query("{ 'email' : { $regex: ?0, $options: 'i' } }")
	    Optional<AdminsEO> findByEmailIgnoreCase(String email);
}

