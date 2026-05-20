package training.iqgateway.controller;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.mongodb.client.result.UpdateResult;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import training.iqgateway.entities.HospitalClaim;
import training.iqgateway.service.HospitalClaimService;

@RestController
@RequestMapping("/api/hospital")
public class HospitalClaimController {

    @Autowired
    private HospitalClaimService hospitalClaimService;

    // Get all claims
    @GetMapping("/claims")
    public List<HospitalClaim> getAllClaims() {
        return hospitalClaimService.getAllClaims();
    }

    // Get claim by _id
    @GetMapping("/claims/{id}")
    public ResponseEntity<HospitalClaim> getClaimById(@PathVariable String id) {
        Optional<HospitalClaim> claimOpt = hospitalClaimService.getClaimById(id);
        return claimOpt.map(ResponseEntity::ok)
                       .orElse(ResponseEntity.notFound().build());
    }

    // Create claim
    @PostMapping("/claims")
    public ResponseEntity<HospitalClaim> createClaim(@RequestBody HospitalClaim claim) {
        HospitalClaim created = hospitalClaimService.createClaim(claim);
        return ResponseEntity.ok(created);
    }

    // Update claim
    @PutMapping("/claims/{id}")
    public Mono<ResponseEntity<UpdateResult>> updateClaim(
    		@PathVariable String id,
            @RequestBody HospitalClaim claim) {
    	ObjectId objectId = new ObjectId(id);
        return hospitalClaimService.updateClaim(objectId, claim).map(ResponseEntity::ok)
				.defaultIfEmpty(ResponseEntity.notFound().build());
    }

    // Delete claim
    @DeleteMapping("/claims/{id}")
    public ResponseEntity<Void> deleteClaim(@PathVariable String id) {
        boolean deleted = hospitalClaimService.deleteClaim(id);
        if (deleted) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/claims/no-insurer")
    public List<HospitalClaim> getClaimsWithNoInsurer() {
        return hospitalClaimService.getClaimsWhereInsurerIdIsNull();
    }
    
    @GetMapping("/claims/insurer")
    public Flux<HospitalClaim> getClaimByInsurerId(@RequestParam(value = "InsurerId", required = true) String id) {
        return hospitalClaimService.getClaimByInsurerId(id);
    }
    
    @GetMapping("/claims/initiated")
    public Flux<HospitalClaim> getPreAuthInitiatedClaims(@RequestParam(value = "HospitalId", required = true) String hospitalId) {
        return hospitalClaimService.getPreAuthInitiatedClaims(hospitalId);
    }
    
    @GetMapping("/claims/admitted")
    public Flux<HospitalClaim> getAdmittedCustomersClaims(@RequestParam(value = "HospitalId", required = true) String hospitalId) {
        return hospitalClaimService.getAdmittedCustomersClaims(hospitalId);
    }
    
    @GetMapping("/claims/track")
    public Flux<HospitalClaim> getTrackingClaimsByHospitalId(@RequestParam(value = "HospitalId", required = true) String hospitalId) {
        return hospitalClaimService.getTrackingClaimsByHospitalId(hospitalId);
    }
    
    // New endpoint to get claims with insurerStatus "PRE_AUTH_APPROVED"
    @GetMapping("/claims/insurer-approved")
    public Flux<HospitalClaim> getClaimsInsurerApproved() {
        return hospitalClaimService.getClaimsByInsurerStatusApproved();
    }
    
    @GetMapping("/claims/insurer-approved/patient-list")
    public Flux<Map<String, String>> getApprovedPatientList() {
        return hospitalClaimService.getApprovedPatients();
    }

    // Update roomId and bedId for a claim by customerId
    @PutMapping("/claims/updateRoomBed")
    public Mono<ResponseEntity<UpdateResult>> updateRoomBedForClaim(
            @RequestParam String claimId,
            @RequestParam String roomId,
            @RequestParam String bedId) {
        return hospitalClaimService.updateRoomBedByClaimId(claimId, roomId, bedId)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/claims/{claimId}/currentRoomBed")
    public ResponseEntity<?> getCurrentRoomBedForClaim(@PathVariable String claimId) {
        Optional<HospitalClaim> claimOpt = hospitalClaimService.getClaimById(claimId);
        if (claimOpt.isPresent()) {
            HospitalClaim claim = claimOpt.get();
            Map<String, String> roomBed = Map.of(
                "roomId", claim.getTreatmentDetails() != null ? claim.getTreatmentDetails().getRoomId() : "",
                "bedId", claim.getTreatmentDetails() != null ? claim.getTreatmentDetails().getBedId() : ""
            );
            return ResponseEntity.ok(roomBed);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Claim not found");
        }
    }
    
    
    @GetMapping("/claims/by-customer/{customerId}")
    public ResponseEntity<?> getClaimByCustomerId(@PathVariable String customerId) {
        Optional<HospitalClaim> claimOpt = hospitalClaimService.getClaimByCustomerId(customerId);
        if (claimOpt.isPresent()) {
            return ResponseEntity.ok(claimOpt.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No hospital Claim found for customerId: " + customerId);
        }
    }

    
    @GetMapping("/claims/latest-by-customer/{customerId}")
    public ResponseEntity<?> getLatestClaimByCustomerId(@PathVariable String customerId) {
        Optional<HospitalClaim> claimOpt = hospitalClaimService.getLatestClaimByCustomerId(customerId);
        if (claimOpt.isPresent()) {
            return ResponseEntity.ok(claimOpt.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                 .body("No hospital claim records found for customerId: " + customerId);
        }
    }

    @GetMapping("/claims/{claimId}/discharge-status")
    public ResponseEntity<?> getDischargeStatusByClaimId(@PathVariable String claimId) {
        Optional<HospitalClaim> claimOpt = hospitalClaimService.getClaimById(claimId);
        if (claimOpt.isPresent()) {
            HospitalClaim claim = claimOpt.get();
            Boolean isDischarged = claim.getTreatmentDetails() != null ? claim.getTreatmentDetails().getIsDischarged() : null;
            Date dischargeDate = claim.getTreatmentDetails() != null ? claim.getTreatmentDetails().getDateOfDischarge() : null;
            boolean discharged = isDischarged != null && isDischarged;

            Map<String, Object> response = Map.of(
                "claimId", claimId,
                "isDischarged", discharged,
                "dateOfDischarge", dischargeDate
            );
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Claim not found with claimId: " + claimId);
        }
    }



}

