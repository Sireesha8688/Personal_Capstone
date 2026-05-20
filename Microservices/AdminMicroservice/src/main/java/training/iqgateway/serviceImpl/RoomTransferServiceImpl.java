//package training.iqgateway.serviceImpl;
//
//import java.util.List;
//import java.util.Optional;
//
//import org.bson.types.ObjectId;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import training.iqgateway.entities.RoomTransfer;
//import training.iqgateway.repository.RoomTransferRepository;
//import training.iqgateway.service.RoomTransferService;
//
//@Service
//public class RoomTransferServiceImpl implements RoomTransferService {
//
//    private final RoomTransferRepository repository;
//
//    @Autowired
//    public RoomTransferServiceImpl(RoomTransferRepository repository) {
//        this.repository = repository;
//    }
//
//    @Override
//    public List<RoomTransfer> getAll() {
//        return repository.findAll();
//    }
//
//    @Override
//    public RoomTransfer getById(ObjectId id) {
//        Optional<RoomTransfer> roomTransfer = repository.findById(id);
//        return roomTransfer.orElse(null);
//    }
//
//    @Override
//    public RoomTransfer create(RoomTransfer roomTransfer) {
//        roomTransfer.set_id(null); // Let Mongo create ID
//        return repository.save(roomTransfer);
//    }
//
//    @Override
//    public RoomTransfer update(ObjectId id, RoomTransfer roomTransfer) {
//        Optional<RoomTransfer> existingOpt = repository.findById(id);
//        if (existingOpt.isPresent()) {
//            RoomTransfer existing = existingOpt.get();
//
//            existing.setFromRoomId(roomTransfer.getFromRoomId());
//            existing.setToRoomId(roomTransfer.getToRoomId());
//            existing.setStatus(roomTransfer.getStatus());
//            existing.setReason(roomTransfer.getReason());
//            existing.setRequestedDate(roomTransfer.getRequestedDate());
//            existing.setHospitalclaimId(roomTransfer.getHospitalclaimId());
//
//            return repository.save(existing);
//        }
//        return null; // or throw exception
//    }
//
//    @Override
//    public void delete(ObjectId id) {
//        repository.deleteById(id);
//    }
//}
