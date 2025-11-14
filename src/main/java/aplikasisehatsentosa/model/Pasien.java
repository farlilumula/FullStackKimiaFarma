package aplikasisehatsentosa.model;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

public class Pasien {
    public long id;
    public String fullName;
    public String phone;
    public String address;
    public LocalDateTime createdAt;

    public Map<String, Object> toMap() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", id);
        m.put("fullName", fullName);
        m.put("phone", phone);
        m.put("address", address);
        m.put("createdAt", createdAt != null ? createdAt.toString() : null);
        return m;
    }
}
