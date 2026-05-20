//package training.iqgateway.serviceImpl;
//
//import java.util.List;
//import java.util.Optional;
//
//import org.bson.types.ObjectId;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import training.iqgateway.entities.RoomBooking;
//import training.iqgateway.repository.RoomBookingRepository;
//import training.iqgateway.service.RoomBookingService;
//
//@Service
//public class RoomBookingServiceImpl implements RoomBookingService {
//
//    private final RoomBookingRepository repository;
//
//    @Autowired
//    public RoomBookingServiceImpl(RoomBookingRepository repository) {
//        this.repository = repository;
//    }
//
//    @Override
//    public List<RoomBooking> getAll() {
//        return repository.findAll();
//    }
//
//    @Override
//    public RoomBooking getById(ObjectId id) {
//        Optional<RoomBooking> booking = repository.findById(id);
//        return booking.orElse(null);
//    }
//
//    @Override
//    public RoomBooking create(RoomBooking booking) {
//        booking.set_id(null); // Ensure _id is null so that MongoDB generates it
//
//        if (booking.getPatientid() == null || booking.getPatientid().trim().isEmpty()) {
//            throw new IllegalArgumentException("patientid must be provided");
//        }
//
//        return repository.save(booking);
//    }
//
//    @Override
//    public RoomBooking update(ObjectId id, RoomBooking booking) {
//        Optional<RoomBooking> existingBookingOpt = repository.findById(id);
//        if (existingBookingOpt.isPresent()) {
//            RoomBooking existingBooking = existingBookingOpt.get();
//
//            
//            existingBooking.setPatientid(booking.getPatientid());
//            existingBooking.setPatientName(booking.getPatientName());
//            existingBooking.setRoomType(booking.getRoomType());
//            existingBooking.setRoomId(booking.getRoomId());
//            existingBooking.setRequestedDate(booking.getRequestedDate());
//            existingBooking.setStatus(booking.getStatus());
//
//            return repository.save(existingBooking);
//        } else {
//            return null; // Or throw an exception if preferred
//        }
//    }
//
//    @Override
//    public void delete(ObjectId id) {
//        repository.deleteById(id);
//    }
//}
