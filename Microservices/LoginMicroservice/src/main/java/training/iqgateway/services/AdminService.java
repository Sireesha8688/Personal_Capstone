package training.iqgateway.services;

import org.bson.types.ObjectId;

import reactor.core.publisher.Mono;
import training.iqgateway.entities.AdminsEO;

public interface AdminService {

	public Mono<AdminsEO> getAdminByEmail(String email);
	
	public Mono<AdminsEO> getAdminById(ObjectId id);
	
}
