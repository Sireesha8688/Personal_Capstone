package training.iqgateway.controller;

import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import training.iqgateway.entities.RoomBooking;
import training.iqgateway.entities.RoomTransfer;
import training.iqgateway.entities.Rooms;
import training.iqgateway.service.RoomBookingService;
import training.iqgateway.service.RoomService;
import training.iqgateway.service.RoomTransferService;

@RestController
@RequestMapping("/api/patient")
public class PatientController {

    @Autowired
    private RoomService roomService;

    @Autowired
    private RoomBookingService roomBookingService;

    @Autowired
    private RoomTransferService roomTransferService;

    // --- RoomBookings ---

    @GetMapping("/roombookings")
    public List<RoomBooking> getAllBookings() {
        return roomBookingService.getAll();
    }

    @GetMapping("/roombookings/{id}")
    public ResponseEntity<?> getBookingById(@PathVariable String id) {
        try {
            RoomBooking booking = roomBookingService.getById(new ObjectId(id));
            if (booking != null) {
                return ResponseEntity.ok(booking);
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Booking not found");
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid ObjectId format");
        }
    }

    @PostMapping("/roombookings")
    public ResponseEntity<?> createBooking(@RequestBody RoomBooking booking) {
        try {
            RoomBooking created = roomBookingService.create(booking);

            boolean bedUpdated = roomService.updateBedStatus(booking.getRoomId(), booking.getBedId(), "Requested");

            if (!bedUpdated) {
                return ResponseEntity.status(HttpStatus.CREATED)
                        .body("Booking created but failed to update bed status.");
            }

            return new ResponseEntity<>(created, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error creating booking.");
        }
    }

    @PutMapping("/roombookings/{id}")
    public ResponseEntity<?> updateBooking(@PathVariable String id, @RequestBody RoomBooking booking) {
        try {
            RoomBooking updated = roomBookingService.update(new ObjectId(id), booking);
            if (updated != null) {
                boolean bedUpdated = roomService.updateBedStatus(booking.getRoomId(), booking.getBedId(), booking.getStatus());
                if (!bedUpdated) {
                    return ResponseEntity.ok("Booking updated but failed to update bed status.");
                }
                return ResponseEntity.ok(updated);
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Booking not found");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid ObjectId format");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error updating booking.");
        }
    }

    @DeleteMapping("/roombookings/{id}")
    public ResponseEntity<?> deleteBooking(@PathVariable String id) {
        try {
            roomBookingService.delete(new ObjectId(id));
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid ObjectId format");
        }
    }
    // --- Rooms ---

    @GetMapping("/rooms")
    public List<Rooms> getAllRooms() {
        return roomService.getAll();
    }

    @GetMapping("/rooms/{id}")
    public ResponseEntity<Rooms> getRoomById(@PathVariable String id) {
        try {
            Rooms room = roomService.getById(new ObjectId(id));
            if (room != null) {
                return ResponseEntity.ok(room);
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @PostMapping("/rooms")
    public ResponseEntity<Rooms> createRoom(@RequestBody Rooms room) {
        Rooms createdRoom = roomService.create(room);
        return new ResponseEntity<>(createdRoom, HttpStatus.CREATED);
    }

    @PutMapping("/rooms/{id}")
    public ResponseEntity<?> updateRoom(@PathVariable String id, @RequestBody Rooms room) {
        try {
            Rooms updatedRoom = roomService.update(new ObjectId(id), room);
            if (updatedRoom != null) {
                return ResponseEntity.ok(updatedRoom);
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Room not found");
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid ObjectId format");
        }
    }

    @DeleteMapping("/rooms/{id}")
    public ResponseEntity<?> deleteRoom(@PathVariable String id) {
        try {
            roomService.delete(new ObjectId(id));
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid ObjectId format");
        }
    }

    // --- RoomTransfers ---

    @GetMapping("/roomtransfers")
    public List<RoomTransfer> getAllRoomTransfers() {
        return roomTransferService.getAll();
    }

    @GetMapping("/roomtransfers/{id}")
    public ResponseEntity<?> getRoomTransferById(@PathVariable String id) {
        try {
            RoomTransfer transfer = roomTransferService.getById(new ObjectId(id));
            if (transfer != null) {
                return ResponseEntity.ok(transfer);
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("RoomTransfer not found");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid ObjectId format");
        }
    }

    @PostMapping("/roomtransfers") // For TRANSFERS
    public ResponseEntity<?> createRoomTransfer(@RequestBody RoomTransfer roomTransfer) {
        try {
            // Set status specifically to "Transfer" for RoomTransfer entity
            roomTransfer.setStatus("Transfer");
            RoomTransfer created = roomTransferService.create(roomTransfer);

            // Update status of the bed in the old room (fromRoomId) to "Available" or "Vacant"
            boolean oldBedUpdated = roomService.updateBedStatus(
                roomTransfer.getFromRoomId(),
                roomTransfer.getBedId(), // Assuming bedId is available in RoomTransfer entity for old room
                "Available" // Or "Vacant"
            );

            // Update status of the bed in the new room (toRoomId) to "Requested" or "Occupied"
            boolean newBedUpdated = roomService.updateBedStatus(
                roomTransfer.getToRoomId(),
                roomTransfer.getBedId(), // Assuming bedId is also the same for the new room
                "Requested" // Or "Occupied"
            );

            if (!oldBedUpdated || !newBedUpdated) {
                // If bed status update failed for either room, you might want to log this
                // or handle rollback/compensating transactions. For now, it proceeds.
                return ResponseEntity.status(HttpStatus.CREATED)
                        .body("Room transfer created but failed to update bed status in one or both rooms.");
            }

            return new ResponseEntity<>(created, HttpStatus.CREATED);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error creating room transfer: " + e.getMessage());
        }
    }

    
    @PutMapping("/roomtransfers/{id}")
    public ResponseEntity<?> updateRoomTransfer(@PathVariable String id, @RequestBody RoomTransfer roomTransfer) {
        try {
            RoomTransfer updated = roomTransferService.update(new ObjectId(id), roomTransfer);
            if (updated != null) {
                // If approved, update old bed -> Available and new bed -> Occupied
                if ("approved".equalsIgnoreCase(updated.getStatus())) {
                    roomService.updateBedAndRoomStatus(updated.getFromRoomId(), updated.getFromBedId(), "Available");
                    roomService.updateBedAndRoomStatus(updated.getToRoomId(), updated.getBedId(), "Occupied");
                }
                // If rejected, mark only the old bed back to Available
                else if ("rejected".equalsIgnoreCase(updated.getStatus())) {
                    roomService.updateBedAndRoomStatus(updated.getFromRoomId(), updated.getFromBedId(), "Available");
                }
                return ResponseEntity.ok(updated);
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("RoomTransfer not found");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid ObjectId format");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error updating room transfer: " + e.getMessage());
        }
    }


    @DeleteMapping("/roomtransfers/{id}")
    public ResponseEntity<?> deleteRoomTransfer(@PathVariable String id) {
        try {
            roomTransferService.delete(new ObjectId(id));
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid ObjectId format");
        }
    }
    
    public static class BedAndRoomStatusUpdateRequest {
        private String roomId;
        private String bedId;
        private String newStatus;

        public String getRoomId() { return roomId; }
        public void setRoomId(String roomId) { this.roomId = roomId; }

        public String getBedId() { return bedId; }
        public void setBedId(String bedId) { this.bedId = bedId; }

        public String getNewStatus() { return newStatus; }
        public void setNewStatus(String newStatus) { this.newStatus = newStatus; }
    }

    @PostMapping("/rooms/updateBedAndRoomStatus")
    public ResponseEntity<?> updateBedAndRoomStatus(@RequestBody BedAndRoomStatusUpdateRequest request) {
        boolean updated = roomService.updateBedAndRoomStatus(request.getRoomId(), request.getBedId(), request.getNewStatus());
        if (updated) {
            return ResponseEntity.ok("Bed and room status updated successfully.");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Failed to update bed and room status.");
        }
    }
        @GetMapping("/roombooking-transfer/status/{patientId}")
        public ResponseEntity<?> getLatestStatusByPatientId(@PathVariable String patientId) {
            try {
                // Use service methods to get latest booking and transfer
                RoomBooking latestBooking = roomBookingService.getLatestByPatientId(patientId);
                RoomTransfer latestTransfer = roomTransferService.getLatestByPatientId(patientId);

                if (latestBooking == null && latestTransfer == null) {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No booking or transfer found for patientId: " + patientId);
                }
                // Build response with statuses from both (transfer takes precedence)
                String currentStatus = (latestTransfer != null && latestTransfer.getStatus() != null)
                    ? latestTransfer.getStatus()
                    : (latestBooking != null ? latestBooking.getStatus() : null);

                // Package relevant info to return (customize as needed)
                var response = new java.util.HashMap<String, Object>();
                response.put("latestBooking", latestBooking);
                response.put("latestTransfer", latestTransfer);
                response.put("currentStatus", currentStatus);

                return ResponseEntity.ok(response);

            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error fetching status: " + e.getMessage());
            }
        }

  }


