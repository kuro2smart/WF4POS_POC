package th.co.muangthai.wf4pos.revamp.service.jpa.inf;


import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import th.co.muangthai.wf4pos.revamp.model.dto.InfEndrLogFileDetail;
import th.co.muangthai.wf4pos.revamp.model.entity.InfEndrLogFileDetailEntity;
import th.co.muangthai.wf4pos.revamp.model.entity.SchInfEndrLogFileDetailEntity;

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


    @Query(value = """ 
            SELECT d.endr_log_detail_id
                         , d.endr_log_id
                         , d.file_name
                         , d.doc_type
                         , d.url_pdf
                         , d.policy_no
                         , d.client_no
                         , d.client_name
                         , d.pdf_date
                         , d.eff_date
                         , d.endr_code
                         , d.team
                         , d.birth_date
                         , d.pdfrec
                         , d.user400
                         , d.validate_flag
                         , d.wf_flag
                         , endr.endr_desc
                         , endr.flag
                         , endr.priority
                         , endr.job_type_id
                          from inf_endr_log_file_detail d
                          left join mst_endrcode endr on d.endr_code = endr.endr_code\s
                          where d.wf_flag is null
                          and d.team = :team
                          and endr.job_type_id = :jobTypeId """, nativeQuery = true)
    List<InfEndrLogFileDetail> schInfEndrLogFileDetailList(@Param("team") String team,
                                                           @Param("jobTypeId") BigDecimal jobTypeId);
}
