package training.iqgateway.entities;

import java.util.Date;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import lombok.Data;

@Data
@Document(collection = "notifications")
public class Notification {

    @Id
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId _id;

    private String patientId;

    private String title;

    private String message;

    private String type; // e.g. BOOKING_APPROVED, TRANSFER_APPROVED, DISCHARGED, CLAIM_APPROVED

    private boolean read;

    private Date createdAt;

    private Date readAt;
}
