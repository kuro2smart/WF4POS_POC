package th.co.muangthai.wf4pos.revamp.model.vw;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Immutable;

/**
 * Mapping for DB view
 */
@Getter
@Setter
@Entity
@Immutable
@Table(name = "view_all_task_menu")
public class ViewAllTaskMenuEntity {

    @Id
    @Column(name = "viewno")
    private Integer viewno;

    @Column(name = "menugroup", length = Integer.MAX_VALUE)
    private String menugroup;

    @Column(name = "id", length = Integer.MAX_VALUE)
    private String id;

    @Column(name = "label", length = Integer.MAX_VALUE)
    private String label;

    @Column(name = "cntjob")
    private Integer cntjob;

    @Column(name = "priority", length = Integer.MAX_VALUE)
    private String priority;

}