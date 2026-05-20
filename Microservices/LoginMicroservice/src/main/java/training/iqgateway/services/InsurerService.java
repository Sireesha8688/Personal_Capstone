package training.iqgateway.services;

import org.bson.types.ObjectId;

import reactor.core.publisher.Mono;
import training.iqgateway.entities.InsurersEO;

public interface InsurerService {
	
	public Mono<InsurersEO> getInsurerByEmail(String email);
	
	public Mono<InsurersEO> getInsurerById(ObjectId id);
   
}
