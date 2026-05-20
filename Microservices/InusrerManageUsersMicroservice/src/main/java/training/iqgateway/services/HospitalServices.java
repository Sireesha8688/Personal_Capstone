package training.iqgateway.services;

import org.bson.types.ObjectId;

import com.mongodb.client.result.UpdateResult;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import training.iqgateway.entities.HospitalEO;

public interface HospitalServices {

	public Mono<HospitalEO> addNewHospital(HospitalEO hospitalEO);

	public Flux<HospitalEO> getAllHospitals();

	public Mono<HospitalEO> getHospitalById(ObjectId id);

	public Mono<UpdateResult> updateHospital(ObjectId id, HospitalEO hospitalEO);

	public Mono<HospitalEO> deletehospital(ObjectId id);
	
	Mono<String> getHospitalNameById(String hospitalId);

	Mono<Boolean> updatePasswordById(ObjectId id, String newPassword);
	Mono<HospitalEO> updateProfilePic(ObjectId id, String profilePic);
	
	 Mono<HospitalEO> findByEmail(String email);
	    
	    Mono<HospitalEO> findByContactPhone(String phone);
	  
}
