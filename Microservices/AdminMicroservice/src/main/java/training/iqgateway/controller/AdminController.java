package training.iqgateway.controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;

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
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Mono;
import training.iqgateway.entities.AdminsEO;
import training.iqgateway.entities.CoversEO;
import training.iqgateway.entities.InsurersEO;
import training.iqgateway.entities.PolicyEO;
import training.iqgateway.service.AdminService;
import training.iqgateway.service.CoverService;
import training.iqgateway.service.InsurerService;
import training.iqgateway.service.PolicyService;
import training.iqgateway.service.RoomBookingService;
import training.iqgateway.service.RoomService;
import training.iqgateway.service.RoomTransferService;
import training.iqgateway.serviceImpl.AdminServiceImpl;


@RestController
@RequestMapping("/api/admin")
public class AdminController {

	@Autowired
	private AdminService adminService;

	@Autowired
	private CoverService coverServiceRef;

	

	@Autowired
	private InsurerService insurerServiceRef;

	@Autowired
	private PolicyService policyServiceRef;

	
	
//	@Autowired
//    private RoomService roomService;
//	
//	@Autowired
//    private RoomBookingService roomBookingService;
//	
//	
//	@Autowired
//	private RoomTransferService roomTransferService;
	

	@GetMapping("/getAllAdmins")
	public List<AdminsEO> getAllAdmins() {
		return adminService.getAllAdmins();
	}

	@PostMapping("/addAdmin")
	public ResponseEntity<AdminsEO> addAdmin(@RequestBody AdminsEO admin) {
		AdminsEO created = adminService.addAdmin(admin);
		return new ResponseEntity<>(created, HttpStatus.CREATED);
	}

	@PutMapping("/updateAdmin/{id}")
	public ResponseEntity<?> updateAdmin(@PathVariable String id, @RequestBody AdminsEO admin) {
		try {
			ObjectId objectId = new ObjectId(id);
			AdminsEO updated = adminService.updateAdmin(objectId, admin);
			if (updated != null) {
				return ResponseEntity.ok(updated);
			} else {
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Admin not found");
			}
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().body("Invalid ObjectId format");
		}
	}

	@DeleteMapping("/deleteAdmin/{id}")
	public ResponseEntity<?> deleteAdmin(@PathVariable String id) {
		try {
			ObjectId objectId = new ObjectId(id);
			adminService.deleteAdmin(objectId);
			return ResponseEntity.ok("Deleted successfully");
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().body("Invalid ObjectId format");
		}
	}

	// Covers

	@GetMapping("/getAllCovers")
	public List<CoversEO> getAllCovers() {
		return coverServiceRef.getAllCovers();
	}

	@GetMapping("covers/{id}")
	public ResponseEntity<?> getCoverById(@PathVariable String id) {
		try {
			ObjectId objectId = new ObjectId(id);
			Optional<CoversEO> cover = coverServiceRef.getCoverById(objectId);
			if (cover.isPresent()) {
				return ResponseEntity.ok(cover.get());
			} else {
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Cover not found");
			}
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().body("Invalid ObjectId format");
		}
	}

	@PostMapping("/addCover")
	public ResponseEntity<CoversEO> addCover(@RequestBody CoversEO cover) {
		CoversEO created = coverServiceRef.addCover(cover);
		return new ResponseEntity<>(created, HttpStatus.CREATED);
	}

	@PutMapping("/updateCover/{id}")
	public ResponseEntity<?> updateCover(@PathVariable String id, @RequestBody CoversEO cover) {
		try {
			ObjectId objectId = new ObjectId(id);
			CoversEO updated = coverServiceRef.updateCover(objectId, cover);
			if (updated != null) {
				return ResponseEntity.ok(updated);
			} else {
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Cover not found");
			}
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().body("Invalid ObjectId format");
		}
	}

	@DeleteMapping("/deleteCover/{id}")
	public ResponseEntity<?> deleteCover(@PathVariable String id) {
		try {
			ObjectId objectId = new ObjectId(id);
			coverServiceRef.deleteCover(objectId);
			return ResponseEntity.ok("Deleted successfully");
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().body("Invalid ObjectId format");
		}
	}

	

	

	// Insurers

	@GetMapping("/getAllInsurers")
	public List<InsurersEO> getAllInsurers() {
		return insurerServiceRef.getAllInsurers();
	}

	@GetMapping("/insurers/{id}")
	public ResponseEntity<?> getInsurerById(@PathVariable String id) {
		try {
			ObjectId objectId = new ObjectId(id);
			Optional<InsurersEO> insurer = insurerServiceRef.getInsurerById(objectId);
			if (insurer.isPresent()) {
				return ResponseEntity.ok(insurer.get());
			} else {
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Insurer not found");
			}
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().body("Invalid ObjectId format");
		}
	}

	@PostMapping("/addInsurer")
	public ResponseEntity<InsurersEO> addInsurer(@RequestBody InsurersEO insurer) {
		InsurersEO created = insurerServiceRef.addInsurer(insurer);
		return new ResponseEntity<>(created, HttpStatus.CREATED);
	}

	@PutMapping("/updateInsurer/{id}")
	public ResponseEntity<?> updateInsurer(@PathVariable String id, @RequestBody InsurersEO insurer) {
		try {
			ObjectId objectId = new ObjectId(id);
			InsurersEO updated = insurerServiceRef.updateInsurer(objectId, insurer);
			if (updated != null) {
				return ResponseEntity.ok(updated);
			} else {
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Insurer not found");
			}
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().body("Invalid ObjectId format");
		}
	}

	@DeleteMapping("/deleteInsurer/{id}")
	public ResponseEntity<?> deleteInsurer(@PathVariable String id) {
		try {
			ObjectId objectId = new ObjectId(id);
			insurerServiceRef.deleteInsurer(objectId);
			return ResponseEntity.ok("Deleted successfully");
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().body("Invalid ObjectId format");
		}
	}

	// Policies

	@GetMapping("/getAllPolicies")
	public List<PolicyEO> getAllPolicies() {
		return policyServiceRef.getAllPolicies();
	}

	@GetMapping("/policies/{id}")
	public ResponseEntity<?> getPolicyById(@PathVariable String id) {
		try {
			ObjectId objectId = new ObjectId(id);
			Optional<PolicyEO> policy = policyServiceRef.getPolicyById(objectId);
			if (policy.isPresent()) {
				return ResponseEntity.ok(policy.get());
			} else {
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Policy not found");
			}
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().body("Invalid ObjectId format");
		}
	}

	@PostMapping("/addPolicy")
	public ResponseEntity<PolicyEO> addPolicy(@RequestBody PolicyEO policy) {
		PolicyEO created = policyServiceRef.addPolicy(policy);
		return new ResponseEntity<>(created, HttpStatus.CREATED);
	}

	@PutMapping("/updatePolicy/{id}")
	public ResponseEntity<?> updatePolicy(@PathVariable String id, @RequestBody PolicyEO policy) {
		try {
			ObjectId objectId = new ObjectId(id);
			PolicyEO updated = policyServiceRef.updatePolicy(objectId, policy);
			if (updated != null) {
				return ResponseEntity.ok(updated);
			} else {
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Policy not found");
			}
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().body("Invalid ObjectId format");
		}
	}

	@DeleteMapping("/deletePolicy/{id}")
	public ResponseEntity<?> deletePolicy(@PathVariable String id) {
		try {
			ObjectId objectId = new ObjectId(id);
			policyServiceRef.deletePolicy(objectId);
			return ResponseEntity.ok("Deleted successfully");
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().body("Invalid ObjectId format");
		}
	}

    
    @PutMapping("/updatePassword/{id}")
    public ResponseEntity<?> updatePassword(
            @PathVariable String id,
            @RequestBody Map<String, String> payload) {

        try {
            ObjectId objectId = new ObjectId(id);
            String newPassword = payload.get("password");
            if (newPassword == null || newPassword.isBlank()) {
                return ResponseEntity.badRequest().body("Password must not be empty.");
            }
            boolean updated = adminService.updatePasswordById(objectId, newPassword);
            if (updated) {
                return ResponseEntity.ok("Password updated successfully.");
            } else {
                return ResponseEntity.status(404).body("Admin not found.");
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid ObjectId format.");
        }
    }
    
    @PutMapping("/updatePasswordInsurer/{id}")
    public ResponseEntity<?> updatePasswordInsurer(
            @PathVariable String id,
            @RequestBody Map<String, String> payload) {
        try {
            ObjectId objectId = new ObjectId(id);
            String newPassword = payload.get("password");
            if (newPassword == null || newPassword.isBlank()) {
                return ResponseEntity.badRequest().body("Password must not be empty.");
            }
            boolean updated = insurerServiceRef.updatePasswordById(objectId, newPassword);
            if (updated) {
                return ResponseEntity.ok("Password updated successfully.");
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Insurer not found.");
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid ObjectId format.");
        }
    }
    
    @PostMapping("/check-email")
    public ResponseEntity<?> checkEmail(@RequestBody Map<String, String> payload) {
        String email = payload.get("email");
        if (email == null || email.isBlank())
            return ResponseEntity.badRequest().body("Email is required.");

        Optional<AdminsEO> userOpt = adminService.findByEmail(email.toLowerCase());
        if (!userOpt.isPresent())
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Email not found.");

        AdminsEO user = userOpt.get();
        return ResponseEntity.ok(Map.of(
            "userId", user.get_id_asString(),
            "phone", user.getPhone()
        ));
    }

    @PostMapping("/verify-phone")
    public ResponseEntity<?> verifyPhone(@RequestBody Map<String, String> payload) {
        String userIdStr = payload.get("userId");
        String phone = payload.get("phone");
        if (userIdStr == null || phone == null || phone.isBlank())
            return ResponseEntity.badRequest().body("UserId and phone are required.");

        try {
            ObjectId userId = new ObjectId(userIdStr);
            Optional<AdminsEO> userOpt = adminService.getAdminById(userId); // Implement getAdminById if needed
            if (userOpt.isPresent() && phone.equals(userOpt.get().getPhone()))
                return ResponseEntity.ok("Phone number matches.");
            else
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Phone does not match.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid userId format.");
        }
    }
    
    @PutMapping("/updateAdminProfilePic/{id}")
    public Mono<ResponseEntity<?>> updateAdminProfilePic(
            @PathVariable String id,
            @RequestBody Map<String, String> payload) {

        String profilePic = payload.get("profilepic");
        if (profilePic == null || profilePic.isBlank()) {
            return Mono.just(ResponseEntity.badRequest().body("Profile picture is required"));
        }

        ObjectId objectId;
        try {
            objectId = new ObjectId(id);
        } catch (IllegalArgumentException ex) {
            return Mono.just(ResponseEntity.badRequest().body("Invalid admin id"));
        }

        return adminService.updateProfilePic(objectId, profilePic)
        	    .flatMap(admin -> {
        	        if (admin == null) {
        	            return Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND).body("Admin not found"));
        	        }
        	        return Mono.just(ResponseEntity.ok(admin));
        	    })
        	    .defaultIfEmpty(ResponseEntity.status(HttpStatus.NOT_FOUND).body("Admin not found"))
        	    .onErrorResume(e -> 
        	        Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error updating profile picture"))
        	    );
    }
    @PutMapping("/updateInsurerProfilePic/{id}")
    public Mono<ResponseEntity<?>> updateInsurerProfilePic(
            @PathVariable String id,
            @RequestBody Map<String, String> payload) {

        String profilePic = payload.get("profilepic");
        if (profilePic == null || profilePic.isBlank()) {
            return Mono.just(ResponseEntity.badRequest().body("Profile picture is required"));
        }

        ObjectId objectId;
        try {
            objectId = new ObjectId(id);
        } catch (IllegalArgumentException ex) {
            return Mono.just(ResponseEntity.badRequest().body("Invalid insurer id"));
        }

        return insurerServiceRef.updateProfilePic(objectId, profilePic)
        	    .flatMap(admin -> {
        	        if (admin == null) {
        	            return Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND).body("Admin not found"));
        	        }
        	        return Mono.just(ResponseEntity.ok(admin));
        	    })
        	    .defaultIfEmpty(ResponseEntity.status(HttpStatus.NOT_FOUND).body("Admin not found"))
        	    .onErrorResume(e -> 
        	        Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error updating profile picture"))
        	    );
    }
    
    @PostMapping("/check-email-insurer")
    public ResponseEntity<?> checkEmailInsurer(@RequestBody Map<String, String> payload) {
        String email = payload.get("email");
        if (email == null || email.isBlank())
            return ResponseEntity.badRequest().body("Email is required.");

        Optional<InsurersEO> userOpt = insurerServiceRef.findByEmail(email.toLowerCase());
        if (!userOpt.isPresent())
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Email not found.");

        InsurersEO user = userOpt.get();
        return ResponseEntity.ok(Map.of(
            "userId", user.get_id_asString(),
            "phone", user.getPhone() // Ensure getPhone() exists
        ));
    }

    @PostMapping("/verify-phone-insurer")
    public ResponseEntity<?> verifyPhoneInsurer(@RequestBody Map<String, String> payload) {
        String userIdStr = payload.get("userId");
        String phone = payload.get("phone");
        if (userIdStr == null || phone == null || phone.isBlank())
            return ResponseEntity.badRequest().body("UserId and phone are required.");

        try {
            ObjectId userId = new ObjectId(userIdStr);
            Optional<InsurersEO> userOpt = insurerServiceRef.getInsurerById(userId);
            if (userOpt.isPresent() && phone.equals(userOpt.get().getPhone()))
                return ResponseEntity.ok("Phone number matches.");
            else
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Phone does not match.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid userId format.");
        }
    }

    
 
}