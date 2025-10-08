package th.co.muangthai.wf4pos.revamp.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import th.co.muangthai.wf4pos.revamp.model.dto.AssignUser;
import th.co.muangthai.wf4pos.revamp.model.dto.WorkListByTask;
import th.co.muangthai.wf4pos.revamp.service.jpa.inf.ConfAssignRuleUserRepository;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public final class AssignRoundRobinService {

    private Logger logger = LogManager.getLogger(AssignRoundRobinService.class);

    // สำหรับ Round Robin: ต้องเป็น Thread-Safe Counter
    private final AtomicInteger roundRobinCounter = new AtomicInteger(0);
    private final AtomicInteger roundRobinCounterWorkListNative = new AtomicInteger(0);
    private final ConfAssignRuleUserRepository confAssignRuleUserRepository;

    public AssignRoundRobinService(ConfAssignRuleUserRepository confAssignRuleUserRepository) {
        this.confAssignRuleUserRepository = confAssignRuleUserRepository;
    }


    // ----------------------------------------------------------------------
    // 1. จำลองการแจกงานแบบ Round Robin
    // ----------------------------------------------------------------------
    /**
     * แจกงานโดยหมุนเวียนไปตามลำดับของ workers อย่างเท่าเทียมกัน (Thread-Safe)
     *
     * @param taskName ชื่องานที่ต้องการแจก
     * @return ชื่อ Worker ที่ได้รับมอบหมาย
     */
    public String assignTaskRoundRobinDefault(final String taskName, List<AssignUser> assignUserList) {
        if (assignUserList.isEmpty()) {
            return "No workers available.";
        }

        // 1. ดึงค่าปัจจุบันและเพิ่มขึ้น 1 ในแบบ Atomic
        final int index = roundRobinCounter.getAndIncrement() % assignUserList.size();

        // 2. ป้องกันไม่ให้ index ติดลบ (ในกรณีที่ counter overflow)
        final int workerIndex = Math.abs(index);

        final AssignUser assignedWorker = assignUserList.get(workerIndex);
        return String.format("Task '%s' assigned to Worker (Round Robin): %s", taskName, assignedWorker);
    }



    /**
     * แจกงานโดยหมุนเวียนไปตามลำดับของ workers อย่างเท่าเทียมกัน (Thread-Safe)
     *
     * @param tasks    รายการงานที่ต้องการแจก
     * @param workers  รายชื่อผู้ใช้งานที่พร้อมรับงาน
     * @return Map ของผู้ใช้งานและรายการงานที่ได้รับมอบหมาย
     */
    public Map<AssignUser, List<WorkListByTask>> assignTaskRoundRobin(List<WorkListByTask> tasks, List<AssignUser> workers) {
        if (tasks.isEmpty() || workers.isEmpty()) {
            throw new IllegalArgumentException("Task list or worker list is empty");
        }

        Map<AssignUser, List<WorkListByTask>> assignmentMap = new LinkedHashMap<>();

        for (WorkListByTask task : tasks) {
            int index = Math.abs(roundRobinCounterWorkListNative.getAndIncrement() % workers.size());
            AssignUser worker = workers.get(index);

            assignmentMap.computeIfAbsent(worker, k -> new ArrayList<>()).add(task);
            logger.info("Assigned RoundRobin task [{}] to worker [{}]", task.taskNo(), worker.userId());
        }

        // ✅ reset counter เมื่อเกินค่า safe limit (เช่น 1_000_000)
        if (roundRobinCounterWorkListNative.get() > 1_000_000) {
            roundRobinCounterWorkListNative.set(0);
        }

        return assignmentMap;
    }



}
