package th.co.muangthai.wf4pos.revamp.service.jpa.inf;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import th.co.muangthai.wf4pos.revamp.model.dto.UserWorkListNative;
import th.co.muangthai.wf4pos.revamp.model.dto.WorkListByTask;
import th.co.muangthai.wf4pos.revamp.model.entity.ConfAssignRuleUserEntity;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ConfAssignRuleUserRepository extends JpaRepository<ConfAssignRuleUserEntity, BigDecimal> {

    @Query(value = """
     select   ru.user_priority  as user_running_number, ru.user_profile_id \s
                                                  from conf_assign_rule_user ru \s
                                                  left join conf_user_profile u on ru.user_profile_id = u.user_profile_id\s
                                                  where ru.rule_user_id between 1 and 5
    """, nativeQuery = true)
    List<UserWorkListNative> findUserWorkListNative();
}
