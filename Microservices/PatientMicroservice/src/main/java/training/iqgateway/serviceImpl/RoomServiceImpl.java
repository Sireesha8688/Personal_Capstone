package training.iqgateway.serviceImpl;

import java.util.List;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import training.iqgateway.entities.Rooms;
import training.iqgateway.repository.RoomRepository;
import training.iqgateway.service.RoomService;

@Service
public class RoomServiceImpl implements RoomService {

    @Autowired
    private RoomRepository roomRepository;

    @Override
    public List<Rooms> getAll() {
        return roomRepository.findAll();
    }

    @Override
    public Rooms getById(ObjectId id) {
        Optional<Rooms> room = roomRepository.findById(id);
        return room.orElse(null);
    }

    @Override
    public Rooms create(Rooms room) {
        room.set_id(null);
        return roomRepository.save(room);
    }

    @Override
    public Rooms update(ObjectId id, Rooms room) {
        Optional<Rooms> existingRoomOpt = roomRepository.findById(id);
        if (existingRoomOpt.isPresent()) {
            Rooms existingRoom = existingRoomOpt.get();
            existingRoom.setType(room.getType());
            existingRoom.setStatus(room.getStatus());
            existingRoom.setFloor(room.getFloor());
            existingRoom.setImage(room.getImage());
            existingRoom.setFeature(room.getFeature());
            existingRoom.setDescription(room.getDescription());
            existingRoom.setPrice(room.getPrice());
            existingRoom.setBeds(room.getBeds());
            return roomRepository.save(existingRoom);
        }
        return null;
    }

    @Override
    public void delete(ObjectId id) {
        roomRepository.deleteById(id);
    }

    @Override
    public boolean updateBedStatus(String roomId, String bedId, String newStatus) {
        ObjectId oid;
        try {
            oid = new ObjectId(roomId);
        } catch (IllegalArgumentException e) {
            return false;
        }

        Optional<Rooms> roomOpt = roomRepository.findById(oid);
        if (roomOpt.isEmpty()) {
            return false;
        }

        Rooms room = roomOpt.get();
        if (room.getBeds() == null) {
            return false;
        }

        boolean updated = false;
        for (Rooms.Bed bed : room.getBeds()) {
            if (bed.getBedId().equals(bedId)) {
                bed.setStatus(newStatus);
                updated = true;
                break;
            }
        }

        if (!updated) return false;

        roomRepository.save(room);
        return true;
    }
    
    public boolean updateBedAndRoomStatus(String roomId, String bedId, String newStatus) {
        ObjectId oid;
        try {
            oid = new ObjectId(roomId);
        } catch (IllegalArgumentException e) {
            return false;
        }

        Optional<Rooms> roomOpt = roomRepository.findById(oid);
        if (roomOpt.isEmpty()) {
            return false;
        }

        Rooms room = roomOpt.get();
        if (room.getBeds() == null || room.getBeds().isEmpty()) {
            return false;
        }

        boolean bedUpdated = false;
        for (Rooms.Bed bed : room.getBeds()) {
            if (bed.getBedId().equals(bedId)) {
                bed.setStatus(newStatus);
                bedUpdated = true;
                break;
            }
        }

        if (!bedUpdated) return false;

        // Determine room status based on all beds' status:
        // If all beds Occupied -> room status = "Occupied"
        // If any bed Available -> room status = "Available"
        // Otherwise fallback room status = "Available"
        boolean allOccupied = room.getBeds().stream()
                               .allMatch(b -> "Occupied".equalsIgnoreCase(b.getStatus()));
        boolean anyAvailable = room.getBeds().stream()
                               .anyMatch(b -> "Available".equalsIgnoreCase(b.getStatus()));

        if (allOccupied) {
            room.setStatus("Occupied");
        } else if (anyAvailable) {
            room.setStatus("Available");
        } else {
            room.setStatus("Available");
        }

        roomRepository.save(room);
        return true;
    }
}

