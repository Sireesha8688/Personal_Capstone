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
import training.iqgateway.entities.AdminsEO;
import training.iqgateway.repository.AdminRepository;
import training.iqgateway.service.AdminService;
@Service
public class AdminServiceImpl implements AdminService {

    @Autowired
    private AdminRepository adminRepository;

    
    @Autowired
    private final MongoTemplate mongoTemplate;
    
    
    @Autowired
    private ReactiveMongoTemplate reactiveMongoTemplate;

    
    @Autowired
    public AdminServiceImpl(MongoTemplate mongoTemplate, AdminRepository adminRepository) {
        this.mongoTemplate = mongoTemplate;
        this.adminRepository = adminRepository;
    }
    @Override
    public List<AdminsEO> getAllAdmins() {
        return adminRepository.findAll();
    }

    @Override
    public AdminsEO addAdmin(AdminsEO admin) {
        // MongoDB will generate _id if null
        return adminRepository.save(admin);
    }

    @Override
    public AdminsEO updateAdmin(ObjectId id, AdminsEO admin) {
        Optional<AdminsEO> existingOpt = adminRepository.findById(id);
        if (existingOpt.isPresent()) {
            AdminsEO existing = existingOpt.get();
            existing.setName(admin.getName());
            existing.setEmail(admin.getEmail());
            existing.setPassword(admin.getPassword());
            existing.setPhone(admin.getPhone());
            existing.setProfilepic(admin.getProfilepic());
            return adminRepository.save(existing);
        }
        return null; // or throw custom exception for not found
    }


    @Override
    public void deleteAdmin(ObjectId id) {
        adminRepository.deleteById(id);
    }

    @Override
    public boolean updatePasswordById(ObjectId id, String newPassword) {
        Query query = new Query(Criteria.where("_id").is(id));
        Update update = new Update().set("password", newPassword);
        var updateResult = mongoTemplate.updateFirst(query, update, AdminsEO.class);
        return updateResult.getModifiedCount() > 0;
    }
    
 // In AdminServiceImpl
    @Override
    public Optional<AdminsEO> findByEmail(String email) {
        return adminRepository.findByEmailIgnoreCase(email);
    }

    @Override
    public Optional<AdminsEO> getAdminById(ObjectId id) {
        return adminRepository.findById(id);
    }
    
    @Override
    public Mono<AdminsEO> updateProfilePic(ObjectId id, String profilePic) {
        if (id == null || profilePic == null || profilePic.isBlank()) {
            return Mono.empty();
        }
        Query query = new Query(Criteria.where("_id").is(id));
        Update update = new Update().set("profilepic", profilePic);

        // Return the updated entity with new profilepic using reactive template and returning new document
        return reactiveMongoTemplate.findAndModify(
                query,
                update,
                FindAndModifyOptions.options().returnNew(true),
                AdminsEO.class);
    }
}


