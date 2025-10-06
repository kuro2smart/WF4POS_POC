package th.co.muangthai.wf4pos.revamp.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "log_job_assign")
public class LogJobAssignEntity {
    @Id
    @SequenceGenerator( name = "log_job_assign_seq", sequenceName = "log_job_assign_seq", allocationSize = 1)
    @GeneratedValue( strategy = GenerationType.IDENTITY, generator = "log_job_assign_seq" )
    @Column(name = "log_id", nullable = false)
    private BigDecimal logId;

    @Size(max = 50)
    @Column(name = "work_job_no", length = 50)
    private String workJobNo;

    @Column(name = "job_seq")
    private Integer jobSeq;

    @Column(name = "assign_type_id")
    private BigDecimal assignTypeId;

    @Column(name = "job_type_id")
    private BigDecimal jobTypeId;

    @Size(max = 50)
    @Column(name = "team", length = 50)
    private String team;

    @Column(name = "rule_id")
    private BigDecimal ruleId;

    @Column(name = "rule_job_id")
    private BigDecimal ruleJobId;

    @Size(max = 5)
    @Column(name = "job_channel", length = 5)
    private String jobChannel;

}