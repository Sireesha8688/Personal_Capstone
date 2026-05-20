package training.iqgateway.services.impl;

import java.util.Map;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mongodb.client.result.UpdateResult;
import java.util.regex.Pattern;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import training.iqgateway.entities.HospitalEO;
import training.iqgateway.services.HospitalServices;


@Service
public class HospitalServicesImpl implements HospitalServices {
	
	@Autowired
	private ReactiveMongoTemplate reactiveMongoTemplate;

	@Override
	public Mono<HospitalEO> addNewHospital(HospitalEO hospitalEO) {
		return reactiveMongoTemplate.save(hospitalEO);
	}
	
	@Override
	public Flux<HospitalEO> getAllHospitals() {
		return reactiveMongoTemplate.findAll(HospitalEO.class);
	}

	@Override
	public Mono<HospitalEO> getHospitalById(ObjectId id) {
		Query query = new Query(Criteria.where("_id").is(id));
	    return reactiveMongoTemplate.findOne(query, HospitalEO.class);
	}

	@Override
	public Mono<UpdateResult> updateHospital(ObjectId id, HospitalEO hospitalEO) {
		Query query = new Query(Criteria.where("_id").is(id));
		Update update = new Update();

		@SuppressWarnings("unchecked")
		Map<String, Object> map = new ObjectMapper().convertValue(hospitalEO, Map.class);
		map.forEach((key, value) -> {
			if (value != null && !key.equals("_id")) {
				update.set(key, value);
			}
		});

		Mono<UpdateResult> result = reactiveMongoTemplate.update(HospitalEO.class).matching(query).apply(update)
				.upsert();

		return result;
	}


	@Override
	public Mono<HospitalEO> deletehospital(ObjectId id) {
		Query query = new Query(Criteria.where("_id").is(id));
	    return reactiveMongoTemplate.findAndRemove(query, HospitalEO.class);
	}
	
	
	@Override
	public Mono<String> getHospitalNameById(String hospitalId) {
	    if (hospitalId == null) {
	        return Mono.empty();
	    }
	    ObjectId objId;
	    try {
	        objId = new ObjectId(hospitalId);
	    } catch (IllegalArgumentException e) {
	        // Invalid ObjectId format
	        return Mono.empty();
	    }
	    Query query = new Query(Criteria.where("_id").is(objId));
	    return reactiveMongoTemplate.findOne(query, HospitalEO.class)
	            .map(HospitalEO::getName)
	            .defaultIfEmpty("Unknown Hospital");
	}

	@Override
    public Mono<Boolean> updatePasswordById(ObjectId id, String newPassword) {
        if (id == null || newPassword == null || newPassword.isBlank()) {
            return Mono.just(false);
        }

        Query query = new Query(Criteria.where("_id").is(id));
        Update update = new Update().set("password", newPassword);

        return reactiveMongoTemplate.updateFirst(query, update, HospitalEO.class)
                .map(updateResult -> updateResult.getModifiedCount() > 0);
    }
	@Override
	public Mono<HospitalEO> updateProfilePic(ObjectId id, String profilePic) {
	    if (id == null || profilePic == null || profilePic.isBlank()) {
	        return Mono.empty();
	    }

	    Query query = new Query(Criteria.where("_id").is(id));
	    Update update = new Update().set("profilepic", profilePic);

	    // Update hospital and then return updated document
	    return reactiveMongoTemplate.updateFirst(query, update, HospitalEO.class)
	        .flatMap(updateResult -> {
	            if (updateResult.getModifiedCount() > 0) {
	                // Return updated hospital
	                return reactiveMongoTemplate.findOne(query, HospitalEO.class);
	            } else {
	                return Mono.empty(); // No matching hospital found
	            }
	        });
	}
	@Override
	public Mono<HospitalEO> findByEmail(String email) {
	    if (email == null || email.isBlank()) {
	        return Mono.empty();
	    }
	    // Case-insensitive exact match regex for email
	    Pattern regex = Pattern.compile("^" + Pattern.quote(email) + "$", Pattern.CASE_INSENSITIVE);
	    Query query = new Query(Criteria.where("email").regex(regex));
	    return reactiveMongoTemplate.findOne(query, HospitalEO.class);
	}
	    @Override
	    public Mono<HospitalEO> findByContactPhone(String phone) {
	        if (phone == null || phone.isBlank()) return Mono.empty();
	        Query query = new Query(Criteria.where("contact_info.phone").is(phone));
	        return reactiveMongoTemplate.findOne(query, HospitalEO.class);
	    }
	



}
