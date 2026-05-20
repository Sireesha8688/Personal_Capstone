package training.iqgateway.service;

import java.util.List;
import java.util.Optional;

import org.bson.types.ObjectId;

import reactor.core.publisher.Mono;
import training.iqgateway.entities.AdminsEO;

public interface AdminService {

    List<AdminsEO> getAllAdmins();

    AdminsEO addAdmin(AdminsEO admin);

    AdminsEO updateAdmin(ObjectId id, AdminsEO admin);

    void deleteAdmin(ObjectId id);
    
    boolean updatePasswordById(ObjectId id, String newPassword);
    
 // In AdminService interface
    Optional<AdminsEO> findByEmail(String email);

    
    Optional<AdminsEO> getAdminById(ObjectId id);

    Mono<AdminsEO> updateProfilePic(ObjectId id, String profilePic);

    
}
