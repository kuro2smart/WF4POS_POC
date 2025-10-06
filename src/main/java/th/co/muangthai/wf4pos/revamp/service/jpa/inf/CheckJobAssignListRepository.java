package th.co.muangthai.wf4pos.revamp.service.jpa.inf;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import th.co.muangthai.wf4pos.revamp.model.dto.JobAssignListProjection;
import th.co.muangthai.wf4pos.revamp.model.entity.CheckJobAssignEntity;

import java.util.List;

@Repository
public interface CheckJobAssignListRepository extends JpaRepository<CheckJobAssignEntity, Long> {

    @Query(value =  "select\n" +
            "row_number() over ( order by mj.job_type_priority , mass.assign_type_priority , r.rule_priority) AS job_seq \n" +
            "  , mass.assign_type_id\n" +
            "  , mass.assign_type_name \n" +
            "  , mass.assign_type_priority \n" +
            "  , mj.job_type_id\n" +
            "  , mj.job_type_code \n" +
            "  , mj.job_type\n" +
            "  , r.rule_id \n" +
            "  , t.bpm_team \n" +
            "  , r.team\n" +
            "  , r.rule_priority \n" +
            "  , rj.rule_job_id \n" +
            "  , rj.job_active_flag\n" +
            " from conf_assign_rule r\n" +
            " inner join conf_assign_rule_job rj on r.rule_id = rj.rule_id \n" +
            " inner join mst_assignment_type mass on r.assign_type_id = mass.assign_type_id \n" +
            " inner join mst_job_type mj on rj.job_type_id = mj.job_type_id \n" +
            " inner join mst_team t on r.team = t.team \n" +
            " where r.rule_status='1' and rj.job_active_flag = '1'\n" +
            " and mj.job_type_code = :jobTypeCode\n" +
            " order by mj.job_type_priority , mass.assign_type_priority , r.rule_priority",nativeQuery = true)
    List<CheckJobAssignEntity> findCheckJobAssign(@Param("jobTypeCode") String jobTypeCode);

}
