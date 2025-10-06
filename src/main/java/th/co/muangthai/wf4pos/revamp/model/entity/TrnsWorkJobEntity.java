package th.co.muangthai.wf4pos.revamp.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Date;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "trns_work_job")
public class TrnsWorkJobEntity {
    @Id
    @SequenceGenerator( name = "trns_work_job_seq", sequenceName = "trns_work_job_seq", allocationSize = 1)
    @GeneratedValue( strategy = GenerationType.IDENTITY, generator = "trns_work_job_seq" )
    @Column(name = "work_job_id", nullable = false)
    private BigDecimal workJobId;

    @Size(max = 20)
    @Column(name = "assign_rule_id", length = 20)
    private String assignRuleId;

    @Column(name = "work_date")
    private Instant workDate;

    @Size(max = 50)
    @Column(name = "work_job_no", length = 50)
    private String workJobNo;

    @Column(name = "rule_job_id")
    private BigDecimal ruleJobId;

}