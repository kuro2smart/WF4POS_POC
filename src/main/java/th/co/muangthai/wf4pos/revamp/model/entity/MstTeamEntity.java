package th.co.muangthai.wf4pos.revamp.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "mst_team")
public class MstTeamEntity {
    @Id
    @Column(name = "team", nullable = false, length = Integer.MAX_VALUE)
    private String team;

    @Column(name = "dept_id")
    private BigDecimal deptId;

    @Size(max = 10)
    @Column(name = "bpm_team", length = 10)
    private String bpmTeam;

    @Size(max = 100)
    @Column(name = "team_desc", length = 100)
    private String teamDesc;

    @Size(max = 1)
    @Column(name = "status", length = 1)
    private String status;

}