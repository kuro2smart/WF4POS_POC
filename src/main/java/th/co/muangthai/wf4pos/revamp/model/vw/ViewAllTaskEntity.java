package th.co.muangthai.wf4pos.revamp.model.vw;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Immutable;
import th.co.muangthai.wf4pos.revamp.model.vw.key.ViewAllTaskKey;

import java.math.BigDecimal;

/**
 * Mapping for DB view
 */
@Getter
@Setter
@Entity
@Immutable
@IdClass(ViewAllTaskKey.class)
@Table(name = "view_all_task")
public class ViewAllTaskEntity {

    @Id
    @Column(name = "view_no")
    private Integer viewNo;

    @Id
    @Column(name = "work_list_id", precision = 38, scale = 2)
    private BigDecimal workListId;

    @Id
    @Column(name = "work_job_id", precision = 38, scale = 2)
    private BigDecimal workJobId;

    @Column(name = "task_no")
    private String taskNo;

    @Column(name = "ref_task_no")
    private String refTaskNo;

    @Column(name = "policy_no")
    private String policyNo;

    @Column(name = "endr_code")
    private String endrCode;

    @Column(name = "endr_effective_date", length = Integer.MAX_VALUE)
    private String endrEffectiveDate;

    @Column(name = "endr_create_date", length = Integer.MAX_VALUE)
    private String endrCreateDate;

    @Column(name = "team")
    private String team;

    @Column(name = "job_assign_date", length = Integer.MAX_VALUE)
    private String jobAssignDate;

    @Column(name = "edas_doc_date", length = Integer.MAX_VALUE)
    private String edasDocDate;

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

    @Column(name = "priority", precision = 38, scale = 2)
    private BigDecimal priority;

    @Column(name = "endr_log_detail_id", precision = 38, scale = 2)
    private BigDecimal endrLogDetailId;

    @Column(name = "endr_log_file_name")
    private String endrLogFileName;

    @Column(name = "endr_create_by")
    private String endrCreateBy;

    @Column(name = "endr_desc")
    private String endrDesc;

    @Column(name = "endr_log_id", precision = 38, scale = 2)
    private BigDecimal endrLogId;

    @Column(name = "file_name")
    private String fileName;

    @Column(name = "doc_type")
    private String docType;

    @Column(name = "url_pdf")
    private String urlPdf;

    @Column(name = "client_no")
    private String clientNo;

    @Column(name = "client_name")
    private String clientName;

    @Column(name = "pdf_date")
    private String pdfDate;

    @Column(name = "eff_date")
    private String effDate;

    @Column(name = "birth_date")
    private String birthDate;

    @Column(name = "pdfrec")
    private String pdfrec;

    @Column(name = "user400")
    private String user400;

    @Column(name = "validate_flag")
    private String validateFlag;

    @Column(name = "wf_flag")
    private String wfFlag;

    @Column(name = "create_date", length = Integer.MAX_VALUE)
    private String createDate;

    @Column(name = "create_by")
    private String createBy;

}