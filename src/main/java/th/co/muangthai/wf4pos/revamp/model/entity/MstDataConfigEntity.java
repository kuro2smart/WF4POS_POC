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
@Table(name = "mst_data_config")
public class MstDataConfigEntity {

    @Id
    @Column(name = "data_id")
    private BigDecimal dataId;

    @Column(name = "data_value", length = 1000)
    private String dataValue;

}