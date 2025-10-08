package th.co.muangthai.wf4pos.revamp.service.jpa.inf;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import th.co.muangthai.wf4pos.revamp.model.entity.TrnsWorkListEntity;
import th.co.muangthai.wf4pos.revamp.model.vw.ViewAllTaskEntity;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ViewAllTaskRepository extends JpaRepository<ViewAllTaskEntity, BigDecimal> {

    List<ViewAllTaskEntity> findByViewNo(Integer viewNo);
}
