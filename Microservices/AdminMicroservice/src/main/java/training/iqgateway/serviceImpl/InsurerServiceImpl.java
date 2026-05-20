package training.iqgateway.serviceImpl;

import java.util.List;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import reactor.core.publisher.Mono;
import training.iqgateway.entities.InsurersEO;
import training.iqgateway.repository.InsurerRepository;
import training.iqgateway.service.InsurerService;

@Service
public class InsurerServiceImpl implements InsurerService {

    @Autowired
    private InsurerRepository insurerRepository;
    
    
    @Autowired
    private final MongoTemplate mongoTemplate;
    
    
    @Autowired
    private ReactiveMongoTemplate reactiveMongoTemplate;

    public InsurerServiceImpl(MongoTemplate mongoTemplate) {
		this.mongoTemplate = mongoTemplate;
	}

    @Override
    public InsurersEO addInsurer(InsurersEO insurer) {
        return insurerRepository.save(insurer);
    }

    @Override
    public List<InsurersEO> getAllInsurers() {
        return insurerRepository.findAll();
    }

    @Override
    public Optional<InsurersEO> getInsurerById(ObjectId id) {
        return insurerRepository.findById(id);
    }

    @Override
    public InsurersEO updateInsurer(ObjectId id, InsurersEO insurer) {
        Optional<InsurersEO> existing = insurerRepository.findById(id);
        if (existing.isPresent()) {
            InsurersEO oldInsurer = existing.get();
            oldInsurer.setEmail(insurer.getEmail());
            oldInsurer.setName(insurer.getName());
            oldInsurer.setPassword(insurer.getPassword());
            oldInsurer.setPhone(insurer.getPhone());
            oldInsurer.setProfilepic(insurer.getProfilepic());
            return insurerRepository.save(oldInsurer);
        }
        return null;
    }

    @Override
    public void deleteInsurer(ObjectId id) {
        insurerRepository.deleteById(id);
    }

	
	@Override
	public boolean updatePasswordById(ObjectId id, String newPassword) {
	    Query query = new Query(Criteria.where("_id").is(id));
	    Update update = new Update().set("password", newPassword);
	    var updateResult = mongoTemplate.updateFirst(query, update, InsurersEO.class); // Adapt for blocking if needed
	    return updateResult.getModifiedCount() > 0;
	}

	@Override
	public Mono<InsurersEO> updateProfilePic(ObjectId id, String profilePic) {
	    if (id == null || profilePic == null || profilePic.isBlank()) {
	        return Mono.empty();
	    }
	    Query query = new Query(Criteria.where("_id").is(id));
	    Update update = new Update().set("profilepic", profilePic);
	    return reactiveMongoTemplate.findAndModify(
	        query,
	        update,
	        FindAndModifyOptions.options().returnNew(true),
	        InsurersEO.class
	    );
	}
	    @Override
	    public Optional<InsurersEO> findByEmail(String email) {
	        return insurerRepository.findByEmail(email.toLowerCase());
	    }


}
	
	

