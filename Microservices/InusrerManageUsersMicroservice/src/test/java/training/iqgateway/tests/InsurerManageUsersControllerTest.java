package training.iqgateway.tests;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.util.Map;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

import com.mongodb.client.result.UpdateResult;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import training.iqgateway.controller.InsurerManageUsersController;
import training.iqgateway.entities.CustomerEO;
import training.iqgateway.entities.HospitalEO;
import training.iqgateway.services.HospitalServices;
import training.iqgateway.services.impl.CustomerServicesImpl;

@WebFluxTest(controllers = InsurerManageUsersController.class)
public class InsurerManageUsersControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private HospitalServices hospitalServices;

    @MockBean
    private CustomerServicesImpl customerServicesImplRef;

    // New sample customer data (different from previous)
    private CustomerEO createNewSampleCustomer() {
        CustomerEO customer = new CustomerEO();
        // New ObjectId
        customer.set_id(new ObjectId("68a1bb889eabe275b5930001"));
        customer.setName("Arjun");
        customer.setEmail("arjun@example.com");
        customer.setPassword("Arjun@987654");
        customer.setAadharCardNumber("123456789012");
        customer.setDate_of_birth("1990-05-21");
        customer.setGender("Male");
        customer.setBlood_group("A+");
        customer.setMobile_number("9876543210");
        // Add other necessary fields as needed
        return customer;
    }

    // New sample hospital data (different from previous)
    private HospitalEO createNewSampleHospital() {
        HospitalEO hospital = new HospitalEO();
        hospital.set_id(new ObjectId("68a1ab559d8030cb9b3b8901"));
        hospital.setName("Green Valley Hospital");
        hospital.setEmail("contact@greenvalley.htl");
        hospital.setPassword("Green@123456");
        // Additional fields like address or contact_info can be set if you have them
        return hospital;
    }

    @Test
    public void testGetCustomerById_Success() {
        ObjectId id = new ObjectId("68a1bb889eabe275b5930001");
        CustomerEO customer = createNewSampleCustomer();

        when(customerServicesImplRef.getCustomerById(id)).thenReturn(Mono.just(customer));

        webTestClient.get()
            .uri("/api/insurer/manage/customer/{id}", id.toHexString())
            .exchange()
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.name").isEqualTo("Arjun")
            .jsonPath("$.email").isEqualTo("arjun@example.com");
    }

    @Test
    public void testGetCustomerByAadharNumber_Success() {
        String aadhar = "123456789012";
        CustomerEO customer = createNewSampleCustomer();

        when(customerServicesImplRef.getCustomerByAadharNumber(aadhar)).thenReturn(Mono.just(customer));

        webTestClient.get()
            .uri(uriBuilder -> uriBuilder
                .path("/api/insurer/manage/customer")
                .queryParam("AadharNumber", aadhar)
                .build())
            .exchange()
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.aadharCardNumber").isEqualTo(aadhar);
    }

    @Test
    public void testGetCustomerByAadharNumber_NotFound() {
        when(customerServicesImplRef.getCustomerByAadharNumber(anyString())).thenReturn(Mono.empty());

        webTestClient.get()
            .uri(uriBuilder -> uriBuilder
                .path("/api/insurer/manage/customer")
                .queryParam("AadharNumber", "nonexistent")
                .build())
            .exchange()
            .expectStatus().isNotFound();
    }

    @Test
    public void testAddNewCustomer_Success() {
        CustomerEO customer = createNewSampleCustomer();

        when(customerServicesImplRef.addNewCustomer(any(CustomerEO.class))).thenReturn(Mono.just(customer));

        webTestClient.post()
            .uri("/api/insurer/manage/customers")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(customer)
            .exchange()
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.name").isEqualTo("Arjun");
    }

    @Test
    public void testDeleteCustomer_Success() {
        ObjectId id = new ObjectId("68a1bb889eabe275b5930001");
        CustomerEO customer = createNewSampleCustomer();

        when(customerServicesImplRef.deleteCustomer(id)).thenReturn(Mono.just(customer));

        webTestClient.delete()
            .uri("/api/insurer/manage/customer/{id}", id.toHexString())
            .exchange()
            .expectStatus().isOk();
    }

    @Test
    public void testPatientLogin_Success() {
        ObjectId id = new ObjectId("68a1bb889eabe275b5930001");
        CustomerEO customer = createNewSampleCustomer();

        when(customerServicesImplRef.getCustomerById(id)).thenReturn(Mono.just(customer));

        webTestClient.post()
            .uri("/api/insurer/manage/patient/login")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(Map.of("id", id.toHexString(), "name", "Arjun"))
            .exchange()
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.name").isEqualTo("Arjun");
    }

    @Test
    public void testPatientLogin_Unauthorized() {
        ObjectId id = new ObjectId("68a1bb889eabe275b5930001");
        CustomerEO customer = createNewSampleCustomer();

        when(customerServicesImplRef.getCustomerById(id)).thenReturn(Mono.just(customer));

        webTestClient.post()
            .uri("/api/insurer/manage/patient/login")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(Map.of("id", id.toHexString(), "name", "WrongName"))
            .exchange()
            .expectStatus().isUnauthorized();
    }

    // ---- Hospital tests ----

    @Test
    public void testGetHospitalById_Success() {
        ObjectId id = new ObjectId("68a1ab559d8030cb9b3b8901");
        HospitalEO hospital = createNewSampleHospital();

        when(hospitalServices.getHospitalById(id)).thenReturn(Mono.just(hospital));

        webTestClient.get()
            .uri(uriBuilder -> uriBuilder.path("/api/insurer/manage/hospital")
                .queryParam("id", id.toHexString())
                .build())
            .exchange()
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.name").isEqualTo("Green Valley Hospital")
            .jsonPath("$.email").isEqualTo("contact@greenvalley.htl");
    }

    @Test
    public void testGetHospitalById_NotFound() {
        ObjectId id = new ObjectId("1c2c3d4e5f67890123456789");

        when(hospitalServices.getHospitalById(id)).thenReturn(Mono.empty());

        webTestClient.get()
            .uri(uriBuilder -> uriBuilder.path("/api/insurer/manage/hospital")
                .queryParam("id", id.toHexString())
                .build())
            .exchange()
            .expectStatus().isNotFound();
    }

    @Test
    public void testAddNewHospital_Success() {
        HospitalEO hospital = createNewSampleHospital();

        when(hospitalServices.addNewHospital(any(HospitalEO.class))).thenReturn(Mono.just(hospital));

        webTestClient.post()
            .uri("/api/insurer/manage/hospital")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(hospital)
            .exchange()
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.name").isEqualTo("Green Valley Hospital");
    }

    @Test
    public void testDeleteHospital_Success() {
        ObjectId id = new ObjectId("68a1ab559d8030cb9b3b8901");
        HospitalEO hospital = createNewSampleHospital();

        when(hospitalServices.deletehospital(id)).thenReturn(Mono.just(hospital));

        webTestClient.delete()
            .uri("/api/insurer/manage/hospital/{id}", id.toHexString())
            .exchange()
            .expectStatus().isOk();
    }

    @Test
    public void testUpdateHospitalPassword_Success() {
        ObjectId id = new ObjectId("68a1ab559d8030cb9b3b8901");

        when(hospitalServices.updatePasswordById(id, "newPassword")).thenReturn(Mono.just(true));

        webTestClient.put()
            .uri("/api/insurer/manage/hospital/updatePassword/{id}", id.toHexString())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(Map.of("password", "newPassword"))
            .exchange()
            .expectStatus().isOk()
            .expectBody(String.class)
            .isEqualTo("Password updated successfully");
    }

    @Test
    public void testUpdateHospitalPassword_InvalidPassword() {
        webTestClient.put()
            .uri("/api/insurer/manage/hospital/updatePassword/{id}", "someid")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(Map.of()) // No password key
            .exchange()
            .expectStatus().isBadRequest()
            .expectBody(String.class)
            .isEqualTo("Password must not be empty");
    }

    @Test
    public void testUpdateHospitalProfilePic_Success() {
        ObjectId id = new ObjectId("68a1ab559d8030cb9b3b8901");
        HospitalEO updatedHospital = createNewSampleHospital();
        updatedHospital.setProfilepic("newPicBase64EncodedString");

        when(hospitalServices.updateProfilePic(id, "newPicBase64EncodedString")).thenReturn(Mono.just(updatedHospital));

        webTestClient.put()
            .uri("/api/insurer/manage/hospital/updateProfilePic/{id}", id.toHexString())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(Map.of("profilepic", "newPicBase64EncodedString"))
            .exchange()
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.profilepic").isEqualTo("newPicBase64EncodedString");
    }

    @Test
    public void testUpdateHospitalProfilePic_MissingProfilePic() {
        webTestClient.put()
            .uri("/api/insurer/manage/hospital/updateProfilePic/{id}", "someid")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(Map.of()) // no profilepic key
            .exchange()
            .expectStatus().isBadRequest()
            .expectBody(String.class)
            .isEqualTo("Profile picture is required");
    }

    @Test
    public void testCheckEmail_Success() {
        HospitalEO hospital = createNewSampleHospital();

        when(hospitalServices.findByEmail("contact@greenvalley.htl")).thenReturn(Mono.just(hospital));

        webTestClient.post()
            .uri("/api/insurer/manage/check-email")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(Map.of("email", "contact@greenvalley.htl"))
            .exchange()
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.userId").isEqualTo(hospital.get_id_asString());
    }

    @Test
    public void testCheckEmail_BadRequest() {
        webTestClient.post()
            .uri("/api/insurer/manage/check-email")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(Map.of("email", ""))
            .exchange()
            .expectStatus().isBadRequest()
            .expectBody()
            .jsonPath("$.error").isEqualTo("Email is required");
    }

    @Test
    public void testCheckEmail_NotFound() {
        when(hospitalServices.findByEmail("notfound@example.com")).thenReturn(Mono.empty());

        webTestClient.post()
            .uri("/api/insurer/manage/check-email")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(Map.of("email", "notfound@example.com"))
            .exchange()
            .expectStatus().isNotFound()
            .expectBody()
            .jsonPath("$.error").isEqualTo("Email not found");
    }

    // Add your ContactInfo setup or mock accordingly to test phone verification as needed
    // Below is a simple example assuming contact_info and phone field available

    @Test
    public void testVerifyPhone_Success() {
        ObjectId id = new ObjectId("68a1ab559d8030cb9b3b8901");
        HospitalEO hospital = createNewSampleHospital();

        // Mock hospital's contact_info.phone value
        var contactInfo = new training.iqgateway.entities.ContactInfoEO();
        contactInfo.setPhone("9123456789");
        hospital.setContact_info(contactInfo);

        when(hospitalServices.getHospitalById(id)).thenReturn(Mono.just(hospital));

        webTestClient.post()
            .uri("/api/insurer/manage/verify-phone")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(Map.of("userId", id.toHexString(), "phone", "9123456789"))
            .exchange()
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.message").isEqualTo("Phone number matches");
    }

    @Test
    public void testVerifyPhone_PhoneMismatch() {
        ObjectId id = new ObjectId("68a1ab559d8030cb9b3b8901");
        HospitalEO hospital = createNewSampleHospital();

        var contactInfo = new training.iqgateway.entities.ContactInfoEO();
        contactInfo.setPhone("9123456789");
        hospital.setContact_info(contactInfo);

        when(hospitalServices.getHospitalById(id)).thenReturn(Mono.just(hospital));

        webTestClient.post()
            .uri("/api/insurer/manage/verify-phone")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(Map.of("userId", id.toHexString(), "phone", "0000000000"))
            .exchange()
            .expectStatus().isBadRequest()
            .expectBody()
            .jsonPath("$.error").isEqualTo("Phone number does not match");
    }

    @Test
    public void testVerifyPhone_BadRequest_MissingParams() {
        webTestClient.post()
            .uri("/api/insurer/manage/verify-phone")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(Map.of()) // Missing userId and phone
            .exchange()
            .expectStatus().isBadRequest()
            .expectBody()
            .jsonPath("$.error").isEqualTo("UserId and phone are required");
    }

    @Test
    public void testVerifyPhone_InvalidUserIdFormat() {
        webTestClient.post()
            .uri("/api/insurer/manage/verify-phone")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(Map.of("userId", "invalidObjectId", "phone", "1234567890"))
            .exchange()
            .expectStatus().isBadRequest()
            .expectBody()
            .jsonPath("$.error").isEqualTo("Invalid userId format");
    }

    @Test
    public void testVerifyPhone_HospitalNotFound() {
        ObjectId id = new ObjectId("68a1ab559d8030cb9b3b8901");

        when(hospitalServices.getHospitalById(id)).thenReturn(Mono.empty());

        webTestClient.post()
            .uri("/api/insurer/manage/verify-phone")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(Map.of("userId", id.toHexString(), "phone", "1234567890"))
            .exchange()
            .expectStatus().isNotFound()
            .expectBody()
            .jsonPath("$.error").isEqualTo("Hospital not found");
    }
}
