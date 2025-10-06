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
@Table(name = "conf_assign_rule_job")
public class ConfAssignRuleJobEntity {
    @Id
    @Column(name = "rule_job_id", nullable = false)
    private BigDecimal ruleJobId;

    @Column(name = "rule_id")
    private BigDecimal ruleId;

    @Column(name = "job_type_id")
    private BigDecimal jobTypeId;

    @Size(max = 1)
    @Column(name = "job_active_flag", length = 1)
    private String jobActiveFlag;

}