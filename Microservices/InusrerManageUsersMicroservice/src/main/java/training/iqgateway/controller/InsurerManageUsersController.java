package training.iqgateway.controller;

import java.util.Map;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mongodb.client.result.UpdateResult;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import training.iqgateway.entities.CustomerEO;
import training.iqgateway.entities.HospitalEO;
import training.iqgateway.services.HospitalServices;
import training.iqgateway.services.impl.CustomerServicesImpl;
import training.iqgateway.services.impl.HospitalServicesImpl;

@RestController
@RequestMapping("/api/insurer/manage")
public class InsurerManageUsersController {
	
	
	@Autowired
    private HospitalServices hospitalServices;
	@Autowired
	private CustomerServicesImpl customerServicesImplRef;
	
	
	
	@GetMapping("/customer/{id}")
	public Mono<CustomerEO> getCustomerById(@PathVariable String id){
		ObjectId objectId = new ObjectId(id);
		return customerServicesImplRef.getCustomerById(objectId);
	}
	
	@GetMapping("/customer")
	public Mono<ResponseEntity<CustomerEO>> getCustomerByAadharNumber(@RequestParam(value = "AadharNumber", required = true) String aadharCardNumber){
		return customerServicesImplRef.getCustomerByAadharNumber(aadharCardNumber)
				.map(ResponseEntity::ok)
		        .defaultIfEmpty(ResponseEntity.notFound().build());
	}
	
	@GetMapping("/customers")
	public Flux<CustomerEO> getAllCustomers() {
	    return customerServicesImplRef.getAllCustomers();   
	}
	
	@GetMapping("/hospital")
	public Mono<ResponseEntity<HospitalEO>> getHospitalById(@RequestParam(value = "id", required = true) String id){
		ObjectId objectId = new ObjectId(id);
		return hospitalServices.getHospitalById(objectId)
				.map(ResponseEntity::ok)
		        .defaultIfEmpty(ResponseEntity.notFound().build());
	}
	
	@GetMapping("/hospitals")
	public Flux<HospitalEO> getAllHospitals() {
	    return hospitalServices.getAllHospitals();
	}
	
	@PostMapping("/customers")
	public Mono<ResponseEntity<CustomerEO>> addNewCustomer(@RequestBody CustomerEO customerEO){
		return customerServicesImplRef.addNewCustomer(customerEO)
                .map(savedQuery -> ResponseEntity.ok(savedQuery))
                .defaultIfEmpty(ResponseEntity.badRequest().build());
	}

	
	@PostMapping("/hospital")
	public Mono<ResponseEntity<HospitalEO>> addNewHospital(@RequestBody HospitalEO hospitalEO){
		return hospitalServices.addNewHospital(hospitalEO)
                .map(savedQuery -> ResponseEntity.ok(savedQuery))
                .defaultIfEmpty(ResponseEntity.badRequest().build());
	}
	
	@PutMapping("/customer/{id}")
	public Mono<ResponseEntity<UpdateResult>> updateCustomer(@PathVariable String id, @RequestBody CustomerEO customerEO){
		ObjectId objectId = new ObjectId(id);
		return customerServicesImplRef.updateCustomer(objectId, customerEO)
		        .map(ResponseEntity::ok)
		        .defaultIfEmpty(ResponseEntity.notFound().build());
	}
	
	@PutMapping("/hospital/{id}")
	public Mono<ResponseEntity<UpdateResult>> updateHospital(@PathVariable String id, @RequestBody HospitalEO hospitalEO){
		ObjectId objectId = new ObjectId(id);
		return hospitalServices.updateHospital(objectId, hospitalEO)
		        .map(ResponseEntity::ok)
		        .defaultIfEmpty(ResponseEntity.notFound().build());
	}
	
	@DeleteMapping("/customer/{id}")
    public Mono<CustomerEO> deleteCustomer(@PathVariable String id) {
        ObjectId objectId = new ObjectId(id);
        return customerServicesImplRef.deleteCustomer(objectId);
    }
	
	@DeleteMapping("/hospital/{id}")
    public Mono<HospitalEO> deleteHospital(@PathVariable String id) {
        ObjectId objectId = new ObjectId(id);
        return hospitalServices.deletehospital(objectId);
    }
	
	@PostMapping("/patient/login")
	public Mono<ResponseEntity<CustomerEO>> patientLogin(@RequestBody CustomerLoginRequest loginRequest) {
	    String id = loginRequest.getId();
	    String name = loginRequest.getName();

	    ObjectId objectId;
	    try {
	        objectId = new ObjectId(id);
	    } catch (IllegalArgumentException e) {
	        return Mono.just(ResponseEntity.badRequest().build());
	    }

	    return customerServicesImplRef.getCustomerById(objectId)
	        .filter(customer -> customer.getName() != null && customer.getName().equalsIgnoreCase(name))
	        .map(ResponseEntity::ok)
	        .defaultIfEmpty(ResponseEntity.status(401).build()); // Unauthorized if no match
	}

	// Helper DTO class for login request

	public static class CustomerLoginRequest {
	    private String id;
	    private String name;

	    // Getters and setters
	    public String getId() { return id; }
	    public void setId(String id) { this.id = id; }
	    public String getName() { return name; }
	    public void setName(String name) { this.name = name; }
	}

	
	 @PutMapping("/hospital/updatePassword/{id}")
	    public Mono<ResponseEntity<String>> updateHospitalPassword(@PathVariable String id, @RequestBody Map<String, String> payload) {
	        String newPassword = payload.get("password");
	        if (newPassword == null || newPassword.isBlank()) {
	            return Mono.just(ResponseEntity.badRequest().body("Password must not be empty"));
	        }
	        ObjectId objectId;
	        try {
	            objectId = new ObjectId(id);
	        } catch (IllegalArgumentException ex) {
	            return Mono.just(ResponseEntity.badRequest().body("Invalid hospital id"));
	        }

	        return hospitalServices.updatePasswordById(objectId, newPassword)
	                .map(success -> {
	                    if (success) {
	                        return ResponseEntity.ok("Password updated successfully");
	                    } else {
	                        return ResponseEntity.status(404).body("Hospital not found");
	                    }
	                });
	    }

	 @PutMapping("/hospital/updateProfilePic/{id}")
	 public Mono<ResponseEntity<?>> updateHospitalProfilePic(
	         @PathVariable String id,
	         @RequestBody Map<String, String> payload) {

	     String profilePic = payload.get("profilepic");
	     if (profilePic == null || profilePic.isBlank()) {
	         return Mono.just(ResponseEntity.badRequest().body("Profile picture is required"));
	     }

	     ObjectId objectId;
	     try {
	         objectId = new ObjectId(id);
	     } catch (IllegalArgumentException e) {
	         return Mono.just(ResponseEntity.badRequest().body("Invalid hospital id"));
	     }

	     return hospitalServices.updateProfilePic(objectId, profilePic)
	         .map(updatedHospital -> {
	             if (updatedHospital == null) {
	                 return ResponseEntity.status(404).body("Hospital not found");
	             }
	             return ResponseEntity.ok(updatedHospital);
	         })
	         .defaultIfEmpty(ResponseEntity.status(404).body("Hospital not found"))
	         .onErrorResume(e ->
	             Mono.just(ResponseEntity.status(500).body("Error updating profile picture"))
	         );
	 }
	 
	 @PostMapping("/check-email")
	 public Mono<ResponseEntity<Map<String, String>>> checkEmail(@RequestBody Map<String, String> payload) {
	     String email = payload.get("email");
	     if (email == null || email.isBlank()) {
	         return Mono.just(ResponseEntity.badRequest().body(Map.of("error", "Email is required")));
	     }
	     return hospitalServices.findByEmail(email.toLowerCase())
	         .map(hospital -> ResponseEntity.ok(Map.of(
	             "userId", hospital.get_id_asString(),
	             "phone", hospital.getContact_info() != null ? hospital.getContact_info().getPhone() : ""
	         )))
	         .defaultIfEmpty(ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Email not found")));
	 }


	 @PostMapping("/verify-phone")
	 public Mono<ResponseEntity<Map<String, String>>> verifyPhone(@RequestBody Map<String, String> payload) {
	     String userIdStr = payload.get("userId");
	     String phone = payload.get("phone");

	     if (userIdStr == null || phone == null || phone.isBlank()) {
	         return Mono.just(ResponseEntity.badRequest().body(Map.of("error", "UserId and phone are required")));
	     }

	     ObjectId userId;
	     try {
	         userId = new ObjectId(userIdStr);
	     } catch (IllegalArgumentException e) {
	         return Mono.just(ResponseEntity.badRequest().body(Map.of("error", "Invalid userId format")));
	     }

	     return hospitalServices.getHospitalById(userId)
	         .flatMap(hospital -> {
	             if (hospital == null) {
	                 return Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Hospital not found")));
	             }
	             if (hospital.getContact_info() != null && phone.equals(hospital.getContact_info().getPhone())) {
	                 return Mono.just(ResponseEntity.ok(Map.of("message", "Phone number matches")));
	             } else {
	                 return Mono.just(ResponseEntity.badRequest().body(Map.of("error", "Phone number does not match")));
	             }
	         })
	         .defaultIfEmpty(ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Hospital not found")));
	 }

}
