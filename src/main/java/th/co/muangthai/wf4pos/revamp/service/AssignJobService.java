package th.co.muangthai.wf4pos.revamp.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import th.co.muangthai.wf4pos.revamp.model.dto.InfEndrLogFileDetailListProjection;
import th.co.muangthai.wf4pos.revamp.model.entity.*;
import th.co.muangthai.wf4pos.revamp.model.form.AssignJobRequest;
import th.co.muangthai.wf4pos.revamp.model.form.AssignJobResponse;
import th.co.muangthai.wf4pos.revamp.service.jpa.LogJobAssignRepository;
import th.co.muangthai.wf4pos.revamp.service.jpa.TnsWorkJobListRepository;
import th.co.muangthai.wf4pos.revamp.service.jpa.TnsWorkJobRepository;
import th.co.muangthai.wf4pos.revamp.service.jpa.inf.CheckJobAssignListRepository;
import th.co.muangthai.wf4pos.revamp.service.jpa.inf.DocEdasRepository;
import th.co.muangthai.wf4pos.revamp.service.jpa.inf.SchInfEndrLogFileDetailRepository;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

@Service
public class AssignJobService {

    private Logger logger = LogManager.getLogger(AssignJobService.class);

    private final CheckJobAssignListRepository checkJobAssignListRepository;
    private final LogJobAssignRepository logJobAssignRepository;
    private final TnsWorkJobRepository tnsWorkJobRepository;
    private final TnsWorkJobListRepository tnsWorkJobListRepository;
    private final SchInfEndrLogFileDetailRepository schInfEndrLogFileDetailRepository;
    private final DocEdasRepository docEdasRepository;

    public AssignJobService(CheckJobAssignListRepository checkJobAssignListRepository, LogJobAssignRepository logJobAssignRepository
            , TnsWorkJobRepository tnsWorkJobRepository , TnsWorkJobListRepository tnsWorkJobListRepository
            , SchInfEndrLogFileDetailRepository schInfEndrLogFileDetailRepository
            , DocEdasRepository docEdasRepository) {
        this.checkJobAssignListRepository = checkJobAssignListRepository;
        this.logJobAssignRepository = logJobAssignRepository;
        this.tnsWorkJobRepository = tnsWorkJobRepository;
        this.tnsWorkJobListRepository = tnsWorkJobListRepository;
        this.schInfEndrLogFileDetailRepository = schInfEndrLogFileDetailRepository;
        this.docEdasRepository = docEdasRepository;
    }

    public AssignJobResponse processAssignJob(AssignJobRequest request){

        AssignJobResponse response = new AssignJobResponse();

        try {
            String workJobNo = this.generateWorkJobNo();

            response.setWorkJobNo(workJobNo);
            response.setJobType(request.getJobType());
            response.setJobChannel(request.getJobChannel());


            List<CheckJobAssignEntity> checkJoblist  = checkJobAssignListRepository.findCheckJobAssign(request.getJobType());

            if(checkJoblist.isEmpty()) {
                logger.error("No assignment rule found for job type: {}" ,request.getJobType());
            }else{
                logger.info("listCheckJobAssign = {}" ,checkJoblist.size());

                //2.2 Save to log_job_assign
                List<LogJobAssignEntity> entities = checkJoblist.stream()
                        .map(job -> {
                            LogJobAssignEntity e = new LogJobAssignEntity();
                            e.setWorkJobNo(workJobNo);
                            e.setJobSeq(job.getJobSeq());
                            e.setAssignTypeId(job.getAssignTypeId());
                            e.setJobTypeId(job.getJobTypeId());
                            e.setTeam(job.getTeam());
                            e.setRuleId(job.getRuleId());
                            e.setRuleJobId(job.getRuleJobId());
                            e.setJobChannel(request.getJobChannel());
                            return e;
                        })
                        .toList();
                logJobAssignRepository.saveAll(entities);

                // 3.หยิบข้อมูลจาก log ที่ save เพื่อเข้าเงื่อนไขการแจกงาน
                List<LogJobAssignEntity>  logJobAssignList = logJobAssignRepository.findAllByWorkJobNo(workJobNo);
                if(logJobAssignList.isEmpty()){
                    logger.error("No log job assign found for work job no: {}" ,workJobNo);
                }else {
                    logger.info("listLogJobAssign = {}" ,logJobAssignList.size());
                    for(LogJobAssignEntity jobAssign : logJobAssignList){
                        //3.1.1 save ข้อมูลลง trns_work_job
                        TrnsWorkJobEntity trnsWorkJob = new TrnsWorkJobEntity();
                        trnsWorkJob.setWorkJobNo(workJobNo);
                        trnsWorkJob.setAssignRuleId(String.valueOf(jobAssign.getRuleId()));
                        trnsWorkJob.setRuleJobId(jobAssign.getRuleJobId());
                        trnsWorkJob.setWorkDate(Instant.now());
                        tnsWorkJobRepository.save(trnsWorkJob);


                        // (3.1.2.1) query ข้อมูล งานที่ต้องแจก
                        List<SchInfEndrLogFileDetailEntity> listInfEndrLogFileDetail = schInfEndrLogFileDetailRepository.schInfEndrLogFileDetailList(jobAssign.getTeam(),jobAssign.getJobTypeId());
                        if(listInfEndrLogFileDetail.isEmpty()){
                            logger.error("No endorsement log file detail found for team: {}" , jobAssign.getTeam());
                        }else{

                            int count = 0;
                            for(SchInfEndrLogFileDetailEntity infDetail : listInfEndrLogFileDetail){
                                count++;

                                LocalDateTime edasDocDate = null;
                                String edasDocStatus = null;
                                DocEdasEntity dataDocEdas = docEdasRepository.findByPolicyNo(infDetail.getPolicyNo());
                                if(dataDocEdas == null){
                                    logger.error("No DocEDAS found for policy no:  {}" , infDetail.getPolicyNo());
                                }else{
                                    edasDocDate = dataDocEdas.getUpdDate();
                                    edasDocStatus = dataDocEdas.getDocStatus();
                                }

                                //(3.1.2.2) save ข้อมูลที่ได้ลง trns_work_list
                                TrnsWorkListEntity trnsWorkList = new TrnsWorkListEntity();
                                trnsWorkList.setWorkJobId(trnsWorkJob.getWorkJobId());
                                trnsWorkList.setTaskNo(String.valueOf(jobAssign.getRuleId()));
                                trnsWorkList.setRefTaskNo(String.format("%04d", count));
                                trnsWorkList.setPolicyNo(infDetail.getPolicyNo());
                                trnsWorkList.setEndrCode(infDetail.getEndrCode());
                                trnsWorkList.setEndrEffectiveDate(this.parseToLocalDateTime(infDetail.getEffDate()));
                                trnsWorkList.setEndrCreateDate(this.parseToLocalDateTime(infDetail.getPdfDate()));
                                trnsWorkList.setTeam(infDetail.getTeam());
                                trnsWorkList.setJobAssignDate(null);
                                trnsWorkList.setEdasDocDate(edasDocDate);
                                trnsWorkList.setEdasDocStatus(edasDocStatus);
                                trnsWorkList.setJobStatus("L");
                                trnsWorkList.setWorkStatus(null);
                                trnsWorkList.setAssigneeId(null);
                                trnsWorkList.setAcquirerId(null);
                                trnsWorkList.setPriority(null);
                                trnsWorkList.setEndrLogDetailId(null);
                                trnsWorkList.setEndrLogFileName(null);
                                trnsWorkList.setEndrCreateBy(null);
                                tnsWorkJobListRepository.save(trnsWorkList);

                            }
                        }

                        //(3.1.2.3) process เตรียมข้อมูลก่อนแจกงาน
                        //(1) query ข้อมูล งานที่ต้องแจก ---> Query:LastCheckpoing


                        //(2) query ข้อมูล user ที่ต้องแจกงาน --->Query: AssignUser



                        //3.1.2 ถ้าเป็นการแจกงานแบบ round robin
                        if(jobAssign.getAssignTypeId().intValue() == 1 || jobAssign.getAssignTypeId().intValue() == 3) {


                        }
                        //3.1.3 ถ้าเป็นการแจกงานแบบ pool
                        else if( jobAssign.getAssignTypeId().intValue() == 2) {

                        }

                    }//end for


                }
            }




        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }

        return response;
    }




    public String generateWorkJobNo() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyMMddHHmmss");
        return LocalDateTime.now().format(formatter);
    }


    /**
     * แปลง String รูปแบบ yyyymmdd เป็น LocalDateTime
     *
     * @param dateStr วันที่ในรูปแบบ yyyymmdd เช่น "20251006"
     * @return LocalDateTime เวลา 00:00:00 ของวันนั้น
     * @throws IllegalArgumentException ถ้า format ไม่ถูกต้อง
     */
    public LocalDateTime parseToLocalDateTime(String dateStr) {
        try {
            if(dateStr.isEmpty()){
                return null;
            }
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
            LocalDate date = LocalDate.parse(dateStr, formatter);
            return date.atStartOfDay(); // 00:00:00
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date format, expected yyyyMMdd but got: " + dateStr);
        }
    }



    private void assignedForRoundRobin(BigDecimal ruleJobId, String team) {



    }






}
