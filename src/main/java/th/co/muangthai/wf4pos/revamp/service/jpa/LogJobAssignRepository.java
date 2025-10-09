package th.co.muangthai.wf4pos.revamp.service.jpa;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import th.co.muangthai.wf4pos.revamp.model.entity.LogJobAssignEntity;

import java.util.List;


@Repository
public interface LogJobAssignRepository extends JpaRepository<LogJobAssignEntity, Long> {


    List<LogJobAssignEntity> findAllByWorkJobNo(String workJobNo);
}
