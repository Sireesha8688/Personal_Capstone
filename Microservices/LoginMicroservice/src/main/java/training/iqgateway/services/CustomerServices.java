package training.iqgateway.services;

import org.bson.types.ObjectId;

import reactor.core.publisher.Mono;
import training.iqgateway.entities.CustomerEO;

public interface CustomerServices {
	
	public Mono<CustomerEO> getCustomerByEmail(String email);
	
	public Mono<CustomerEO> getCustomerById(ObjectId id);

}
