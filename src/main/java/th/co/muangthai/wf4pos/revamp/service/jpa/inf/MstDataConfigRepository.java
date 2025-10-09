package th.co.muangthai.wf4pos.revamp.service.jpa.inf;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import th.co.muangthai.wf4pos.revamp.model.dto.MstDataConfigDto;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface MstDataConfigRepository extends JpaRepository<MstDataConfigDto, Long> {
    @Query(value = """
            SELECT data_value as dataValue  FROM mst_data_config where data_id=:dataId
    """, nativeQuery = true)
    MstDataConfigDto findMstDataConfigByDataId(@Param("dataId") BigDecimal workJobId);
}
