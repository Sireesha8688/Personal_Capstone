package training.iqgateway.entities;

import lombok.Data;

import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.fasterxml.jackson.annotation.JsonProperty;

@Data
@Document(collection = "rooms")
public class Rooms {

    @Id
    private ObjectId _id;  

    private String type;
    private String status;
    private int floor;
    private String image;
    private String feature;
    private String description;
    private double price;
    private List<Bed> beds;

    @JsonProperty("_id")
    public String get_id_asString() {
        return _id != null ? _id.toHexString() : null;
    }

    @Data
    public static class Bed {
        private String bedId;
        private String status;
    }
}
