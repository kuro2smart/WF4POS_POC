package th.co.muangthai.wf4pos.revamp.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "mst_job_type")
public class MstJobTypeEntity {
    @Id
    @Column(name = "job_type_id", nullable = false)
    private Integer jobTypeId;

    @Size(max = 20)
    @Column(name = "job_type_code", length = 20)
    private String jobTypeCode;

    @Size(max = 200)
    @Column(name = "job_type", length = 200)
    private String jobType;

    @Size(max = 20)
    @Column(name = "job_doc_code", length = 20)
    private String jobDocCode;

    @Size(max = 1)
    @Column(name = "job_type_status", length = 1)
    private String jobTypeStatus;

    @Column(name = "job_type_priority")
    private Integer jobTypePriority;

}