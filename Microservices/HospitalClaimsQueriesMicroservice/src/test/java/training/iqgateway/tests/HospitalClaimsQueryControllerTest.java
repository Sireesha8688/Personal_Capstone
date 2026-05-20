package training.iqgateway.tests;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Arrays;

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

import reactor.core.publisher.Mono;

import training.iqgateway.controller.HospitalClaimsQueryController;
import training.iqgateway.entities.DocumentDetailEO;
import training.iqgateway.entities.HospitalClaimsQuery;
import training.iqgateway.entities.Query;
import training.iqgateway.service.HospitalClaimsQueryService;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(HospitalClaimsQueryController.class)
public class HospitalClaimsQueryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private HospitalClaimsQueryService hospitalClaimsQueryService;

    private ObjectMapper mapper;

    private final String validQueryId = "6890b87cca99b4ba28dd1093";
    private final ObjectId validQueryObjectId = new ObjectId(validQueryId);
    private final String claimRaisedIdSample = "6890b50495a67a87fe14195c";

    private HospitalClaimsQuery sampleQuery;

    @BeforeEach
    public void setup() {
        mapper = new ObjectMapper();

        DocumentDetailEO docDetail = new DocumentDetailEO();
        docDetail.setFileName("bill1.pdf");
        docDetail.setFileUrl("http://example.com/bill1.pdf");

        Query query = new Query();
        query.setQueryId(1);
        query.setQueryText("Send All the bills");
        query.setQueryRequest("Attach All the bills Along with Discharge Summary");
        query.setAttachmentRequired(true);
        query.setDateRaised(new Date(1754314876252L));
        query.setQueryResponse("please check All the Bills And Approve the claim");
        query.setAttachment(Arrays.asList(docDetail));

        sampleQuery = new HospitalClaimsQuery();
        sampleQuery.set_id(validQueryObjectId);
        sampleQuery.setClaimRaisedId(claimRaisedIdSample);
        sampleQuery.setRaisedByInsurerId("687a017c3e994f1ed3ce17d3");
        sampleQuery.setQueryStatus("OPEN");
        sampleQuery.setQuery(Arrays.asList(query));
        sampleQuery.setCreatedAt(new Date(1754314876252L));
        sampleQuery.setUpdatedAt(new Date(1754314953903L));
    }

    @Test
    void testGetAllQueries() throws Exception {
        when(hospitalClaimsQueryService.getAllQueries()).thenReturn(List.of(sampleQuery));

        mockMvc.perform(get("/api/hospitalqueries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]._id").value(validQueryId))
                .andExpect(jsonPath("$[0].claimRaisedId").value(claimRaisedIdSample))
                .andExpect(jsonPath("$[0].queryStatus").value("OPEN"))
                .andExpect(jsonPath("$[0].query[0].queryText").value("Send All the bills"));
    }

    @Test
    void testGetQueryById_Found() throws Exception {
        when(hospitalClaimsQueryService.getQueryById(validQueryId)).thenReturn(Optional.of(sampleQuery));

        mockMvc.perform(get("/api/hospitalqueries/{id}", validQueryId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("_id").value(validQueryId))
                .andExpect(jsonPath("claimRaisedId").value(claimRaisedIdSample));
    }

    @Test
    void testGetQueryById_NotFound() throws Exception {
        when(hospitalClaimsQueryService.getQueryById(validQueryId)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/hospitalqueries/{id}", validQueryId))
                .andExpect(status().isNotFound());
    }

//    @Test
//    void testCreateQuery() throws Exception {
//        HospitalClaimsQuery inputQuery = sampleQuery;
//        inputQuery.set_id(null); // usually the ID is null on creation
//
//        HospitalClaimsQuery createdQuery = sampleQuery;
//
//        when(hospitalClaimsQueryService.createQuery(any(HospitalClaimsQuery.class))).thenReturn(createdQuery);
//
//        mockMvc.perform(post("/api/hospitalqueries")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(mapper.writeValueAsString(inputQuery)))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("_id").value(validQueryId))
//                .andExpect(jsonPath("claimRaisedId").value(claimRaisedIdSample));
//    }

    @Test
    void testUpdateQuery_Success() throws Exception {
        HospitalClaimsQuery updateQuery = sampleQuery;
        updateQuery.setQueryStatus("CLOSED");

        when(hospitalClaimsQueryService.updateQuery(eq(validQueryId), any(HospitalClaimsQuery.class)))
                .thenReturn(Optional.of(updateQuery));

        mockMvc.perform(put("/api/hospitalqueries/{id}", validQueryId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(updateQuery)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("queryStatus").value("CLOSED"));
    }

    @Test
    void testUpdateQuery_NotFound() throws Exception {
        HospitalClaimsQuery updateQuery = sampleQuery;
        updateQuery.setQueryStatus("CLOSED");

        when(hospitalClaimsQueryService.updateQuery(eq(validQueryId), any(HospitalClaimsQuery.class)))
                .thenReturn(Optional.empty());

        mockMvc.perform(put("/api/hospitalqueries/{id}", validQueryId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(updateQuery)))
                .andExpect(status().isNotFound());
    }

//    @Test
//    void testUpdateQueryById_Success() throws Exception {
//        UpdateResult updateResult = UpdateResult.acknowledged(1L, 1L, null);
//
//        when(hospitalClaimsQueryService.updateQueryById(eq(validQueryObjectId), any(HospitalClaimsQuery.class)))
//                .thenReturn(Mono.just(updateResult));
//
//        mockMvc.perform(put("/api/hospitalqueries/query/{id}", validQueryId)
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(mapper.writeValueAsString(sampleQuery)))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("matchedCount").value(1))
//                .andExpect(jsonPath("modifiedCount").value(1));
//    }

//    @Test
//    void testUpdateQueryById_NotFound() throws Exception {
//        when(hospitalClaimsQueryService.updateQueryById(eq(validQueryObjectId), any(HospitalClaimsQuery.class)))
//                .thenReturn(Mono.empty());
//
//        mockMvc.perform(put("/api/hospitalqueries/query/{id}", validQueryId)
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(mapper.writeValueAsString(sampleQuery)))
//                .andExpect(status().isNotFound());
//    }

    @Test
    void testDeleteQuery_Success() throws Exception {
        when(hospitalClaimsQueryService.deleteQuery(validQueryId)).thenReturn(true);

        mockMvc.perform(delete("/api/hospitalqueries/{id}", validQueryId))
                .andExpect(status().isNoContent());
    }

    @Test
    void testDeleteQuery_NotFound() throws Exception {
        when(hospitalClaimsQueryService.deleteQuery(validQueryId)).thenReturn(false);

        mockMvc.perform(delete("/api/hospitalqueries/{id}", validQueryId))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetQueriesByClaimRaisedId_Found() throws Exception {
        when(hospitalClaimsQueryService.getQueriesByClaimRaisedId(claimRaisedIdSample))
                .thenReturn(List.of(sampleQuery));

        mockMvc.perform(get("/api/hospitalqueries/claimraised/{claimRaisedId}", claimRaisedIdSample))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].claimRaisedId").value(claimRaisedIdSample));
    }

    @Test
    void testGetQueriesByClaimRaisedId_NoContent() throws Exception {
        when(hospitalClaimsQueryService.getQueriesByClaimRaisedId(claimRaisedIdSample))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/hospitalqueries/claimraised/{claimRaisedId}", claimRaisedIdSample))
                .andExpect(status().isNoContent());
    }
}
