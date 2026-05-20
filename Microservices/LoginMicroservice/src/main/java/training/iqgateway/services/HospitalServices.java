package training.iqgateway.services;

import org.bson.types.ObjectId;

import reactor.core.publisher.Mono;
import training.iqgateway.entities.HospitalEO;

public interface HospitalServices {

	public Mono<HospitalEO> getHospitalByEmail(String email);
	
	public Mono<HospitalEO> getHospitalById(ObjectId id);

}
