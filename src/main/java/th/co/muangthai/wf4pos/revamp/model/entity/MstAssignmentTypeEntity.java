package th.co.muangthai.wf4pos.revamp.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "mst_assignment_type")
public class MstAssignmentTypeEntity {
    @Id
    @Column(name = "assign_type_id", nullable = false)
    private BigDecimal assignTypeId;

    @Size(max = 200)
    @Column(name = "assign_type_name", length = 200)
    private String assignTypeName;

    @Size(max = 1)
    @Column(name = "assign_type_status", length = 1)
    private String assignTypeStatus;

    @Column(name = "assign_type_priority")
    private Integer assignTypePriority;

}