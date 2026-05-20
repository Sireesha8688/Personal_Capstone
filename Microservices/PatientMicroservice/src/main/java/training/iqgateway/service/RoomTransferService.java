package training.iqgateway.service;

import java.util.List;

import org.bson.types.ObjectId;

import training.iqgateway.entities.RoomTransfer;

public interface RoomTransferService {

    List<RoomTransfer> getAll();

    RoomTransfer getById(ObjectId id);

    RoomTransfer create(RoomTransfer roomTransfer);

    RoomTransfer update(ObjectId id, RoomTransfer roomTransfer);

    void delete(ObjectId id);
    
    RoomTransfer getLatestByPatientId(String patientId);
}
