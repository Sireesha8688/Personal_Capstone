package training.iqgateway.services.impl;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import reactor.core.publisher.Mono;
import training.iqgateway.entities.HospitalEO;
import training.iqgateway.services.HospitalServices;


@Service
public class HospitalServicesImpl implements HospitalServices {
	
	@Autowired
	private ReactiveMongoTemplate reactiveMongoTemplate;

	@Override
	public Mono<HospitalEO> getHospitalByEmail(String email) {
		Query query = new Query(Criteria.where("email").is(email));
	    return reactiveMongoTemplate.findOne(query, HospitalEO.class);
	}

	@Override
	public Mono<HospitalEO> getHospitalById(ObjectId id) {
		Query query = new Query(Criteria.where("_id").is(id));
	    return reactiveMongoTemplate.findOne(query, HospitalEO.class);
	}

}
