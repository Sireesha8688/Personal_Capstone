package training.iqgateway.entities;

import java.time.Instant;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@Document(collection = "bookroom")
public class RoomBooking {

    @Id
    private ObjectId _id;

    private String patientid;

    private String patientName;

    private String roomType;

    private String roomId;

    private String bedId;  // Added bedId support

    @JsonProperty("requestedDate")
    private Instant RequestedDate;

    @JsonProperty("status")
    private String Status;

    @Field("BookingType")
    private String BookingType;

    @JsonProperty("_id")
    public String get_id_asString() {
        return _id != null ? _id.toHexString() : null;
    }
    
   
    

   
    
}
