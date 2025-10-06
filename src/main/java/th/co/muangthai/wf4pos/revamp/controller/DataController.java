package th.co.muangthai.wf4pos.revamp.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import th.co.muangthai.wf4pos.revamp.service.jpa.inf.TrnsWorkListRepository;
import th.co.muangthai.wf4pos.revamp.service.utils.StopwatchService;

@CrossOrigin(origins = "http://localhost:3000", maxAge = 3600)
@RestController
@RequestMapping("/api/data/v1")
public final class DataController {

    private final TrnsWorkListRepository trnsWorkListRepository;

    public DataController(TrnsWorkListRepository trnsWorkListRepository) {
        this.trnsWorkListRepository = trnsWorkListRepository;
    }


    @GetMapping("/get-work-list")
    public ResponseEntity<Object> getWorkList() {
        StopwatchService stws = new StopwatchService("getWorkList", "DATA-CTRL");
        stws.logStart(new Object[]{});
        try{
            return ResponseEntity.ok(trnsWorkListRepository.findWorkListDetailsProjection());
        } catch (Exception e) {
            stws.logException(e);
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        } finally {
            stws.logEnd();
        }
    }
}
