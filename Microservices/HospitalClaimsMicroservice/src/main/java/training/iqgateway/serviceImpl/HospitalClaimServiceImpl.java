package training.iqgateway.serviceImpl;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mongodb.client.result.UpdateResult;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import training.iqgateway.entities.HospitalClaim;
import training.iqgateway.entities.Notification;
import training.iqgateway.repository.HospitalClaimRepository;
import training.iqgateway.service.HospitalClaimService;
import training.iqgateway.service.NotificationService;

@Service
public class HospitalClaimServiceImpl implements HospitalClaimService {

    @Autowired
    private HospitalClaimRepository repo;
    
    @Autowired
    private ReactiveMongoTemplate reactiveMongoTemplate;

    @Autowired
    private NotificationService notificationService;  // Inject your NotificationService

    @Override
    public List<HospitalClaim> getAllClaims() {
        return repo.findAll();
    }

    @Override
    public Optional<HospitalClaim> getClaimById(String id) {
        if (!ObjectId.isValid(id)) {
            return Optional.empty();
        }
        return repo.findById(new ObjectId(id));
    }

    @Override
    public HospitalClaim createClaim(HospitalClaim claim) {
        claim.set_id(null); // Let Mongo generate new ObjectId
        return repo.save(claim);
    }

    // Improved updateClaim to detect changes and trigger notifications
    @Override
    public Mono<UpdateResult> updateClaim(ObjectId id, HospitalClaim claimDetails) {
        Query query = new Query(Criteria.where("_id").is(id));
        Mono<HospitalClaim> existingClaimMono = reactiveMongoTemplate.findOne(query, HospitalClaim.class);

        return existingClaimMono.flatMap(existingClaim -> {

            // Extract old values for comparison
            Boolean oldIsDischarged = (existingClaim.getTreatmentDetails() != null)
                    ? existingClaim.getTreatmentDetails().getIsDischarged()
                    : null;
            String oldInsurerStatus = existingClaim.getInsurerStatus();

            // Extract new values to check after applying update
            Boolean newIsDischarged = (claimDetails.getTreatmentDetails() != null)
                    ? claimDetails.getTreatmentDetails().getIsDischarged()
                    : null;
            String newInsurerStatus = claimDetails.getInsurerStatus();

            // Prepare the update object excluding _id
            Update update = new Update();
            @SuppressWarnings("unchecked")
            Map<String, Object> map = new ObjectMapper().convertValue(claimDetails, Map.class);
            map.forEach((key, value) -> {
                if (value != null && !key.equals("_id")) {
                    update.set(key, value);
                }
            });

            // Apply the update (upsert false)
            Mono<UpdateResult> updateResultMono = reactiveMongoTemplate.updateFirst(query, update, HospitalClaim.class);

            return updateResultMono.flatMap(result -> {

                // After updating, if conditions satisfied, create notifications
                // Note: NotificationService might be blocking. Ensure to adapt for your environment.

                Mono<Void> dischargeNotificationMono = Mono.empty();
                if (Boolean.TRUE.equals(newIsDischarged) && (oldIsDischarged == null || !oldIsDischarged)) {
                    dischargeNotificationMono = Mono.fromRunnable(() -> {
                        createDischargeNotification(existingClaim.get_id_asString(), 
                            claimDetails.getTreatmentDetails().getDateOfDischarge());
                    });
                }

                Mono<Void> claimApprovedNotificationMono = Mono.empty();
                if ("CLAIM_APPROVED".equalsIgnoreCase(newInsurerStatus)
                        && (oldInsurerStatus == null || !oldInsurerStatus.equalsIgnoreCase("CLAIM_APPROVED"))) {
                    claimApprovedNotificationMono = Mono.fromRunnable(() -> {
                        createClaimApprovedNotification(existingClaim.get_id_asString());
                    });
                }

                return dischargeNotificationMono
                        .then(claimApprovedNotificationMono)
                        .then(Mono.just(result));
            });
        });
    }

    // Helper to create discharge notification
    private void createDischargeNotification(String patientId, Date dischargeDate) {
        Notification notification = new Notification();
        notification.setPatientId(patientId);  // <-- Use claim's _id as patientId here
        notification.setTitle("Patient Discharged");
        String dateStr = (dischargeDate != null) ? dischargeDate.toString() : "N/A";
        notification.setMessage("The patient has been discharged on " + dateStr);
        notification.setType("DISCHARGED");
        notification.setRead(false);
        notification.setCreatedAt(new Date());

        notificationService.createNotification(notification);
    }

    // Helper to create claim approved notification
    private void createClaimApprovedNotification(String patientId) {
        Notification notification = new Notification();
        notification.setPatientId(patientId);  // <-- Use claim's _id as patientId here
        notification.setTitle("Claim Approved");
        notification.setMessage("Your insurance claim has been approved.");
        notification.setType("CLAIM_APPROVED");
        notification.setRead(false);
        notification.setCreatedAt(new Date());

        notificationService.createNotification(notification);
    }

    @Override
    public boolean deleteClaim(String id) {
        if (!ObjectId.isValid(id)) {
            return false;
        }
        if (repo.existsById(new ObjectId(id))) {
            repo.deleteById(new ObjectId(id));
            return true;
        }
        return false;
    }
    
    @Override
    public List<HospitalClaim> getClaimsWhereInsurerIdIsNull() {
        return repo.findByInsurerIdIsNull();
    }
    
    @Override
    public Flux<HospitalClaim> getClaimByInsurerId(String id) {
        List<String> excludedStatuses = List.of(
            "PRE_AUTH_INITIATED", 
            "CASH_BASED_ADMISSION", 
            "ADMITTED", 
            "CLAIM_SETTLED"
        );

        Query query = new Query(
            Criteria.where("insurerId").is(id)
                    .and("hospitalStatus").nin(excludedStatuses)
        );
        return reactiveMongoTemplate.find(query, HospitalClaim.class);
    }
    
    @Override
    public Flux<HospitalClaim> getTrackingClaimsByHospitalId(String id) {
        List<String> excludedStatuses = List.of(
            "PRE_AUTH_INITIATED", 
            "CASH_BASED_ADMISSION", 
            "ADMITTED", 
            "CLAIM_SETTLED"
        );

        Query query = new Query(
            Criteria.where("hospitalId").is(id)
                    .and("hospitalStatus").nin(excludedStatuses)
        );
        return reactiveMongoTemplate.find(query, HospitalClaim.class);
    }

    @Override
    public Flux<HospitalClaim> getPreAuthInitiatedClaims(String hospitalId) {
        Query query = new Query(Criteria.where("hospitalId").is(hospitalId).and("insurerStatus").is("PRE_AUTH_APPROVED").and("hospitalStatus").is("PRE_AUTH_INITIATED"));
        return reactiveMongoTemplate.find(query, HospitalClaim.class);
    }
    
    @Override
    public Flux<HospitalClaim> getAdmittedCustomersClaims(String hospitalId) {
        Query query = new Query(Criteria.where("hospitalId").is(hospitalId).and("insurerStatus").is("PRE_AUTH_APPROVED").and("hospitalStatus").is("ADMITTED"));
        return reactiveMongoTemplate.find(query, HospitalClaim.class);
    }
    
    @Override
    public Flux<HospitalClaim> getClaimsByInsurerStatusApproved() {
        Query query = new Query(Criteria.where("insurerStatus").is("PRE_AUTH_APPROVED"));
        return reactiveMongoTemplate.find(query, HospitalClaim.class);
    }

    @Override
    public Flux<HospitalClaim> getClaimsByInsurerStatusRejected() {
        Query query = new Query(Criteria.where("insurerStatus").is("PRE_AUTH_REJECTED"));
        return reactiveMongoTemplate.find(query, HospitalClaim.class);
    }

    @Override
    public Flux<Map<String, String>> getApprovedPatients() {
        Query query = new Query(Criteria.where("insurerStatus").is("PRE_AUTH_APPROVED"));
        return reactiveMongoTemplate.find(query, HospitalClaim.class)
                .map(claim -> Map.of(
                        "patientId", claim.get_id_asString(),
                        "patientName", claim.getCustomerName()
                ));
    }

    public Mono<UpdateResult> updateRoomBedByClaimId(String claimId, String roomId, String bedId) {
        Query query = new Query(Criteria.where("_id").is(new ObjectId(claimId)));
        Update update = new Update()
            .set("treatmentDetails.roomId", roomId)
            .set("treatmentDetails.bedId", bedId)
            .set("updatedAt", new Date());

        return reactiveMongoTemplate.updateFirst(query, update, HospitalClaim.class);
    }


    @Override
    public Optional<HospitalClaim> getClaimByCustomerId(String customerId) {
        Query query = new Query(Criteria.where("customerId").is(customerId));
        List<HospitalClaim> claims = reactiveMongoTemplate.find(query, HospitalClaim.class).collectList().block();
        if (claims != null && !claims.isEmpty()) {
            return Optional.ofNullable(claims.get(0));
        }
        return Optional.empty();
    }

    @Override
    public Optional<HospitalClaim> getLatestClaimByCustomerId(String customerId) {
        Query query = new Query(Criteria.where("customerId").is(customerId));
        query.with(Sort.by(Sort.Direction.DESC, "createdAt"));
        HospitalClaim latestClaim = reactiveMongoTemplate.findOne(query, HospitalClaim.class).block();
        return Optional.ofNullable(latestClaim);
    }
}
