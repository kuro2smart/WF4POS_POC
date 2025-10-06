package th.co.muangthai.wf4pos.revamp.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
public class DocEdasEntity {
    @Id
    @Column(name = "policy_no")
    private  String policyNo;

    @Column(name = "document_id")
    private  String documentId;

    @Column(name = "doc_status")
    private  String docStatus;

    @Column(name = "upd_date ")
    private LocalDateTime updDate;

}