package th.co.muangthai.wf4pos.revamp.controller;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import th.co.muangthai.wf4pos.revamp.model.dto.JobAssignListProjection;
import th.co.muangthai.wf4pos.revamp.model.form.AssignJobRequest;
import th.co.muangthai.wf4pos.revamp.model.form.AssignJobResponse;
import th.co.muangthai.wf4pos.revamp.service.AssignJobService;
import th.co.muangthai.wf4pos.revamp.service.jpa.inf.CheckJobAssignListRepository;
import th.co.muangthai.wf4pos.revamp.service.jpa.inf.TrnsWorkListRepository;

import java.util.List;

@RestController
@RequestMapping("/api/data/v1")
public class AssignJobController {

    private final AssignJobService assignJobService;

    public AssignJobController(AssignJobService assignJobService) {
        this.assignJobService = assignJobService;
    }

    @PostMapping("/assignJob")
    public ResponseEntity<Object> assignJob(@RequestBody AssignJobRequest request) {

        AssignJobResponse response = null;
        try{
            response = assignJobService.processAssignJob(request);

        }catch (Exception e){
           throw new RuntimeException(e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

}
