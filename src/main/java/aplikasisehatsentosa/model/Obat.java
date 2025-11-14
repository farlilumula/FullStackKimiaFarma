package aplikasisehatsentosa.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

public class Obat {

    public long id;
    public String name;
    public String unit;
    public BigDecimal price;
    public int stock;
    public int minStock;
    public LocalDate expiryDate;
    public String status;
    public LocalDateTime createdAt;

    public Map<String, Object> toMap() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", id);
        m.put("name", name);
        m.put("unit", unit);
        m.put("price", price.toPlainString());
        m.put("stock", stock);
        m.put("minStock", minStock);
        m.put("expiryDate", expiryDate != null ? expiryDate.toString() : null);
        m.put("status", status);
        m.put("createdAt", createdAt != null ? createdAt.toString() : null);
        return m;
    }
}
