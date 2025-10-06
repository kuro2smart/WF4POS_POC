package th.co.muangthai.wf4pos.revamp.service.jpa.inf;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import th.co.muangthai.wf4pos.revamp.model.entity.SchInfEndrLogFileDetailEntity;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface SchInfEndrLogFileDetailRepository extends JpaRepository<SchInfEndrLogFileDetailEntity, Long> {

    @Query(value = " SELECT d.endr_log_detail_id\n" +
                    ", d.endr_log_id\n" +
                    ", d.file_name\n" +
                    ", d.doc_type\n" +
                    ", d.url_pdf\n" +
                    ", d.policy_no\n" +
                    ", d.client_no\n" +
                    ", d.client_name\n" +
                    ", d.pdf_date\n" +
                    ", d.eff_date\n" +
                    ", d.endr_code\n" +
                    ", d.team\n" +
                    ", d.birth_date\n" +
                    ", d.pdfrec, d.user400\n" +
                    ", d.validate_flag\n" +
                    ", d.wf_flag\n" +
                    ", endr.endr_desc\n" +
                    ", endr.flag\n" +
                    ", endr.priority\n" +
                    ", endr.job_type_id\n" +
            " from inf_endr_log_file_detail d\n" +
            " left join mst_endrcode endr on d.endr_code = endr.endr_code \n" +
            " where d.wf_flag is null\n" +
            " and d.team = :team\n" +
            " and endr.job_type_id = :jobTypeId",nativeQuery = true)
    List<SchInfEndrLogFileDetailEntity> schInfEndrLogFileDetailList(@Param("team") String team
                                                                   ,@Param("jobTypeId") BigDecimal jobTypeId);


}
