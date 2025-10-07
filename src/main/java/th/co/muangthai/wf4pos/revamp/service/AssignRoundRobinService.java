package th.co.muangthai.wf4pos.revamp.service;

import jakarta.annotation.PostConstruct;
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

    // Worker Pool จำลอง (ใช้สำหรับ Round Robin และ Pool)
//    private final List<String> wo rkers = List.of("Worker-A", "Worker-B", "Worker-C");
//    List<UserWorkListNative> workListNative;
    // สำหรับ Round Robin: ต้องเป็น Thread-Safe Counter
    private final AtomicInteger roundRobinCounter = new AtomicInteger(0);
    private final AtomicInteger roundRobinCounterWorkListNative = new AtomicInteger(0);
    private final ConfAssignRuleUserRepository confAssignRuleUserRepository;

    public AssignRoundRobinService(ConfAssignRuleUserRepository confAssignRuleUserRepository) {
        this.confAssignRuleUserRepository = confAssignRuleUserRepository;
    }

    @PostConstruct
    public void init() {

//        workListNative = confAssignRuleUserRepository.findUserWorkListNative();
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

    public Map<AssignUser, List<WorkListByTask>> assignTaskRoundRobinForDataWorker(final String taskName, List<WorkListByTask> assignTasks, List<AssignUser> assignWorkers) {


        if (assignWorkers == null || assignWorkers.isEmpty()) {
            throw new IllegalArgumentException("Worker list must not be empty");
        }

        Map<AssignUser, List<WorkListByTask>> assignmentMap = new LinkedHashMap<>();
        // เตรียม list ว่างให้ทุก worker
        for (AssignUser worker : assignWorkers) {
            assignmentMap.put(worker, new ArrayList<>());
        }

        // แจกงานแบบ round robin
        for (int i = 0; i < assignTasks.size(); i++) {
            AssignUser worker = assignWorkers.get(i % assignWorkers.size());
            WorkListByTask task = assignTasks.get(i);
            logger.info("Assign to Worker (Round Robin) %s -> %s%n", task, worker);

            assignmentMap.get(worker).add(assignTasks.get(i));
        }

        return assignmentMap;
    }

    // ✅ ใช้ AtomicInteger + mod รอบเดียวจบ
    public Map<AssignUser, List<WorkListByTask>> assignTaskRoundRobin(final String taskName,List<WorkListByTask> tasks, List<AssignUser> workers) {
        if (tasks.isEmpty() || workers.isEmpty()) {
            throw new IllegalArgumentException("Task list or worker list is empty");
        }

        Map<AssignUser, List<WorkListByTask>> assignmentMap = new LinkedHashMap<>();

        for (WorkListByTask task : tasks) {
            int index = Math.abs(roundRobinCounterWorkListNative.getAndIncrement() % workers.size());
            AssignUser worker = workers.get(index);

            assignmentMap.computeIfAbsent(worker, k -> new ArrayList<>()).add(task);
            logger.info("Assigned task [{}] to worker [{}]", task.taskNo(), worker.userId());
        }

        // ✅ reset counter เมื่อเกินค่า safe limit (เช่น 1_000_000)
        if (roundRobinCounterWorkListNative.get() > 1_000_000) {
            roundRobinCounterWorkListNative.set(0);
        }

        return assignmentMap;
    }



}
