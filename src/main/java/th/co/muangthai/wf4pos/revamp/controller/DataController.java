package th.co.muangthai.wf4pos.revamp.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import th.co.muangthai.wf4pos.revamp.model.controller.ProcessDistributeWorkerRequest;
import th.co.muangthai.wf4pos.revamp.model.controller.ProcessDistributeWorkerResponse;
import th.co.muangthai.wf4pos.revamp.model.controller.WorkListRequest;
import th.co.muangthai.wf4pos.revamp.model.dto.MstDataConfigDto;
import th.co.muangthai.wf4pos.revamp.service.jpa.inf.*;
import th.co.muangthai.wf4pos.revamp.service.task.TaskDistributorService;
import th.co.muangthai.wf4pos.revamp.utils.StopwatchService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/data")
public final class DataController {

    private final TrnsWorkListRepository trnsWorkListRepository;
    private final ConfAssignRuleUserRepository confAssignRuleUserRepository;
    private final TaskDistributorService taskDistributorService;
    private final ViewAllTaskRepository viewAllTaskRepository;
    private final ViewAllTaskMenuRepository viewAllTaskMenuRepository;
    private final MstDataConfigRepository mstDataConfigRepository;

    public DataController(TrnsWorkListRepository trnsWorkListRepository, ConfAssignRuleUserRepository confAssignRuleUserRepository, TaskDistributorService taskDistributorService, ViewAllTaskRepository viewAllTaskRepository, ViewAllTaskMenuRepository viewAllTaskMenuRepository, MstDataConfigRepository mstDataConfigRepository) {
        this.trnsWorkListRepository = trnsWorkListRepository;
        this.confAssignRuleUserRepository = confAssignRuleUserRepository;
        this.taskDistributorService = taskDistributorService;
        this.viewAllTaskRepository = viewAllTaskRepository;
        this.viewAllTaskMenuRepository = viewAllTaskMenuRepository;
        this.mstDataConfigRepository = mstDataConfigRepository;
    }


    @GetMapping("/v1/get-work")
    public ResponseEntity<Object> getWork() {
        StopwatchService stws = new StopwatchService("getWork", "DataController");
        stws.logStart(new Object[]{});
        try{
            return ResponseEntity.ok(viewAllTaskMenuRepository.findAll());
        } catch (Exception e) {
            stws.logException(e);
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        } finally {
            stws.logEnd();
        }
    }

    @GetMapping("/v1/get-url-edas")
    public ResponseEntity<Object> getUrlEdas() {
        StopwatchService stws = new StopwatchService("getUrlEdas", "DataController");
        stws.logStart(new Object[]{});
        try{
            Optional<MstDataConfigDto> optMstDataConfig = mstDataConfigRepository.findMstDataConfigByDataId(BigDecimal.ONE);
            return ResponseEntity.ok(optMstDataConfig.isEmpty() ? "" : optMstDataConfig.get().dataValue());
        } catch (Exception e) {
            stws.logException(e);
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        } finally {
            stws.logEnd();
        }
    }

    @PostMapping("/v1/get-work-list")
    public ResponseEntity<Object> getWorkList(@RequestBody WorkListRequest req) {
        StopwatchService stws = new StopwatchService("getWorkList", "DataController");
        stws.logStart(new Object[]{});
        try{
            return ResponseEntity.ok(viewAllTaskRepository.findByViewNo(req.getViewNo()));
        } catch (Exception e) {
            stws.logException(e);
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        } finally {
            stws.logEnd();
        }
    }

    @PostMapping("/v1/get-work-list-by-task")
    public ResponseEntity<Object> getWorkListByTask() {
        StopwatchService stws = new StopwatchService("getWorkListByTask", "DataController");
        stws.logStart(new Object[]{});
        try{
            return ResponseEntity.ok(trnsWorkListRepository.findWorkListByTask());
        } catch (Exception e) {
            stws.logException(e);
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        } finally {
            stws.logEnd();
        }
    }

    @PostMapping("/v1/get-user-list")
    public ResponseEntity<Object> getUserWorkList() {
        StopwatchService stws = new StopwatchService("getUserWorkList", "DataController");
        stws.logStart(new Object[]{});
        try{
            return ResponseEntity.ok(confAssignRuleUserRepository.findUserWorkListNative());
        } catch (Exception e) {
            stws.logException(e);
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        } finally {
            stws.logEnd();
        }
    }

    @PostMapping("/v1/process-distribute-work")
    public ResponseEntity<Object> processDistributeWork(@RequestBody ProcessDistributeWorkerRequest request) {
        StopwatchService stws = new StopwatchService("processDistributeWork", "DataController");
        String uniqueProcess = "SampleTask_"+System.currentTimeMillis()+"-"+ UUID.randomUUID();
        stws.logStart(new Object[]{});
        try{
            ProcessDistributeWorkerResponse res = new ProcessDistributeWorkerResponse();
            res.setUniqueProcess(uniqueProcess);
            res.setUniqueTaskId(request.getUniqueTaskId());
            res.setWorkingTasksList(new ArrayList<>());
            res.setMessage("Success.");
            res.setWorkerType(request.getWorkerType() == 1 ? "RoundRobin" : "Pool");
            request.getWorkingTasksList().forEach(t -> {

                ProcessDistributeWorkerResponse.WorkingTask wt = new ProcessDistributeWorkerResponse.WorkingTask();
                if(request.getWorkerType() == 1){
                    taskDistributorService.assignTaskRoundRobinForDataWorker(request.isWorkerDefault(),uniqueProcess,wt);
                }else if(request.getWorkerType() == 2){
                    taskDistributorService.assignTaskPool(request.isWorkerDefault(),uniqueProcess,wt);
                }
                wt.setTaskNo(t.getTaskNo());
                wt.setPolicyNo(t.getPolicyNo());
                res.getWorkingTasksList().add(wt);
                stws.logInfo("Processing TaskNo: " + t.getTaskNo() + ", PolicyNo: " + t.getPolicyNo());
            });

            return ResponseEntity.ok(res);
        } catch (Exception e) {
            stws.logException(e);
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        } finally {
            stws.logEnd();
        }
    }
}
