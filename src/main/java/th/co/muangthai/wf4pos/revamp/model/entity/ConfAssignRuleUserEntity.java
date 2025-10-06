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
@Table(name = "conf_assign_rule_user")
public class ConfAssignRuleUserEntity {
    @Id
    @Column(name = "rule_user_id", nullable = false)
    private BigDecimal id;

    @Column(name = "rule_id")
    private BigDecimal ruleId;

    @Column(name = "user_profile_id", length = 20)
    private String userProfileId;

    @Column(name = "user_rule_active_flag", length = 1)
    private String userRuleActiveFlag;

}