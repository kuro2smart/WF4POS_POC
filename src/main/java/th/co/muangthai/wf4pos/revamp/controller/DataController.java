package th.co.muangthai.wf4pos.revamp.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import th.co.muangthai.wf4pos.revamp.service.jpa.inf.TrnsWorkListRepository;

@RestController
@RequestMapping("/api/data/v1")
public final class DataController {

    private final TrnsWorkListRepository trnsWorkListRepository;

    public DataController(TrnsWorkListRepository trnsWorkListRepository) {
        this.trnsWorkListRepository = trnsWorkListRepository;
    }

    @GetMapping("/get-work-list")
    public ResponseEntity<Object> getWorkList() {
        return ResponseEntity.ok(trnsWorkListRepository.findWorkListDetailsProjection());
    }
}
