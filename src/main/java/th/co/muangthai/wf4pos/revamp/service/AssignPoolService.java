package th.co.muangthai.wf4pos.revamp.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.scheduling.config.Task;
import org.springframework.stereotype.Service;
import th.co.muangthai.wf4pos.revamp.model.dto.AssignUserList;
import th.co.muangthai.wf4pos.revamp.model.dto.WorkListByTask;
import th.co.muangthai.wf4pos.revamp.model.entity.LogJobAssignEntity;
import th.co.muangthai.wf4pos.revamp.service.jpa.inf.ConfAssignRuleUserRepository;

import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;

@Service
public final class AssignPoolService {

    private Logger logger = LogManager.getLogger(AssignPoolService.class);

    List<AssignUserList> assignUserList;

    // สำหรับ Pool: ใช้ Queue เพื่อจำลองการรอคิว
    private final Queue<String> taskPoolQ = new ConcurrentLinkedQueue<>();
    private final ConfAssignRuleUserRepository confAssignRuleUserRepository;

    public AssignPoolService(ConfAssignRuleUserRepository confAssignRuleUserRepository){
        this.confAssignRuleUserRepository = confAssignRuleUserRepository;
    }



    /**
     * แจกงานแบบ Pool โดยแจกทุกงานให้ทุก worker
     *
     * @param tasks          รายการงานที่ต้องการแจก
     * @param assignUserList รายการผู้ใช้ที่ต้องการแจกงาน
     * @return แผนที่ของผู้ใช้และรายการงานที่ได้รับมอบหมาย
     */
    public Map<String, List<WorkListByTask>> assignTask(List<WorkListByTask> tasks, List<AssignUserList> assignUserList) {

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
     * แจกงานแบบ Pool โดยแจกทุกงานให้ทุก worker
     *
     * @param jobAssign รายละเอียดการแจกงาน
     * @param tasks          รายการงานที่ต้องการแจก
     * @return แผนที่ของผู้ใช้และรายการงานที่ได้รับมอบหมาย
     */
    public Map<String, List<WorkListByTask>> assignTaskPoolNoConcurrent(LogJobAssignEntity jobAssign, List<WorkListByTask> tasks) {

        Map<String, List<WorkListByTask>> assignment = new LinkedHashMap<>();

        try {

            //หา กลุ่ม user ที่ต้องแจกงาน
            assignUserList = confAssignRuleUserRepository.findAssignUserListByRuleId(jobAssign.getRuleId(), jobAssign.getJobTypeId());
            logger.info("AssignUserList = {}", assignUserList.size());

            if (tasks.isEmpty() || assignUserList.isEmpty()) {
                throw new IllegalArgumentException("Task list or worker list is empty");
            }

            // ✅ แจกทุกงานให้ทุก worker
            for (AssignUserList user : assignUserList) {
                String userId = user.userid(); // <- สมมุติว่า record มี method ชื่อ userid()
                assignment.put(userId, new ArrayList<>(tasks));

                tasks.forEach(task ->
                        logger.info("Assigned Pool task [{}] to [{}]", task.taskNo(), userId)
                );
            }


        }catch (Exception e) {
            logger.error("Error in assignTask: {}", e.getMessage());
        }
        return assignment;
    }


    /**
     * จำลองการประมวลผลงานจาก Pool (โดย Worker)
     * @return งานที่ถูกนำออกจาก Pool
     */
    public String processTaskFromPool() {
        final String task = taskPoolQ.poll();
        if (task != null) {
            return String.format("Processed Task: '%s' removed from pool.", task);
        }
        return "Task Pool is empty. No work to process.";
    }

    /**
     * แจกงานแบบ Pool โดยให้ worker ดึงงานไปทำเอง
     *
     * @param jobAssign รายละเอียดการแจกงาน
     * @param tasks          รายการงานที่ต้องการแจก
     * @return แผนที่ของผู้ใช้และรายการงานที่ได้รับมอบหมาย
     */
    public Map<String, List<WorkListByTask>> assignTaskPool(LogJobAssignEntity jobAssign, List<WorkListByTask> tasks) {

        Map<String, List<WorkListByTask>> assignment = new LinkedHashMap<>();

        try {

            //หา กลุ่ม user ที่ต้องแจกงาน
            assignUserList = confAssignRuleUserRepository.findAssignUserListByRuleId(jobAssign.getRuleId(), jobAssign.getJobTypeId());
            logger.info("AssignUserList = {}", assignUserList.size());

            if (tasks.isEmpty() || assignUserList.isEmpty()) {
                throw new IllegalArgumentException("Task list or worker list is empty");
            }

            //Create pool ของงานทั้งหมด
            ConcurrentLinkedQueue<WorkListByTask> taskPool = new ConcurrentLinkedQueue<>(tasks);

            //Create Map เก็บว่าแต่ละ user ได้งานอะไรบ้าง
            for (AssignUserList user : assignUserList) {
                assignment.put(user.userid(), new ArrayList<>());
            }

            //แจกงานโดยให้แต่ละ worker ดึงไปทำเอง
            while (!taskPool.isEmpty()) {
                for (AssignUserList user : assignUserList) {
                    WorkListByTask task = taskPool.poll(); // ดึงงานออกจากคิว
                    if (task == null) break; // หมดแล้วก็จบ

                    assignment.get(user.userid()).add(task);
                    logger.info("Assigned Pool task [{}] to [{}]", task.taskNo(), user.userid());
                }
            }

        }catch (Exception e) {
            logger.error("Error in assignTaskPool: {}", e.getMessage());
        }
        return assignment;
    }



}
