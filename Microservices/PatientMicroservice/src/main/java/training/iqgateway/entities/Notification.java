package training.iqgateway.entities;

import java.util.Date;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import lombok.Data;

@Data
@Document(collection = "notifications")
public class Notification {

    @Id
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId _id;

    private String notificationId; // hospitalClaim _id or patientId to link notification

    private String patientId;

    private String title;

    private String message;

    private String type; // e.g. BOOKING_APPROVED, TRANSFER_APPROVED, DISCHARGED, CLAIM_SETTLED

    private boolean read;

    private Date createdAt;

    private Date readAt;

    public Notification() {
        this.read = false;
        this.createdAt = new Date();
    }
    
    
    @JsonProperty("id")  // optional: to expose as "id" in JSON if you want
    public String getId() {
        return _id != null ? _id.toHexString() : null;
    }
}
