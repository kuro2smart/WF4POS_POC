package th.co.muangthai.wf4pos.revamp.service.jpa.inf;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import th.co.muangthai.wf4pos.revamp.model.vw.ViewAllTaskMenuEntity;

import java.util.List;

@Repository
public interface ViewAllTaskMenuRepository extends JpaRepository<ViewAllTaskMenuEntity, Integer> {

}
