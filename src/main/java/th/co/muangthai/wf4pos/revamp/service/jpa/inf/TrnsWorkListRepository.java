package th.co.muangthai.wf4pos.revamp.service.jpa.inf;


import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import th.co.muangthai.wf4pos.revamp.model.dto.WorkListByTask;
import th.co.muangthai.wf4pos.revamp.model.dto.WorkListProjection;
import th.co.muangthai.wf4pos.revamp.model.entity.TrnsWorkListEntity;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface TrnsWorkListRepository extends JpaRepository<TrnsWorkListEntity, BigDecimal> {

    @Query(value = """
               SELECT
                   l.work_list_id,
                   l.work_job_id,
                   l.task_no,
                   l.ref_task_no,
                   l.policy_no,
                   l.endr_code,
                   l.endr_effective_date,
                   l.endr_create_date,
                   l.team,
                   l.job_assign_date,
                   l.edas_doc_date,
                   l.edas_doc_status,
                   l.job_status,
                   l.work_status,
                   l.assignee_id,
                   l.acquirer_id,
                   l.priority,
                   l.endr_log_detail_id,
                   l.endr_log_file_name,
                   l.endr_create_by,
                   e.endr_desc,
                   e.flag,
                   e.job_type_id,
                   d.endr_log_id,
                   d.file_name,
                   d.doc_type,
                   d.url_pdf,
                   d.client_no,
                   d.client_name,
                   d.pdf_date,
                   d.eff_date,
                   d.birth_date,
                   d.pdfrec,
                   d.user400,
                   d.validate_flag,
                   d.wf_flag,
                   d.create_date,
                   d.create_by
               FROM
                   trns_work_list l
                       LEFT JOIN
                   mst_endrcode e
                   ON l.endr_code = e.endr_code
                       LEFT JOIN
                   inf_endr_log_file_detail d
                   ON l.endr_log_detail_id = d.endr_log_detail_id
            """, nativeQuery = true)
    List<Object[]> findWorkListDetailsNative();

    // หากคุณต้องการให้ Map เข้าสู่ DTO โดยตรง คุณต้องใช้ Constructor Expression
    @Query(value = """
              SELECT new th.co.muangthai.wf4pos.revamp.model.dto.WorkListProjection(
                  l.workListId, l.workJobId , l.taskNo, l.refTaskNo, l.policyNo, l.endrCode ,
                  l.endrEffectiveDate, l.endrCreateDate , l.team , l.jobAssignDate , l.edasDocDate ,
                  l.edasDocStatus, l.jobStatus , l.workStatus , l.assigneeId , l.acquirerId ,
                  l.priority , l.endrLogDetailId , l.endrLogFileName , l.endrCreateBy , 
                  e.endrDesc , e.flag , e.jobTypeId , d.endrLogId , d.fileName , d.docType , d.urlPdf ,
                  d.clientNo , d.clientName , d.pdfDate , d.effDate , d.birthDate ,
                  d.pdfrec , d.user400 , d.validateFlag , d.wfFlag , d.createDate , d.createBy
              )
             FROM TrnsWorkListEntity l
             LEFT JOIN MstEndrcodeEntity e ON l.endrCode = e.endrCode
             LEFT JOIN InfEndrLogFileDetailEntity d ON l.endrLogDetailId = d.endrLogDetailId
            """)
    List<WorkListProjection> findWorkListDetailsProjection();

    @Query(value = """
    SELECT * FROM ( 
        SELECT MIN(t.policy_no) as policy_no, t.task_no 
        FROM trns_work_list t 
        GROUP BY t.task_no
    ) AS subquery
    ORDER BY subquery.policy_no, subquery.task_no
    """, nativeQuery = true)
    List<WorkListByTask> findWorkListByTask();


    @Query(value = """
            SELECT * FROM (
                SELECT MIN(t.policy_no) as policy_no, t.task_no
                FROM trns_work_list t\s
                WHERE t.work_job_id =:workJobId AND t.job_status='L'
                GROUP BY t.task_no
                ) AS subquery
                ORDER BY subquery.policy_no, subquery.task_no
    """, nativeQuery = true)
    List<WorkListByTask> findWorkListByWorkJobId(@Param("workJobId") BigDecimal workJobId);



    @Modifying
    @Transactional
    @Query("""
    UPDATE TrnsWorkListEntity t \s
    SET t.jobAssignDate = CURRENT_TIMESTAMP,
        t.jobStatus = 'A',
        t.workStatus = 'A',
        t.assigneeId = :userProfileId
    WHERE t.taskNo = :taskNo
""")
    int updateTrnsWorkListByTaskNo(@Param("userProfileId") String userProfileId,
                                   @Param("taskNo") String taskNo);


    @Modifying
    @Transactional
    @Query("""
    UPDATE TrnsWorkListEntity t
    SET t.jobAssignDate = CURRENT_TIMESTAMP,
        t.jobStatus = 'A',
        t.workStatus = 'A',
        t.assigneeId = :userId
    WHERE t.taskNo IN :taskNos
""")
    int updateTrnsWorkListRoundRobin(@Param("userId") String userId,
                                     @Param("taskNos") List<String> taskNos);



    @Modifying
    @Transactional
    @Query("""
    UPDATE TrnsWorkListEntity t
    SET t.jobAssignDate = CURRENT_TIMESTAMP,
        t.jobStatus = 'A',
        t.workStatus = 'A',
        t.assigneeId = :userId
    WHERE t.assigneeId is null and t.taskNo IN :taskNos
""")
    int updateTrnsWorkListPool(@Param("userId") String userId,
                                @Param("taskNos") List<String> taskNos);

}
