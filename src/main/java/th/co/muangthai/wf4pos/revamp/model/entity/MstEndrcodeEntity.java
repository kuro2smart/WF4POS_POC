package th.co.muangthai.wf4pos.revamp.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "mst_endrcode")
public class MstEndrcodeEntity {
    @Id
    @Column(name = "endr_code")
    private String endrCode;

    @Column(name = "endr_desc")
    private String endrDesc;

    @Column(name = "flag")
    private String flag;

    @Column(name = "priority")
    private BigDecimal priority;

    @Column(name = "job_type_id")
    private BigDecimal jobTypeId;

}