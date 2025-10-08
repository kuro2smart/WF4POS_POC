package th.co.muangthai.wf4pos.revamp.model.vw.key;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor // สำหรับการใช้งานที่ง่ายขึ้น
public class ViewAllTaskKey implements Serializable {

    // ต้องตรงกับฟิลด์ @Id ใน Entity
    private Integer viewNo;
    private BigDecimal workListId;
    private BigDecimal workJobId;

    // SonarQube Rule: ต้อง Override equals() และ hashCode()
    // เพื่อให้ JPA เปรียบเทียบ Keys ได้อย่างถูกต้อง
    /*@Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ViewAllTaskKey that = (ViewAllTaskKey) o;
        return Objects.equals(viewNo, that.viewNo) &&
                Objects.equals(workListId, that.workListId) &&
                Objects.equals(workJobId, that.workJobId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(viewNo, workListId, workJobId);
    }*/
}
