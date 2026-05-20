package training.iqgateway.service;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import training.iqgateway.entities.HospitalClaim;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.bson.types.ObjectId;

import com.mongodb.client.result.UpdateResult;

public interface HospitalClaimService {

    List<HospitalClaim> getAllClaims();

    Optional<HospitalClaim> getClaimById(String id);

    HospitalClaim createClaim(HospitalClaim claim);

    public Mono<UpdateResult> updateClaim(ObjectId id, HospitalClaim claimDetails);

    boolean deleteClaim(String id);
   
    List<HospitalClaim> getClaimsWhereInsurerIdIsNull();

	public Flux<HospitalClaim> getClaimByInsurerId(String id);

	public Flux<HospitalClaim> getPreAuthInitiatedClaims(String hospitalId);

	public Flux<HospitalClaim> getAdmittedCustomersClaims(String hospitalId);

	public Flux<HospitalClaim> getTrackingClaimsByHospitalId(String id);

	public Flux<HospitalClaim> getClaimsByInsurerStatusApproved();

	public Flux<HospitalClaim> getClaimsByInsurerStatusRejected();
//New method: Get patientId and name for patients with insurerStatus = PRE_AUTH_APPROVED
Flux<Map<String, String>> getApprovedPatients();

// New method: Update roomId and bedId by customerId in hospital claim
Mono<UpdateResult> updateRoomBedByClaimId(String claimId, String roomId, String bedId);
Optional<HospitalClaim> getClaimByCustomerId(String customerId);
Optional<HospitalClaim> getLatestClaimByCustomerId(String customerId);
}