package th.co.muangthai.wf4pos.revamp.service.jpa.inf;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import th.co.muangthai.wf4pos.revamp.model.entity.DocEdasEntity;

import java.util.List;

@Repository
public interface DocEdasRepository extends JpaRepository<DocEdasEntity, Long> {

    @Query(value = "select d.doc_status\n" +
            ",d.upd_date \n" +
            ",d.policy_no\n" +
            ",d.document_id\n" +
            " from view_data_4pos d \n" +
            "    where d.policy_no =:policyNo", nativeQuery = true)
    DocEdasEntity findByPolicyNo(@Param("policyNo") String policyNo);


}
