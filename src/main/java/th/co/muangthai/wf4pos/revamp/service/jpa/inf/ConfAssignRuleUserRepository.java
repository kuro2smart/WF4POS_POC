package th.co.muangthai.wf4pos.revamp.service.jpa.inf;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import th.co.muangthai.wf4pos.revamp.model.dto.AssignUser;
import th.co.muangthai.wf4pos.revamp.model.dto.AssignUserList;
import th.co.muangthai.wf4pos.revamp.model.dto.ConfAssignRuleUser;
import th.co.muangthai.wf4pos.revamp.model.dto.UserWorkListNative;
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

    @Query(value = """
        select ru.rule_user_id
        from conf_assign_rule_user ru\s
        where ru.rule_id =:ruleId \s
        group by ru.user_last_checkpoint , ru.user_priority ,ru.rule_user_id
        order by ru.user_last_checkpoint , ru.user_priority
        LIMIT 1
    """, nativeQuery = true)
    List<ConfAssignRuleUser> findConfAssignRuleUser(@Param("ruleId") BigDecimal ruleId);

    @Query(value = """
        select 10000+row_number() over ( order by ru.user_priority ) as user_runno\s
                 ,u.userid,ru.rule_user_id\s
                from conf_assign_rule_user ru\s
                inner join conf_assign_rule_user_job ruj on ru.rule_user_id = ruj.rule_user_id\s
                inner join conf_user_profile u on ru.user_profile_id = u.user_profile_id
                 where ru.rule_id = :ruleId\s
                 and ruj.job_type_id = :jobTypeId\s
                 and ruj.rule_user_job_active_flag = '1'
                 and ru.rule_user_id >= :ruleUserId \s
                union
                select 20000+row_number() over ( order by ru.user_priority ) as user_runno\s
                 ,u.userid, ru.rule_user_id\s
                from conf_assign_rule_user ru\s
                inner join conf_assign_rule_user_job ruj on ru.rule_user_id = ruj.rule_user_id\s
                inner join conf_user_profile u on ru.user_profile_id = u.user_profile_id
                 where ru.rule_id =:ruleId
                 and ruj.job_type_id = :jobTypeId\s
                 and ruj.rule_user_job_active_flag = '1'
                 and ru.rule_user_id < :ruleUserId
    """, nativeQuery = true)
    List<AssignUser> findAssignUserByRuleId(@Param("ruleId") BigDecimal ruleId
                                            ,@Param("jobTypeId") BigDecimal jobTypeId
                                            ,@Param("ruleUserId") BigDecimal ruleUserId);


    @Query(value = """
            select   1 as user_runno \s
                  , array_to_string(ARRAY_AGG(u.userid ORDER BY ru.user_priority),',') AS userid \s
           from conf_assign_rule_user ru\s
           inner join conf_assign_rule_user_job ruj on ru.rule_user_id = ruj.rule_user_id\s
           inner join conf_user_profile u on ru.user_profile_id  = u.user_profile_id\s
           where ruj.rule_user_job_active_flag = '1'
           and ru.rule_id =:ruleId \s
           and ruj.job_type_id =:jobTypeId \s
    """, nativeQuery = true)
    List<AssignUserList> findAssignUserListByRuleId(@Param("ruleId") BigDecimal ruleId,
                                                    @Param("jobTypeId") BigDecimal jobTypeId);




    @Modifying
    @Transactional
    @Query("""
    UPDATE ConfAssignRuleUserEntity t \s
    SET t.userLastCheckpoint = CURRENT_TIMESTAMP
    WHERE t.ruleUserId = :ruleUserId
""")
    int updateConfAssignRuleUserByRuleUserId(@Param("ruleUserId") BigDecimal ruleUserId);

}
