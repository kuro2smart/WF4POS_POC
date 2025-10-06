package th.co.muangthai.wf4pos.revamp.model.controller;

import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ProcessDistributeWorkerRequest {
    private String uniqueTaskId;
    private boolean workerDefault;
    private int workerType; // 1=Round Robin, 2=Pool
    private List<WorkingTask> workingTasksList;

    @Getter
    @Setter
    public static class WorkingTask {
        private String taskNo;
        private String policyNo;
    }
}
