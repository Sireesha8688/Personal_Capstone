package training.iqgateway.tests;



import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;

import org.springframework.boot.test.mock.mockito.MockBean;

import org.springframework.http.MediaType;

import org.springframework.test.web.reactive.server.WebTestClient;

import com.fasterxml.jackson.databind.ObjectMapper;

import reactor.core.publisher.Mono;

import training.iqgateway.controller.LoginController;
import training.iqgateway.entities.*;
import training.iqgateway.services.impl.*;

import static org.mockito.Mockito.when;

@WebFluxTest(controllers = LoginController.class)
public class LoginControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private AdminServiceImpl adminServiceImplRef;

    @MockBean
    private CustomerServicesImpl customerServicesImplRef;

    @MockBean
    private HospitalServicesImpl hospitalServicesImplRef;

    @MockBean
    private InsurerServiceImpl insurerServiceImplRef;

//    @MockBean
//    private VerifierServiceImpl verifierServiceImplRef;

    private ObjectMapper objectMapper;

    private final String validAdminId = "687b5fc63e994f1ed3ce184d";
    private final ObjectId validAdminObjectId = new ObjectId(validAdminId);

    private final String validCustomerId = "687b5fc63e994f1ed3ce184d";
    private final ObjectId validCustomerObjectId = new ObjectId(validCustomerId);

    private final String validHospitalId = "688708e7b3d48ebb31c28161";
    private final ObjectId validHospitalObjectId = new ObjectId(validHospitalId);

    private final String validInsurerId = "687a017c3e994f1ed3ce17d3";
    private final ObjectId validInsurerObjectId = new ObjectId(validInsurerId);

    private final String validVerifierId = "687b5fc63e994f1ed3ce1850";
    private final ObjectId validVerifierObjectId = new ObjectId(validVerifierId);

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
    }

    // --- POST /api/login Tests ---

    @Test
    void loginAsAdmin_Success() throws Exception {
        AdminsEO admin = new AdminsEO();
        admin.set_id(validAdminObjectId);
        admin.setEmail("admin.admin");
        admin.setPassword("pass123");
        admin.setName("Admin User");

        when(adminServiceImplRef.getAdminByEmail("admin.admin")).thenReturn(Mono.just(admin));

        LoginEO login = new LoginEO();
        login.setEmail("admin.admin");
        login.setPassword("pass123");

        webTestClient.post()
                    .uri("/api/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(objectMapper.writeValueAsString(login))
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.email").isEqualTo("admin.admin")
                    .jsonPath("$.name").isEqualTo("Admin User");
    }

    @Test
    void loginAsAdmin_Unauthorized() throws Exception {
        AdminsEO admin = new AdminsEO();
        admin.set_id(validAdminObjectId);
        admin.setEmail("admin.admin");
        admin.setPassword("pass123");

        when(adminServiceImplRef.getAdminByEmail("admin.admin")).thenReturn(Mono.just(admin));

        LoginEO login = new LoginEO();
        login.setEmail("admin.admin");
        login.setPassword("wrongpass");

        webTestClient.post()
                    .uri("/api/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(objectMapper.writeValueAsString(login))
                    .exchange()
                    .expectStatus().isUnauthorized()
                    .expectBody(String.class).isEqualTo("Invalid credentials");
    }

    @Test
    void loginInvalidEmailFormat_BadRequest() throws Exception {
        LoginEO login = new LoginEO();
        login.setEmail("user@example.com");  // No special suffix
        login.setPassword("pass");

        webTestClient.post()
                    .uri("/api/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(objectMapper.writeValueAsString(login))
                    .exchange()
                    .expectStatus().isBadRequest()
                    .expectBody(String.class).isEqualTo("Invalid email format for role detection.");
    }

    // You can add similar login tests for other roles (user, verifier, insurer, hospital)...

    // --- GET /api/login/Admin/{id} ---

    @Test
    void getAdminById_Found() {
        AdminsEO admin = new AdminsEO();
        admin.set_id(validAdminObjectId);
        admin.setName("Sireesha");
        admin.setEmail("Siri@bobbili.admin");
        admin.setPassword("Siri@1234");
        admin.setPhone("+919398260057");

        when(adminServiceImplRef.getAdminById(validAdminObjectId)).thenReturn(Mono.just(admin));

        webTestClient.get()
                     .uri("/api/login/Admin/{id}", validAdminId)
                     .exchange()
                     .expectStatus().isOk()
                     .expectBody()
                     .jsonPath("$.name").isEqualTo("Sireesha")
                     .jsonPath("$.email").isEqualTo("Siri@bobbili.admin");
    }

    @Test
    void getAdminById_NotFound() {
        when(adminServiceImplRef.getAdminById(validAdminObjectId)).thenReturn(Mono.empty());

        webTestClient.get()
                     .uri("/api/login/Admin/{id}", validAdminId)
                     .exchange()
                     .expectStatus().isNotFound();
    }

    // --- GET /api/login/Customer/{id} ---

    @Test
    void getCustomerById_Found() {
        CustomerEO customer = new CustomerEO();
        customer.set_id(validCustomerObjectId);
        customer.setName("Sireesha");
        customer.setEmail("Siri@bobbili.user");
        customer.setPassword("Siri@1234");

        when(customerServicesImplRef.getCustomerById(validCustomerObjectId)).thenReturn(Mono.just(customer));

        webTestClient.get()
                     .uri("/api/login/Customer/{id}", validCustomerId)
                     .exchange()
                     .expectStatus().isOk()
                     .expectBody()
                     .jsonPath("$.name").isEqualTo("Sireesha")
                     .jsonPath("$.email").isEqualTo("Siri@bobbili.user");
    }

    @Test
    void getCustomerById_NotFound() {
        when(customerServicesImplRef.getCustomerById(validCustomerObjectId)).thenReturn(Mono.empty());

        webTestClient.get()
                     .uri("/api/login/Customer/{id}", validCustomerId)
                     .exchange()
                     .expectStatus().isNotFound();
    }

    // --- GET /api/login/Hospital/{id} ---

    @Test
    void getHospitalById_Found() {
        HospitalEO hospital = new HospitalEO();
        hospital.set_id(validHospitalObjectId);
        hospital.setName("SiriHospital");
        hospital.setEmail("Siri@bobbili.htl");

        when(hospitalServicesImplRef.getHospitalById(validHospitalObjectId)).thenReturn(Mono.just(hospital));

        webTestClient.get()
                     .uri("/api/login/Hospital/{id}", validHospitalId)
                     .exchange()
                     .expectStatus().isOk()
                     .expectBody()
                     .jsonPath("$.name").isEqualTo("SiriHospital")
                     .jsonPath("$.email").isEqualTo("Siri@bobbili.htl");
    }

    @Test
    void getHospitalById_NotFound() {
        when(hospitalServicesImplRef.getHospitalById(validHospitalObjectId)).thenReturn(Mono.empty());

        webTestClient.get()
                     .uri("/api/login/Hospital/{id}", validHospitalId)
                     .exchange()
                     .expectStatus().isNotFound();
    }

    // --- GET /api/login/Insurer/{id} ---

    @Test
    void getInsurerById_Found() {
        InsurersEO insurer = new InsurersEO();
        insurer.set_id(validInsurerObjectId);
        insurer.setName("Sireesha");
        insurer.setEmail("siri@bobbili.ins");
        insurer.setPassword("Siri@12345");

        when(insurerServiceImplRef.getInsurerById(validInsurerObjectId)).thenReturn(Mono.just(insurer));

        webTestClient.get()
                     .uri("/api/login/Insurer/{id}", validInsurerId)
                     .exchange()
                     .expectStatus().isOk()
                     .expectBody()
                     .jsonPath("$.name").isEqualTo("Sireesha")
                     .jsonPath("$.email").isEqualTo("siri@bobbili.ins");
    }

    @Test
    void getInsurerById_NotFound() {
        when(insurerServiceImplRef.getInsurerById(validInsurerObjectId)).thenReturn(Mono.empty());

        webTestClient.get()
                     .uri("/api/login/Insurer/{id}", validInsurerId)
                     .exchange()
                     .expectStatus().isNotFound();
    }

    // --- GET /api/login/Verifier/{id} ---

//    @Test
//    void getVerifierById_Found() {
//        VerifierEO verifier = new VerifierEO();
//        verifier.set_id(validVerifierObjectId);
//        verifier.setName("Verifier Name");
//        verifier.setEmail("verifier.ver");
//        verifier.setPassword("password");
//
//        when(verifierServiceImplRef.getVerifierById(validVerifierObjectId)).thenReturn(Mono.just(verifier));
//
//        webTestClient.get()
//                     .uri("/api/login/Verifier/{id}", validVerifierId)
//                     .exchange()
//                     .expectStatus().isOk()
//                     .expectBody()
//                     .jsonPath("$.name").isEqualTo("Verifier Name")
//                     .jsonPath("$.email").isEqualTo("verifier.ver");
//    }
//
//    @Test
//    void getVerifierById_NotFound() {
//        when(verifierServiceImplRef.getVerifierById(validVerifierObjectId)).thenReturn(Mono.empty());
//
//        webTestClient.get()
//                     .uri("/api/login/Verifier/{id}", validVerifierId)
//                     .exchange()
//                     .expectStatus().isNotFound();
//    }
}

