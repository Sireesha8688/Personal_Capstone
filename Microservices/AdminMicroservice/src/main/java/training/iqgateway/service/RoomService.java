package training.iqgateway.service;

import java.util.List;
import org.bson.types.ObjectId;
import training.iqgateway.entities.Rooms;

public interface RoomService {
    List<Rooms> getAll();
    Rooms getById(ObjectId id);
    Rooms create(Rooms room);
    Rooms update(ObjectId id, Rooms room);
    void delete(ObjectId id);
}
