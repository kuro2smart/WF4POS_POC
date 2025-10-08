package th.co.muangthai.wf4pos.revamp.service.jpa.inf;


import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import th.co.muangthai.wf4pos.revamp.model.entity.InfEndrLogFileDetailEntity;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface InfEndrLogFileDetailRepository extends JpaRepository<InfEndrLogFileDetailEntity, BigDecimal> {



    @Modifying
    @Transactional
    @Query("""
    UPDATE InfEndrLogFileDetailEntity t  \s
    SET t.wfFlag = 'A' \s
    WHERE t.wfFlag = 'L'  \s
    and t.endrLogDetailId IN  (select v.endrLogDetailId from TrnsWorkListEntity v where v.taskNo = :taskNo  )
""")
    int updateInfEndrLogFileDetail(@Param("taskNo") String taskNo);

    @Modifying
    @Transactional
    @Query("""
    UPDATE InfEndrLogFileDetailEntity t  \s
    SET t.wfFlag = 'A' \s
    WHERE t.wfFlag = 'L'  \s
    and t.endrLogDetailId IN  (select v.endrLogDetailId from TrnsWorkListEntity v where v.taskNo in :taskNos  )
""")
    int updateInfEndrLogFileDetailBatch(@Param("taskNos") List<String> taskNos);

    @Modifying
    @Transactional
    @Query("""
    UPDATE InfEndrLogFileDetailEntity t  \s
    SET t.wfFlag = 'L' \s
       ,t.workJobNo = :workJobNo \s
       WHERE t.endrLogDetailId = :endrLogDetailId
""")
    int updateInfEndrLogFileDetailByEndrLogDetailId(@Param("endrLogDetailId") BigDecimal endrLogDetailId,
                                                    @Param("workJobNo") String workJobNo);




}
