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
@Table(name = "conf_assign_rule")
public class ConfAssignRuleEntity {
    @Id
    @Column(name = "rule_id", nullable = false)
    private BigDecimal ruleId;

    @Size(max = 300)
    @Column(name = "rule_desc", length = 300)
    private String ruleDesc;

    @Size(max = 20)
    @Column(name = "team", length = 20)
    private String team;

    @Column(name = "assign_type_id")
    private BigDecimal assignTypeId;

    @Column(name = "rule_priority")
    private Integer rulePriority;

    @Size(max = 1)
    @Column(name = "rule_status", length = 1)
    private String ruleStatus;

}