package th.co.muangthai.wf4pos.revamp.service.task;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import th.co.muangthai.wf4pos.revamp.model.controller.ProcessDistributeWorkerResponse;
import th.co.muangthai.wf4pos.revamp.model.dto.AssignUser;
import th.co.muangthai.wf4pos.revamp.model.dto.UserWorkListNative;
import th.co.muangthai.wf4pos.revamp.model.dto.WorkListByTask;
import th.co.muangthai.wf4pos.revamp.service.jpa.inf.ConfAssignRuleUserRepository;

import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public final class TaskDistributorService {

    // Worker Pool จำลอง (ใช้สำหรับ Round Robin และ Pool)
    private final List<String> workers = List.of("Worker-A", "Worker-B", "Worker-C");
    List<UserWorkListNative> workListNative;
    // สำหรับ Round Robin: ต้องเป็น Thread-Safe Counter
    private final AtomicInteger roundRobinCounter = new AtomicInteger(0);
    private final AtomicInteger roundRobinCounterWorkListNative = new AtomicInteger(0);

    // สำหรับ Pool: ใช้ Queue เพื่อจำลองการรอคิว
    private final Queue<String> taskPool = new ConcurrentLinkedQueue<>();

    private final ConfAssignRuleUserRepository confAssignRuleUserRepository;

    public TaskDistributorService(ConfAssignRuleUserRepository confAssignRuleUserRepository) {
        this.confAssignRuleUserRepository = confAssignRuleUserRepository;
    }

    @PostConstruct
    public void init() {
        workListNative = confAssignRuleUserRepository.findUserWorkListNative();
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
    public String assignTaskRoundRobinDefault(final String taskName) {
        if (workers.isEmpty()) {
            return "No workers available.";
        }

        // 1. ดึงค่าปัจจุบันและเพิ่มขึ้น 1 ในแบบ Atomic
        final int index = roundRobinCounter.getAndIncrement() % workers.size();

        // 2. ป้องกันไม่ให้ index ติดลบ (ในกรณีที่ counter overflow)
        final int workerIndex = Math.abs(index);

        final String assignedWorker = workers.get(workerIndex);
        return String.format("Task '%s' assigned to Worker (Round Robin): %s", taskName, assignedWorker);
    }

    public String assignTaskRoundRobinForDataWorker(final boolean workerDefault, final String taskName, ProcessDistributeWorkerResponse.WorkingTask wt) {
        if (workerDefault) {
            return assignTaskRoundRobinDefault(taskName);
        }

        // 1. ดึงค่าปัจจุบันและเพิ่มขึ้น 1 ในแบบ Atomic
        final int index = roundRobinCounterWorkListNative.getAndIncrement() % workListNative.size();

        // 2. ป้องกันไม่ให้ index ติดลบ (ในกรณีที่ counter overflow)
        final int workerIndex = Math.abs(index);

        final Integer userRunningNumber = workListNative.get(workerIndex).userRunningNumber();
        final String userProfileId = workListNative.get(workerIndex).userProfileId();
        wt.setUserRunningNumber(userRunningNumber);
        wt.setUserProfileId(userProfileId);
        return String.format("Task '%s' assigned to Worker (Round Robin): [%s,%s] ", taskName, userRunningNumber , userProfileId);
    }

    // ----------------------------------------------------------------------
    // 2. จำลองการแจกงานแบบ Pool (Queue-based)
    // ----------------------------------------------------------------------
    /**
     * จำลองการเพิ่มงานเข้าสู่คิว (Pool) และดึงงานออกจากคิวเมื่อ Worker ว่าง
     *
     * @param taskName ชื่องานที่ต้องการแจก
     * @return สถานะการเพิ่ม/มอบหมายงาน
     */
    public String assignTaskPoolDefault(final String taskName) {
        // จำลอง Worker ว่าง: ถ้ามี Worker ว่างอยู่ (ขนาดคิวน้อยกว่าจำนวน Worker) ให้มอบหมายทันที
        if (taskPool.size() < workers.size()) {
            // มอบหมายให้ Worker คนแรกที่ "ว่าง" (ใช้ Round Robin เพื่อเลือก Worker คนถัดไป)
            final String assignedWorker = assignTaskRoundRobinDefault(taskName);
            return String.format("Task '%s' assigned instantly from Pool to: %s", taskName, assignedWorker);
        } else {
            // Worker ไม่ว่าง ให้เพิ่มงานเข้าคิว
            taskPool.offer(taskName);
            return String.format("Task '%s' added to Task Pool. Current queue size: %d", taskName, taskPool.size());
        }
    }

    public String assignTaskPool(final boolean workerDefault,final String taskName,ProcessDistributeWorkerResponse.WorkingTask wt) {
        if (workerDefault) {
            return assignTaskPoolDefault(taskName);
        }

        if (taskPool.size() < workListNative.size()) {
            final String assignedWorker = assignTaskRoundRobinForDataWorker(workerDefault,taskName,wt);
            return String.format("Task '%s' assigned instantly from Pool to: %s", taskName, assignedWorker);
        } else {
            taskPool.offer(taskName);
            return String.format("Task '%s' added to Task Pool. Current queue size: %d", taskName, taskPool.size());
        }
    }

    /**
     * จำลองการประมวลผลงานจาก Pool (โดย Worker)
     * @return งานที่ถูกนำออกจาก Pool
     */
    public String processTaskFromPool() {
        final String task = taskPool.poll();
        if (task != null) {
            return String.format("Processed Task: '%s' removed from pool.", task);
        }
        return "Task Pool is empty. No work to process.";
    }

    // ----------------------------------------------------------------------
    // 3. จำลองการแจกงานแบบ Specification (ตามเงื่อนไข)
    // ----------------------------------------------------------------------
    /**
     * แจกงานตามเงื่อนไข (Specification) โดยใช้เกณฑ์ที่กำหนด
     *
     * @param taskName ชื่องานที่ต้องการแจก
     * @param specification เกณฑ์หรือคุณสมบัติของงาน (เช่น "priority-high", "team-finance")
     * @return ชื่อ Worker ที่ได้รับมอบหมายตามเงื่อนไข
     */
    public String assignTaskBySpecification(final String taskName, final String specification) {

        final String lowerSpec = specification.toLowerCase();

        if (lowerSpec.contains("high")) {
            // เงื่อนไข: งาน Priority สูง ให้ Worker-A (ผู้เชี่ยวชาญ) จัดการ
            return String.format("Task '%s' (Spec: %s) assigned to Worker-A (High Priority Specialist).", taskName, specification);
        } else if (lowerSpec.contains("finance")) {
            // เงื่อนไข: งานที่เกี่ยวกับ Finance ให้ Worker-C จัดการ
            return String.format("Task '%s' (Spec: %s) assigned to Worker-C (Finance Team).", taskName, specification);
        } else {
            // เงื่อนไขอื่นๆ ให้ใช้วิธี Round Robin เป็น Default
            return assignTaskRoundRobinDefault(String.format("%s (Default)", taskName));
        }
    }


}
