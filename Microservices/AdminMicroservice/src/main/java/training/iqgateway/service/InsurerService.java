package training.iqgateway.service;

import java.util.List;
import java.util.Optional;

import org.bson.types.ObjectId;

import reactor.core.publisher.Mono;
import training.iqgateway.entities.InsurersEO;

public interface InsurerService {
    InsurersEO addInsurer(InsurersEO insurer);
    List<InsurersEO> getAllInsurers();
    Optional<InsurersEO> getInsurerById(ObjectId id);
    InsurersEO updateInsurer(ObjectId id, InsurersEO insurer);
    void deleteInsurer(ObjectId id);
    
 // In InsurerService interface
    boolean updatePasswordById(ObjectId id, String newPassword);

    Mono<InsurersEO> updateProfilePic(ObjectId id, String profilePic);
    Optional<InsurersEO> findByEmail(String email);


}
