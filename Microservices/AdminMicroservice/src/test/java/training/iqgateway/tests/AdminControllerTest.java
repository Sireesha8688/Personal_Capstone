package training.iqgateway.tests;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;

import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration;

import org.springframework.http.MediaType;

import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import training.iqgateway.controller.AdminController;
import training.iqgateway.entities.AdminsEO;
import training.iqgateway.service.AdminService;
import training.iqgateway.service.CoverService;
import training.iqgateway.service.InsurerService;
import training.iqgateway.service.PolicyService;
import training.iqgateway.service.RoomBookingService;
import training.iqgateway.service.RoomService;
import training.iqgateway.service.RoomTransferService;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AdminController.class,
            excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class
            })
public class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // Mock all service dependencies injected in AdminController
    @MockBean
    private AdminService adminService;

    @MockBean
    private CoverService coverServiceRef;

    @MockBean
    private InsurerService insurerServiceRef;

    @MockBean
    private PolicyService policyServiceRef;

    @MockBean
    private RoomService roomService;

    @MockBean
    private RoomBookingService roomBookingService;

    @MockBean
    private RoomTransferService roomTransferService;

    private ObjectMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new ObjectMapper();
    }

    @Test
    void testGetAllAdmins() throws Exception {
        AdminsEO admin = new AdminsEO();
        admin.set_id(new ObjectId("64c198fa3466a72bfadb681c"));
        admin.setName("John Doe");
        admin.setEmail("john@example.com");

        when(adminService.getAllAdmins()).thenReturn(List.of(admin));

        mockMvc.perform(get("/api/admin/getAllAdmins"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].name").value("John Doe"))
            .andExpect(jsonPath("$[0]._id").value("64c198fa3466a72bfadb681c"));
    }

    @Test
    void testAddAdmin() throws Exception {
        AdminsEO admin = new AdminsEO();
        admin.setName("Jane");
        admin.setEmail("jane@example.com");
        admin.setPassword("pass123");

        AdminsEO createdAdmin = new AdminsEO();
        createdAdmin.set_id(new ObjectId("64c198fa3466a72bfadb681d"));
        createdAdmin.setName(admin.getName());
        createdAdmin.setEmail(admin.getEmail());

        when(adminService.addAdmin(any(AdminsEO.class))).thenReturn(createdAdmin);

        mockMvc.perform(post("/api/admin/addAdmin")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(admin)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.name").value("Jane"))
            .andExpect(jsonPath("$._id").value("64c198fa3466a72bfadb681d"));
    }

    @Test
    void testUpdateAdmin_ValidId() throws Exception {
        String id = "64c198fa3466a72bfadb681c";

        AdminsEO admin = new AdminsEO();
        admin.setName("Updated Name");

        AdminsEO updatedAdmin = new AdminsEO();
        updatedAdmin.set_id(new ObjectId(id));
        updatedAdmin.setName("Updated Name");

        when(adminService.updateAdmin(eq(new ObjectId(id)), any(AdminsEO.class))).thenReturn(updatedAdmin);

        mockMvc.perform(put("/api/admin/updateAdmin/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(admin)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Updated Name"))
            .andExpect(jsonPath("$._id").value(id));
    }

    @Test
    void testUpdateAdmin_InvalidObjectId() throws Exception {
        String invalidId = "invalidId";

        AdminsEO admin = new AdminsEO();
        admin.setName("Updated Name");

        mockMvc.perform(put("/api/admin/updateAdmin/{id}", invalidId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(admin)))
            .andExpect(status().isBadRequest())
            .andExpect(content().string("Invalid ObjectId format"));
    }

    @Test
    void testDeleteAdmin_ValidId() throws Exception {
        String id = "64c198fa3466a72bfadb681c";

        mockMvc.perform(delete("/api/admin/deleteAdmin/{id}", id))
            .andExpect(status().isOk())
            .andExpect(content().string("Deleted successfully"));
    }

    @Test
    void testDeleteAdmin_InvalidObjectId() throws Exception {
        String invalidId = "invalidId";

        mockMvc.perform(delete("/api/admin/deleteAdmin/{id}", invalidId))
            .andExpect(status().isBadRequest())
            .andExpect(content().string("Invalid ObjectId format"));
    }

    @Test
    void testUpdatePassword_Success() throws Exception {
        String id = "64c198fa3466a72bfadb681c";
        Map<String, String> payload = Map.of("password", "newPassword123");

        when(adminService.updatePasswordById(eq(new ObjectId(id)), eq("newPassword123"))).thenReturn(true);

        mockMvc.perform(put("/api/admin/updatePassword/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(payload)))
            .andExpect(status().isOk())
            .andExpect(content().string("Password updated successfully."));
    }

    @Test
    void testUpdatePassword_EmptyPassword() throws Exception {
        String id = "64c198fa3466a72bfadb681c";
        Map<String, String> payload = Map.of("password", "");

        mockMvc.perform(put("/api/admin/updatePassword/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(payload)))
            .andExpect(status().isBadRequest())
            .andExpect(content().string("Password must not be empty."));
    }

    @Test
    void testUpdatePassword_InvalidObjectId() throws Exception {
        String invalidId = "invalidId";
        Map<String, String> payload = Map.of("password", "password123");

        mockMvc.perform(put("/api/admin/updatePassword/{id}", invalidId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(payload)))
            .andExpect(status().isBadRequest())
            .andExpect(content().string("Invalid ObjectId format."));
    }

   
}
