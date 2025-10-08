package th.co.muangthai.wf4pos.revamp.service.jpa.inf;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import th.co.muangthai.wf4pos.revamp.model.entity.DocEdasEntity;


@Repository
public interface DocEdasRepository extends JpaRepository<DocEdasEntity, Long> {

    @Query(value = """ 
           SELECT d.doc_status 
                ,d.upd_date 
                ,d.policy_no
                ,d.document_id
             FROM view_data_4pos d 
             WHERE d.policy_no =:policyNo""", nativeQuery = true)
    DocEdasEntity findByPolicyNo(@Param("policyNo") String policyNo);

}
