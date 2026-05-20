package training.iqgateway.entities;

import java.time.Instant;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@Document(collection = "roomtransfer")
public class RoomTransfer {

    @Id
    private ObjectId _id;

    private String fromRoomId;
    private String toRoomId;
    private String status;
    private String reason;
    private Instant requestedDate;
    private String hospitalclaimId;

    @JsonProperty("_id")
    public String get_id_asString() {
        return _id != null ? _id.toHexString() : null;
    }
}
