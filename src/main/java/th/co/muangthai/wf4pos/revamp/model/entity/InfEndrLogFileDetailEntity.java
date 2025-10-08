package th.co.muangthai.wf4pos.revamp.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "inf_endr_log_file_detail")
public class InfEndrLogFileDetailEntity {
    @Id
    @Column(name = "endr_log_detail_id")
    private BigDecimal endrLogDetailId;

    @Column(name = "endr_log_id")
    private BigDecimal endrLogId;

    @Column(name = "file_name")
    private String fileName;

    @Column(name = "doc_type")
    private String docType;

    @Column(name = "url_pdf")
    private String urlPdf;

    @Column(name = "policy_no")
    private String policyNo;

    @Column(name = "client_no")
    private String clientNo;

    @Column(name = "client_name")
    private String clientName;

    @Column(name = "pdf_date")
    private String pdfDate;

    @Column(name = "eff_date")
    private String effDate;

    @Column(name = "endr_code")
    private String endrCode;

    @Column(name = "team")
    private String team;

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

    @Column(name = "create_date")
    private LocalDateTime createDate;

    @Column(name = "create_by")
    private String createBy;

    @Size(max = 50)
    @Column(name = "work_job_no", length = 50)
    private String workJobNo;

}