package th.co.muangthai.wf4pos.revamp.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import th.co.muangthai.wf4pos.revamp.model.dto.AssignUserList;
import th.co.muangthai.wf4pos.revamp.model.dto.WorkListByTask;

import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;

@Service
public final class AssignPoolService {

    private Logger logger = LogManager.getLogger(AssignPoolService.class);

    List<AssignUserList> listAssignUserList;

    // สำหรับ Pool: ใช้ Queue เพื่อจำลองการรอคิว
    private final Queue<String> taskPool = new ConcurrentLinkedQueue<>();



    /**
     * แจกงานแบบ Pool โดยแจกทุกงานให้ทุก worker
     *
     * @param tasks          รายการงานที่ต้องการแจก
     * @param assignUserList รายการผู้ใช้ที่ต้องการแจกงาน
     * @return แผนที่ของผู้ใช้และรายการงานที่ได้รับมอบหมาย
     */
    public Map<String, List<WorkListByTask>> assignTaskPool(List<WorkListByTask> tasks, List<AssignUserList> assignUserList) {

        if (tasks.isEmpty() || assignUserList.isEmpty()) {
            throw new IllegalArgumentException("Task list or worker list is empty");
        }

        Map<String, List<WorkListByTask>> assignment = new LinkedHashMap<>();

        // ✅ แจกทุกงานให้ทุก worker
        for (AssignUserList user : assignUserList) {
            String userId = user.userid(); // <- สมมุติว่า record มี method ชื่อ userid()
            assignment.put(userId, new ArrayList<>(tasks));

            tasks.forEach(task ->
                    logger.info("Assigned Pool task [{}] to [{}]", task.taskNo(), userId)
            );
        }

        return assignment;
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



}
