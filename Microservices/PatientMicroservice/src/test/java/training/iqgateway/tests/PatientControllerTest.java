package training.iqgateway.tests;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;

import org.springframework.boot.test.mock.mockito.MockBean;

import org.springframework.http.MediaType;

import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import training.iqgateway.controller.PatientController;
import training.iqgateway.entities.*;
import training.iqgateway.service.RoomBookingService;
import training.iqgateway.service.RoomService;
import training.iqgateway.service.RoomTransferService;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PatientController.class)
public class PatientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RoomBookingService roomBookingService;

    @MockBean
    private RoomService roomService;

    @MockBean
    private RoomTransferService roomTransferService;

    private ObjectMapper objectMapper;

    private final String validPatientId = "patient123";
    private final String validBookingId = new ObjectId().toHexString();
    private final String validRoomId = new ObjectId().toHexString();
    private final String validTransferId = new ObjectId().toHexString();

    private final ObjectId validBookingObjectId = new ObjectId(validBookingId);
    private final ObjectId validRoomObjectId = new ObjectId(validRoomId);
    private final ObjectId validTransferObjectId = new ObjectId(validTransferId);

    @BeforeEach
    void setup() {
        objectMapper = new ObjectMapper();
    }

    // Helper to create sample RoomBooking
    private RoomBooking createSampleBooking() {
        RoomBooking booking = new RoomBooking();
        booking.set_id(validBookingObjectId);
        booking.setPatientid(validPatientId);
        booking.setPatientName("John Doe");
        booking.setRoomType("Deluxe");
        booking.setRoomId(validRoomId);
        booking.setBedId("bed1");
        booking.setRequestedDate(Instant.now());
        booking.setStatus("Requested");
        booking.setBookingType("Standard");
        return booking;
    }

    // Helper to create sample Rooms
    private Rooms createSampleRoom() {
        Rooms room = new Rooms();
        room.set_id(validRoomObjectId);
        room.setType("Deluxe");
        room.setStatus("Available");
        room.setFloor(2);
        room.setDescription("Sample room");
        room.setPrice(1500.0);
        Rooms.Bed bed = new Rooms.Bed();
        bed.setBedId("bed1");
        bed.setStatus("Available");
        room.setBeds(List.of(bed));
        return room;
    }

    // Helper to create sample RoomTransfer
    private RoomTransfer createSampleTransfer() {
        RoomTransfer transfer = new RoomTransfer();
        transfer.set_id(validTransferObjectId);
        transfer.setFromRoomId(validRoomId);
        transfer.setToRoomId(validRoomId);
        transfer.setStatus("Pending");
        transfer.setReason("Needs upgrade");
        transfer.setRequestedDate(Instant.now());
        transfer.setPatientid(validPatientId);
        transfer.setPatientName("John Doe");
        transfer.setBedId("bed2");
        transfer.setFromBedId("bed1");
        return transfer;
    }

    // --- RoomBooking Endpoints ---

    @Test
    void getAllBookings_returnsList() throws Exception {
        RoomBooking booking = createSampleBooking();

        when(roomBookingService.getAll()).thenReturn(List.of(booking));

        mockMvc.perform(get("/api/patient/roombookings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].patientid").value(validPatientId))
                .andExpect(jsonPath("$[0].patientName").value("John Doe"));
    }

    @Test
    void getBookingById_found() throws Exception {
        RoomBooking booking = createSampleBooking();

        when(roomBookingService.getById(validBookingObjectId)).thenReturn(booking);

        mockMvc.perform(get("/api/patient/roombookings/{id}", validBookingId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.patientid").value(validPatientId))
                .andExpect(jsonPath("$.patientName").value("John Doe"));
    }

    @Test
    void getBookingById_invalidId() throws Exception {
        mockMvc.perform(get("/api/patient/roombookings/{id}", "invalidId"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Invalid ObjectId format"));
    }

    @Test
    void getBookingById_notFound() throws Exception {
        when(roomBookingService.getById(validBookingObjectId)).thenReturn(null);

        mockMvc.perform(get("/api/patient/roombookings/{id}", validBookingId))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Booking not found"));
    }

//    @Test
//    void createBooking_successAndBedUpdated() throws Exception {
//        RoomBooking booking = createSampleBooking();
//
//        when(roomBookingService.create(any(RoomBooking.class))).thenReturn(booking);
//        when(roomService.updateBedStatus(eq(validRoomId), eq("bed1"), eq("Requested"))).thenReturn(true);
//
//        mockMvc.perform(post("/api/patient/roombookings")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(booking)))
//                .andExpect(status().isCreated())
//                .andExpect(jsonPath("$.patientid").value(validPatientId));
//    }

//    @Test
//    void createBooking_bedStatusUpdateFails() throws Exception {
//        RoomBooking booking = createSampleBooking();
//
//        when(roomBookingService.create(any(RoomBooking.class))).thenReturn(booking);
//        when(roomService.updateBedStatus(eq(validRoomId), eq("bed1"), eq("Requested"))).thenReturn(false);
//
//        mockMvc.perform(post("/api/patient/roombookings")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(booking)))
//                .andExpect(status().isCreated())
//                .andExpect(content().string("Booking created but failed to update bed status."));
//    }

    @Test
    void createBooking_badRequest() throws Exception {
        when(roomBookingService.create(any(RoomBooking.class))).thenThrow(new IllegalArgumentException("patientid must be provided"));

        mockMvc.perform(post("/api/patient/roombookings")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"patientid\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("patientid must be provided"));
    }

//    @Test
//    void updateBooking_successAndBedUpdated() throws Exception {
//        RoomBooking booking = createSampleBooking();
//        booking.setStatus("Approved");
//
//        when(roomBookingService.update(eq(validBookingObjectId), any(RoomBooking.class))).thenReturn(booking);
//        when(roomService.updateBedStatus(eq(validRoomId), eq("bed1"), eq("Approved"))).thenReturn(true);
//
//        mockMvc.perform(put("/api/patient/roombookings/{id}", validBookingId)
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(booking)))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.status").value("Approved"));
//    }

//    @Test
//    void updateBooking_foundButBedUpdateFails() throws Exception {
//        RoomBooking booking = createSampleBooking();
//        booking.setStatus("Approved");
//
//        when(roomBookingService.update(eq(validBookingObjectId), any(RoomBooking.class))).thenReturn(booking);
//        when(roomService.updateBedStatus(eq(validRoomId), eq("bed1"), eq("Approved"))).thenReturn(false);
//
//        mockMvc.perform(put("/api/patient/roombookings/{id}", validBookingId)
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(booking)))
//                .andExpect(status().isOk())
//                .andExpect(content().string("Booking updated but failed to update bed status."));
//    }

//    @Test
//    void updateBooking_notFound() throws Exception {
//        when(roomBookingService.update(eq(validBookingObjectId), any(RoomBooking.class))).thenReturn(null);
//
//        mockMvc.perform(put("/api/patient/roombookings/{id}", validBookingId)
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(createSampleBooking())))
//                .andExpect(status().isNotFound())
//                .andExpect(content().string("Booking not found"));
//    }

//    @Test
//    void updateBooking_badRequest_invalidId() throws Exception {
//        mockMvc.perform(put("/api/patient/roombookings/{id}", "invalidId")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(createSampleBooking())))
//                .andExpect(status().isBadRequest())
//                .andExpect(content().string("Invalid ObjectId format"));
//    }

    @Test
    void deleteBooking_success() throws Exception {
        doNothing().when(roomBookingService).delete(validBookingObjectId);

        mockMvc.perform(delete("/api/patient/roombookings/{id}", validBookingId))
                .andExpect(status().isNoContent());
        verify(roomBookingService, times(1)).delete(validBookingObjectId);
    }

    @Test
    void deleteBooking_badRequest_invalidId() throws Exception {
        mockMvc.perform(delete("/api/patient/roombookings/{id}", "invalidId"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Invalid ObjectId format"));
    }

    // --- Rooms Endpoints ---

    @Test
    void getAllRooms_returnsList() throws Exception {
        Rooms room = createSampleRoom();

        when(roomService.getAll()).thenReturn(List.of(room));

        mockMvc.perform(get("/api/patient/rooms"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]._id").value(validRoomId))
                .andExpect(jsonPath("$[0].type").value("Deluxe"));
    }

    @Test
    void getRoomById_found() throws Exception {
        Rooms room = createSampleRoom();

        when(roomService.getById(validRoomObjectId)).thenReturn(room);

        mockMvc.perform(get("/api/patient/rooms/{id}", validRoomId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("Deluxe"));
    }

    @Test
    void getRoomById_notFound() throws Exception {
        when(roomService.getById(validRoomObjectId)).thenReturn(null);

        mockMvc.perform(get("/api/patient/rooms/{id}", validRoomId))
                .andExpect(status().isNotFound());
    }

    @Test
    void getRoomById_badRequest_invalidId() throws Exception {
        mockMvc.perform(get("/api/patient/rooms/{id}", "invalidId"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(""));
    }

    @Test
    void createRoom_success() throws Exception {
        Rooms room = createSampleRoom();

        when(roomService.create(any(Rooms.class))).thenReturn(room);

        mockMvc.perform(post("/api/patient/rooms")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(room)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("Deluxe"));
    }

    @Test
    void updateRoom_success() throws Exception {
        Rooms room = createSampleRoom();

        when(roomService.update(eq(validRoomObjectId), any(Rooms.class))).thenReturn(room);

        mockMvc.perform(put("/api/patient/rooms/{id}", validRoomId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(room)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("Deluxe"));
    }

    @Test
    void updateRoom_notFound() throws Exception {
        when(roomService.update(eq(validRoomObjectId), any(Rooms.class))).thenReturn(null);

        mockMvc.perform(put("/api/patient/rooms/{id}", validRoomId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createSampleRoom())))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Room not found"));
    }

    @Test
    void updateRoom_badRequest_invalidId() throws Exception {
        mockMvc.perform(put("/api/patient/rooms/{id}", "invalidId")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createSampleRoom())))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Invalid ObjectId format"));
    }

    @Test
    void deleteRoom_success() throws Exception {
        doNothing().when(roomService).delete(validRoomObjectId);

        mockMvc.perform(delete("/api/patient/rooms/{id}", validRoomId))
                .andExpect(status().isNoContent());
        verify(roomService, times(1)).delete(validRoomObjectId);
    }

    @Test
    void deleteRoom_badRequest_invalidId() throws Exception {
        mockMvc.perform(delete("/api/patient/rooms/{id}", "invalidId"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Invalid ObjectId format"));
    }

    // --- RoomTransfer Endpoints ---

    @Test
    void getAllRoomTransfers_returnsList() throws Exception {
        RoomTransfer transfer = createSampleTransfer();

        when(roomTransferService.getAll()).thenReturn(List.of(transfer));

        mockMvc.perform(get("/api/patient/roomtransfers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("Pending"));
    }

    @Test
    void getRoomTransferById_found() throws Exception {
        RoomTransfer transfer = createSampleTransfer();

        when(roomTransferService.getById(validTransferObjectId)).thenReturn(transfer);

        mockMvc.perform(get("/api/patient/roomtransfers/{id}", validTransferId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Pending"));
    }

    @Test
    void getRoomTransferById_notFound() throws Exception {
        when(roomTransferService.getById(validTransferObjectId)).thenReturn(null);

        mockMvc.perform(get("/api/patient/roomtransfers/{id}", validTransferId))
                .andExpect(status().isNotFound())
                .andExpect(content().string("RoomTransfer not found"));
    }

    @Test
    void getRoomTransferById_badRequest_invalidId() throws Exception {
        mockMvc.perform(get("/api/patient/roomtransfers/{id}", "invalidId"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Invalid ObjectId format"));
    }

//    @Test
//    void createRoomTransfer_successAndBedStatusUpdates() throws Exception {
//        RoomTransfer transfer = createSampleTransfer();
//
//        when(roomTransferService.create(any(RoomTransfer.class))).thenReturn(transfer);
//        when(roomService.updateBedStatus(
//                eq(transfer.getFromRoomId()), eq(transfer.getBedId()), eq("Available"))).thenReturn(true);
//        when(roomService.updateBedStatus(
//                eq(transfer.getToRoomId()), eq(transfer.getBedId()), eq("Requested"))).thenReturn(true);
//
//        mockMvc.perform(post("/api/patient/roomtransfers")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(transfer)))
//                .andExpect(status().isCreated())
//                .andExpect(jsonPath("$.patientid").value(validPatientId));
//    }

//    @Test
//    void createRoomTransfer_badRequest_bedStatusUpdateFails() throws Exception {
//        RoomTransfer transfer = createSampleTransfer();
//
//        when(roomTransferService.create(any(RoomTransfer.class))).thenReturn(transfer);
//        when(roomService.updateBedStatus(
//                eq(transfer.getFromRoomId()), eq(transfer.getBedId()), eq("Available"))).thenReturn(false);
//        when(roomService.updateBedStatus(
//                eq(transfer.getToRoomId()), eq(transfer.getBedId()), eq("Requested"))).thenReturn(true);
//
//        mockMvc.perform(post("/api/patient/roomtransfers")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(transfer)))
//                .andExpect(status().isCreated())
//                .andExpect(content().string("Room transfer created but failed to update bed status in one or both rooms."));
//    }

//    @Test
//    void createRoomTransfer_error() throws Exception {
//        when(roomTransferService.create(any(RoomTransfer.class))).thenThrow(new RuntimeException("DB error"));
//
//        mockMvc.perform(post("/api/patient/roomtransfers")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(createSampleTransfer())))
//                .andExpect(status().isInternalServerError())
//                .andExpect(content().string(org.hamcrest.Matchers.containsString("Error creating room transfer")));
//    }

//    @Test
//    void updateRoomTransfer_success() throws Exception {
//        RoomTransfer transfer = createSampleTransfer();
//
//        when(roomTransferService.update(eq(validTransferObjectId), any(RoomTransfer.class))).thenReturn(transfer);
//
//        mockMvc.perform(put("/api/patient/roomtransfers/{id}", validTransferId)
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(transfer)))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.status").value("Pending"));
//    }

//    @Test
//    void updateRoomTransfer_notFound() throws Exception {
//        when(roomTransferService.update(eq(validTransferObjectId), any(RoomTransfer.class))).thenReturn(null);
//
//        mockMvc.perform(put("/api/patient/roomtransfers/{id}", validTransferId)
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(createSampleTransfer())))
//                .andExpect(status().isNotFound())
//                .andExpect(content().string("RoomTransfer not found"));
//    }

//    @Test
//    void updateRoomTransfer_badRequest_invalidId() throws Exception {
//        mockMvc.perform(put("/api/patient/roomtransfers/{id}", "invalidId")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(createSampleTransfer())))
//                .andExpect(status().isBadRequest())
//                .andExpect(content().string("Invalid ObjectId format"));
//    }

    @Test
    void deleteRoomTransfer_success() throws Exception {
        doNothing().when(roomTransferService).delete(validTransferObjectId);

        mockMvc.perform(delete("/api/patient/roomtransfers/{id}", validTransferId))
                .andExpect(status().isNoContent());
        verify(roomTransferService, times(1)).delete(validTransferObjectId);
    }

    @Test
    void deleteRoomTransfer_badRequest_invalidId() throws Exception {
        mockMvc.perform(delete("/api/patient/roomtransfers/{id}", "invalidId"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Invalid ObjectId format"));
    }

    // --- Bed and Room Status Update ---

    @Test
    void updateBedAndRoomStatus_success() throws Exception {
        Map<String, String> request = Map.of(
            "roomId", validRoomId,
            "bedId", "bed1",
            "newStatus", "Occupied"
        );

        when(roomService.updateBedAndRoomStatus(validRoomId, "bed1", "Occupied")).thenReturn(true);

        mockMvc.perform(post("/api/patient/rooms/updateBedAndRoomStatus")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().string("Bed and room status updated successfully."));
    }

    @Test
    void updateBedAndRoomStatus_failure() throws Exception {
        Map<String, String> request = Map.of(
            "roomId", validRoomId,
            "bedId", "bed1",
            "newStatus", "Occupied"
        );

        when(roomService.updateBedAndRoomStatus(validRoomId, "bed1", "Occupied")).thenReturn(false);

        mockMvc.perform(post("/api/patient/rooms/updateBedAndRoomStatus")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Failed to update bed and room status."));
    }

    // --- Latest booking and transfer status by patientId ---

    @Test
    void getLatestStatusByPatientId_foundBoth() throws Exception {
        RoomBooking booking = createSampleBooking();
        RoomTransfer transfer = createSampleTransfer();

        when(roomBookingService.getLatestByPatientId(validPatientId)).thenReturn(booking);
        when(roomTransferService.getLatestByPatientId(validPatientId)).thenReturn(transfer);

        mockMvc.perform(get("/api/patient/roombooking-transfer/status/{patientId}", validPatientId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.latestBooking.patientid").value(validPatientId))
                .andExpect(jsonPath("$.latestTransfer.patientid").value(validPatientId))
                .andExpect(jsonPath("$.currentStatus").value(transfer.getStatus()));
    }

    @Test
    void getLatestStatusByPatientId_foundBookingOnly() throws Exception {
        RoomBooking booking = createSampleBooking();

        when(roomBookingService.getLatestByPatientId(validPatientId)).thenReturn(booking);
        when(roomTransferService.getLatestByPatientId(validPatientId)).thenReturn(null);

        mockMvc.perform(get("/api/patient/roombooking-transfer/status/{patientId}", validPatientId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.latestBooking.patientid").value(validPatientId))
                .andExpect(jsonPath("$.latestTransfer").doesNotExist())
                .andExpect(jsonPath("$.currentStatus").value(booking.getStatus()));
    }

    @Test
    void getLatestStatusByPatientId_notFound() throws Exception {
        when(roomBookingService.getLatestByPatientId(validPatientId)).thenReturn(null);
        when(roomTransferService.getLatestByPatientId(validPatientId)).thenReturn(null);

        mockMvc.perform(get("/api/patient/roombooking-transfer/status/{patientId}", validPatientId))
                .andExpect(status().isNotFound())
                .andExpect(content().string("No booking or transfer found for patientId: " + validPatientId));
    }

    @Test
    void getLatestStatusByPatientId_error() throws Exception {
        when(roomBookingService.getLatestByPatientId(validPatientId)).thenThrow(new RuntimeException("DB error"));

        mockMvc.perform(get("/api/patient/roombooking-transfer/status/{patientId}", validPatientId))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Error fetching status")));
    }
}
