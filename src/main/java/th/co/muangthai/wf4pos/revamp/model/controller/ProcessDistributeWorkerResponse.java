package th.co.muangthai.wf4pos.revamp.model.controller;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter @Setter
public class ProcessDistributeWorkerResponse {
    private String uniqueProcess;
    private String uniqueTaskId;
    private String message;
    private String workerType;
    private List<WorkingTask> workingTasksList;

    @Getter
    @Setter
    public static class WorkingTask {
        private String taskNo;
        private String policyNo;
        private Integer userRunningNumber;
        private String userProfileId;
    }
}
