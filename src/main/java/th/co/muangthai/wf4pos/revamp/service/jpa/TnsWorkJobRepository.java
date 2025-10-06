package th.co.muangthai.wf4pos.revamp.service.jpa;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import th.co.muangthai.wf4pos.revamp.model.entity.TrnsWorkJobEntity;

import java.util.List;


@Repository
public interface TnsWorkJobRepository extends JpaRepository<TrnsWorkJobEntity, Long> {

    List<TrnsWorkJobEntity> findAllByWorkJobNo(String workJobNo);




}
