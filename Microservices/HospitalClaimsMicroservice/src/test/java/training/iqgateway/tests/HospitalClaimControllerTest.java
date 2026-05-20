package training.iqgateway.tests;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;

import org.springframework.boot.test.mock.mockito.MockBean;

import org.springframework.http.MediaType;

import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mongodb.client.result.UpdateResult;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import training.iqgateway.controller.HospitalClaimController;
import training.iqgateway.entities.HospitalClaim;
import training.iqgateway.entities.TreatmentDetails;
import training.iqgateway.service.HospitalClaimService;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(HospitalClaimController.class)
public class HospitalClaimControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private HospitalClaimService hospitalClaimService;

    private ObjectMapper mapper;

    // Using IDs from your data samples
    private final String claimId = "689214cd7488a9d028027e5e";
    private final ObjectId claimObjectId = new ObjectId(claimId);
    private final String hospitalId = "688708e7b3d48ebb31c28161";
    private final String insurerId = "687a017c3e994f1ed3ce17d3";
    private final String roomId = "6880cbe580b95c255d464144"; // Standard room
    private final String bedId = "G1-2"; // Bed in Standard room

    @BeforeEach
    public void setUp() {
        mapper = new ObjectMapper();
    }

    @Test
    public void testGetAllClaims() throws Exception {
        HospitalClaim claim = new HospitalClaim();
        claim.set_id(claimObjectId);
        claim.setHospitalId(hospitalId);
        claim.setCustomerName("Naveen");

        when(hospitalClaimService.getAllClaims()).thenReturn(List.of(claim));

        mockMvc.perform(get("/api/hospital/claims"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0]._id").value(claimId))
            .andExpect(jsonPath("$[0].hospitalId").value(hospitalId))
            .andExpect(jsonPath("$[0].customerName").value("Naveen"));
    }

    @Test
    public void testGetClaimById_Found() throws Exception {
        HospitalClaim claim = new HospitalClaim();
        claim.set_id(claimObjectId);
        claim.setHospitalId(hospitalId);
        claim.setCustomerName("Naveen");

        when(hospitalClaimService.getClaimById(claimId)).thenReturn(Optional.of(claim));

        mockMvc.perform(get("/api/hospital/claims/{id}", claimId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("_id").value(claimId))
            .andExpect(jsonPath("hospitalId").value(hospitalId))
            .andExpect(jsonPath("customerName").value("Naveen"));
    }

    @Test
    public void testGetClaimById_NotFound() throws Exception {
        when(hospitalClaimService.getClaimById(claimId)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/hospital/claims/{id}", claimId))
            .andExpect(status().isNotFound());
    }

    @Test
    public void testCreateClaim() throws Exception {
        HospitalClaim inputClaim = new HospitalClaim();
        inputClaim.setHospitalId(hospitalId);
        inputClaim.setCustomerName("Naveen");

        HospitalClaim savedClaim = new HospitalClaim();
        savedClaim.set_id(claimObjectId);
        savedClaim.setHospitalId(hospitalId);
        savedClaim.setCustomerName("Naveen");

        when(hospitalClaimService.createClaim(any(HospitalClaim.class))).thenReturn(savedClaim);

        mockMvc.perform(post("/api/hospital/claims")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(inputClaim)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("_id").value(claimId))
            .andExpect(jsonPath("customerName").value("Naveen"));
    }

//    @Test
//    public void testUpdateClaim_Success() throws Exception {
//        HospitalClaim update = new HospitalClaim();
//        update.setHospitalId(hospitalId);
//
//        UpdateResult updateResult = UpdateResult.acknowledged(1L, 1L, null);
//
//        when(hospitalClaimService.updateClaim(eq(claimObjectId), any(HospitalClaim.class)))
//            .thenReturn(Mono.just(updateResult));
//
//        mockMvc.perform(put("/api/hospital/claims/{id}", claimId)
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(mapper.writeValueAsString(update)))
//            .andExpect(status().isOk())
//            .andExpect(jsonPath("$.matchedCount").value(1))
//            .andExpect(jsonPath("$.modifiedCount").value(1));
//    }

//    @Test
//    public void testUpdateClaim_NotFound() throws Exception {
//        HospitalClaim update = new HospitalClaim();
//
//        when(hospitalClaimService.updateClaim(eq(claimObjectId), any(HospitalClaim.class)))
//            .thenReturn(Mono.empty());
//
//        mockMvc.perform(put("/api/hospital/claims/{id}", claimId)
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(mapper.writeValueAsString(update)))
//            .andExpect(status().isNotFound());
//    }

    @Test
    public void testDeleteClaim_Success() throws Exception {
        when(hospitalClaimService.deleteClaim(claimId)).thenReturn(true);

        mockMvc.perform(delete("/api/hospital/claims/{id}", claimId))
            .andExpect(status().isNoContent());
    }

    @Test
    public void testDeleteClaim_NotFound() throws Exception {
        when(hospitalClaimService.deleteClaim(claimId)).thenReturn(false);

        mockMvc.perform(delete("/api/hospital/claims/{id}", claimId))
            .andExpect(status().isNotFound());
    }

    @Test
    public void testGetClaimsWithNoInsurer() throws Exception {
        HospitalClaim claim = new HospitalClaim();
        claim.setHospitalId(hospitalId);

        when(hospitalClaimService.getClaimsWhereInsurerIdIsNull()).thenReturn(List.of(claim));

        mockMvc.perform(get("/api/hospital/claims/no-insurer"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].hospitalId").value(hospitalId));
    }
    
//    @Test
//    public void testGetClaimByInsurerId() throws Exception {
//        HospitalClaim claim = new HospitalClaim();
//        claim.setHospitalId(hospitalId);
//        claim.setInsurerId(insurerId);
//
//        when(hospitalClaimService.getClaimByInsurerId(insurerId))
//            .thenReturn(Flux.just(claim));
//
//        mockMvc.perform(get("/api/hospital/claims/insurer")
//            .param("InsurerId", insurerId))
//            .andExpect(status().isOk())
//            .andExpect(jsonPath("$[0].hospitalId").value(hospitalId))
//            .andExpect(jsonPath("$[0].insurerId").value(insurerId));
//    }

//    @Test
//    public void testGetPreAuthInitiatedClaims() throws Exception {
//        HospitalClaim claim = new HospitalClaim();
//        claim.setHospitalId(hospitalId);
//
//        when(hospitalClaimService.getPreAuthInitiatedClaims(hospitalId))
//            .thenReturn(Flux.just(claim));
//
//        mockMvc.perform(get("/api/hospital/claims/initiated")
//            .param("HospitalId", hospitalId))
//            .andExpect(status().isOk())
//            .andExpect(jsonPath("$[0].hospitalId").value(hospitalId));
//    }

//    @Test
//    public void testGetAdmittedCustomersClaims() throws Exception {
//        HospitalClaim claim = new HospitalClaim();
//        claim.setHospitalId(hospitalId);
//
//        when(hospitalClaimService.getAdmittedCustomersClaims(hospitalId))
//            .thenReturn(Flux.just(claim));
//
//        mockMvc.perform(get("/api/hospital/claims/admitted")
//            .param("HospitalId", hospitalId))
//            .andExpect(status().isOk())
//            .andExpect(jsonPath("$[0].hospitalId").value(hospitalId));
//    }

//    @Test
//    public void testGetTrackingClaimsByHospitalId() throws Exception {
//        HospitalClaim claim = new HospitalClaim();
//        claim.setHospitalId(hospitalId);
//
//        when(hospitalClaimService.getTrackingClaimsByHospitalId(hospitalId))
//            .thenReturn(Flux.just(claim));
//
//        mockMvc.perform(get("/api/hospital/claims/track")
//            .param("HospitalId", hospitalId))
//            .andExpect(status().isOk())
//            .andExpect(jsonPath("$[0].hospitalId").value(hospitalId));
//    }
    
//    @Test
//    public void testGetClaimsInsurerApproved() throws Exception {
//        HospitalClaim claim = new HospitalClaim();
//        claim.setHospitalId(hospitalId);
//        claim.setInsurerStatus("PRE_AUTH_APPROVED");
//
//        when(hospitalClaimService.getClaimsByInsurerStatusApproved())
//            .thenReturn(Flux.just(claim));
//
//        mockMvc.perform(get("/api/hospital/claims/insurer-approved"))
//            .andExpect(status().isOk())
//            .andExpect(jsonPath("$[0].hospitalId").value(hospitalId))
//            .andExpect(jsonPath("$[0].insurerStatus").value("PRE_AUTH_APPROVED"));
//    }

//    @Test
//    public void testGetApprovedPatientList() throws Exception {
//        Map<String, String> patient = Map.of("patientId", claimId, "patientName", "Naveen");
//
//        when(hospitalClaimService.getApprovedPatients())
//            .thenReturn(Flux.just(patient));
//
//        mockMvc.perform(get("/api/hospital/claims/insurer-approved/patient-list"))
//            .andExpect(status().isOk())
//            .andExpect(jsonPath("$[0].patientId").value(claimId))
//            .andExpect(jsonPath("$[0].patientName").value("Naveen"));
//    }

//    @Test
//    public void testUpdateRoomBedForClaim_Success() throws Exception {
//        UpdateResult updateResult = UpdateResult.acknowledged(1L, 1L, null);
//
//        when(hospitalClaimService.updateRoomBedByClaimId(claimId, roomId, bedId))
//            .thenReturn(Mono.just(updateResult));
//
//        mockMvc.perform(put("/api/hospital/claims/updateRoomBed")
//            .param("claimId", claimId)
//            .param("roomId", roomId)
//            .param("bedId", bedId))
//            .andExpect(status().isOk())
//            .andExpect(jsonPath("matchedCount").value(1));
//    }

//    @Test
//    public void testUpdateRoomBedForClaim_NotFound() throws Exception {
//        when(hospitalClaimService.updateRoomBedByClaimId(claimId, roomId, bedId))
//            .thenReturn(Mono.empty());
//
//        mockMvc.perform(put("/api/hospital/claims/updateRoomBed")
//            .param("claimId", claimId)
//            .param("roomId", roomId)
//            .param("bedId", bedId))
//            .andExpect(status().isNotFound());
//    }

    @Test
    public void testGetCurrentRoomBedForClaim_Found() throws Exception {
        HospitalClaim claim = new HospitalClaim();
        TreatmentDetails td = new TreatmentDetails();
        td.setRoomId(roomId);
        td.setBedId(bedId);
        claim.setTreatmentDetails(td);

        when(hospitalClaimService.getClaimById(claimId)).thenReturn(Optional.of(claim));

        mockMvc.perform(get("/api/hospital/claims/{claimId}/currentRoomBed", claimId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.roomId").value(roomId))
            .andExpect(jsonPath("$.bedId").value(bedId));
    }

    @Test
    public void testGetCurrentRoomBedForClaim_NotFound() throws Exception {
        when(hospitalClaimService.getClaimById(claimId)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/hospital/claims/{claimId}/currentRoomBed", claimId))
            .andExpect(status().isNotFound())
            .andExpect(content().string("Claim not found"));
    }

    @Test
    public void testGetClaimByCustomerId_Found() throws Exception {
        HospitalClaim claim = new HospitalClaim();
        claim.setCustomerId("689213719a591196013960b7");

        when(hospitalClaimService.getClaimByCustomerId("689213719a591196013960b7")).thenReturn(Optional.of(claim));

        mockMvc.perform(get("/api/hospital/claims/by-customer/{customerId}", "689213719a591196013960b7"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("customerId").value("689213719a591196013960b7"));
    }

    @Test
    public void testGetClaimByCustomerId_NotFound() throws Exception {
        when(hospitalClaimService.getClaimByCustomerId("nonexistent")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/hospital/claims/by-customer/{customerId}", "nonexistent"))
            .andExpect(status().isNotFound());
    }

    @Test
    public void testGetLatestClaimByCustomerId_Found() throws Exception {
        HospitalClaim claim = new HospitalClaim();
        claim.setCustomerId("689213719a591196013960b7");

        when(hospitalClaimService.getLatestClaimByCustomerId("689213719a591196013960b7")).thenReturn(Optional.of(claim));

        mockMvc.perform(get("/api/hospital/claims/latest-by-customer/{customerId}", "689213719a591196013960b7"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("customerId").value("689213719a591196013960b7"));
    }

    @Test
    public void testGetLatestClaimByCustomerId_NotFound() throws Exception {
        when(hospitalClaimService.getLatestClaimByCustomerId("nonexistent")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/hospital/claims/latest-by-customer/{customerId}", "nonexistent"))
            .andExpect(status().isNotFound());
    }

    @Test
    public void testGetDischargeStatusByClaimId_Found() throws Exception {
        HospitalClaim claim = new HospitalClaim();
        TreatmentDetails td = new TreatmentDetails();
        td.setIsDischarged(true);
        Date dischargeDate = new Date();
        td.setDateOfDischarge(dischargeDate);
        claim.setTreatmentDetails(td);

        when(hospitalClaimService.getClaimById(claimId)).thenReturn(Optional.of(claim));

        mockMvc.perform(get("/api/hospital/claims/{claimId}/discharge-status", claimId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("claimId").value(claimId))
            .andExpect(jsonPath("isDischarged").value(true))
            .andExpect(jsonPath("dateOfDischarge").exists());
    }

    @Test
    public void testGetDischargeStatusByClaimId_NotFound() throws Exception {
        when(hospitalClaimService.getClaimById(claimId)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/hospital/claims/{claimId}/discharge-status", claimId))
            .andExpect(status().isNotFound());
    }
}
