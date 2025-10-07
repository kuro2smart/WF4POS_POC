package th.co.muangthai.wf4pos.revamp.service.jpa;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import th.co.muangthai.wf4pos.revamp.model.entity.TrnsWorkListEntity;

import java.math.BigDecimal;
import java.util.List;


@Repository
public interface TnsWorkJobListRepository extends JpaRepository<TrnsWorkListEntity, Long> {

    List<TrnsWorkListEntity> findAllByWorkJobId(BigDecimal workJobId);


    List<TrnsWorkListEntity> findWorkListByWorkJobId(BigDecimal workJobId);
}
