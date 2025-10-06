package th.co.muangthai.wf4pos.revamp.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
public class CheckJobAssignEntity {
    @Id
    @Column(name = "job_seq")
    private  Integer jobSeq;

    @Column(name = "assign_type_id")
    private BigDecimal assignTypeId;

    @Column(name = "assign_type_name")
    private String assignTypeName;

    @Column(name = "assign_type_priority")
    private Integer assignTypePriority;

    @Column(name = "job_type_id")
    private BigDecimal jobTypeId;

    @Column(name = "job_type_code")
    private String jobTypeCode;

    @Column(name = "job_type")
    private String jobType;

    @Column(name = "rule_id")
    private BigDecimal ruleId;

    @Column(name = "bpm_team")
    private String bpmTeam;

    @Column(name = "team")
    private String team;

    @Column(name = "rule_priority")
    private Integer rulePriority;

    @Column(name = "rule_job_id")
    private BigDecimal ruleJobId;

    @Column(name = "job_active_flag")
    private Character jobActiveFlag;


}