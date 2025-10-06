package th.co.muangthai.wf4pos.revamp.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "trns_work_list")
public class TrnsWorkListEntity {
    @Id
    @SequenceGenerator( name = "trns_work_list_seq", sequenceName = "trns_work_list_seq", allocationSize = 1)
    @GeneratedValue( strategy = GenerationType.IDENTITY, generator = "trns_work_list_seq" )
    @Column(name = "work_list_id")
    private BigDecimal workListId;

    @Column(name = "work_job_id")
    private BigDecimal workJobId;

    @Column(name = "task_no")
    private String taskNo;

    @Column(name = "ref_task_no")
    private String refTaskNo;

    @Column(name = "policy_no")
    private String policyNo;

    @Column(name = "endr_code")
    private String endrCode;

    @Column(name = "endr_effective_date")
    private LocalDateTime endrEffectiveDate;

    @Column(name = "endr_create_date")
    private LocalDateTime endrCreateDate;

    @Column(name = "team")
    private String team;

    @Column(name = "job_assign_date")
    private LocalDateTime jobAssignDate;

    @Column(name = "edas_doc_date")
    private LocalDateTime edasDocDate;

    @Column(name = "edas_doc_status")
    private String edasDocStatus;

    @Column(name = "job_status")
    private String jobStatus;

    @Column(name = "work_status")
    private String workStatus;

    @Column(name = "assignee_id")
    private String assigneeId;

    @Column(name = "acquirer_id")
    private String acquirerId;

    @Column(name = "priority")
    private BigDecimal priority;

    @Column(name = "endr_log_detail_id")
    private BigDecimal endrLogDetailId;

    @Column(name = "endr_log_file_name")
    private String endrLogFileName;

    @Column(name = "endr_create_by")
    private String endrCreateBy;

}