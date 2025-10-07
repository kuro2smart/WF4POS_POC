package th.co.muangthai.wf4pos.revamp.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import th.co.muangthai.wf4pos.revamp.model.dto.AssignUser;
import th.co.muangthai.wf4pos.revamp.model.dto.ConfAssignRuleUser;
import th.co.muangthai.wf4pos.revamp.model.dto.WorkListByTask;
import th.co.muangthai.wf4pos.revamp.model.entity.*;
import th.co.muangthai.wf4pos.revamp.model.form.AssignJobRequest;
import th.co.muangthai.wf4pos.revamp.model.form.AssignJobResponse;
import th.co.muangthai.wf4pos.revamp.service.jpa.LogJobAssignRepository;
import th.co.muangthai.wf4pos.revamp.service.jpa.TnsWorkJobRepository;
import th.co.muangthai.wf4pos.revamp.service.jpa.inf.*;
import th.co.muangthai.wf4pos.revamp.utils.StopwatchService;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

@Service
public class AssignJobService {

    private Logger logger = LogManager.getLogger(AssignJobService.class);

    private final CheckJobAssignListRepository checkJobAssignListRepository;
    private final LogJobAssignRepository logJobAssignRepository;
    private final TnsWorkJobRepository tnsWorkJobRepository;
    private final SchInfEndrLogFileDetailRepository schInfEndrLogFileDetailRepository;
    private final DocEdasRepository docEdasRepository;
    private final TrnsWorkListRepository trnsWorkListRepository;
    private final ConfAssignRuleUserRepository confAssignRuleUserRepository;
    private final AssignRoundRobinService assignRoundRobinService;

    public AssignJobService(CheckJobAssignListRepository checkJobAssignListRepository, LogJobAssignRepository logJobAssignRepository
            , TnsWorkJobRepository tnsWorkJobRepository
            , SchInfEndrLogFileDetailRepository schInfEndrLogFileDetailRepository
            , DocEdasRepository docEdasRepository, TrnsWorkListRepository trnsWorkListRepository
            , ConfAssignRuleUserRepository confAssignRuleUserRepository, AssignRoundRobinService assignRoundRobinService) {
        this.checkJobAssignListRepository = checkJobAssignListRepository;
        this.logJobAssignRepository = logJobAssignRepository;
        this.tnsWorkJobRepository = tnsWorkJobRepository;
        this.schInfEndrLogFileDetailRepository = schInfEndrLogFileDetailRepository;
        this.docEdasRepository = docEdasRepository;
        this.trnsWorkListRepository = trnsWorkListRepository;
        this.confAssignRuleUserRepository = confAssignRuleUserRepository;
        this.assignRoundRobinService = assignRoundRobinService;
    }

    public AssignJobResponse processAssignJob(AssignJobRequest request){

        StopwatchService stws = new StopwatchService("processAssignJob", "AssignJobService");
        stws.logStart(new Object[]{});
        AssignJobResponse response = new AssignJobResponse();

        try {
            String workJobNo = this.generateWorkJobNo();
            logger.info("Generated workJobNo: {}", workJobNo);

            response.setWorkJobNo(workJobNo);
            response.setJobType(request.getJobType());
            response.setJobChannel(request.getJobChannel());
            response.setMessage("Success.");

            //2.1 query ข้อมูลเพื่อตรวจสอบงานที่ต้องแจก
            List<CheckJobAssignEntity> checkJobAssignList  = checkJobAssignListRepository.findCheckJobAssign(request.getJobType());

            if(!checkJobAssignList.isEmpty()) {
                logger.info("listCheckJobAssign = {}", checkJobAssignList.size());

                //2.2 Save to log_job_assign
                List<LogJobAssignEntity> entities = checkJobAssignList.stream()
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
                List<LogJobAssignEntity> logJobAssignList = logJobAssignRepository.findAllByWorkJobNo(workJobNo);
                if (!logJobAssignList.isEmpty()) {
                    logger.info("listLogJobAssign = {}", logJobAssignList.size());
                    for (LogJobAssignEntity jobAssign : logJobAssignList) {
                        //3.1.1 save ข้อมูลลง trns_work_job
                        TrnsWorkJobEntity trnsWorkJob = new TrnsWorkJobEntity();
                        trnsWorkJob.setWorkJobNo(workJobNo);
                        trnsWorkJob.setAssignRuleId(String.valueOf(jobAssign.getRuleId()));
                        trnsWorkJob.setRuleJobId(jobAssign.getRuleJobId());
                        trnsWorkJob.setWorkDate(Instant.now());
                        tnsWorkJobRepository.save(trnsWorkJob);


                        // (3.1.2.1) query ข้อมูล งานที่ต้องแจก
                        List<SchInfEndrLogFileDetailEntity> infEndrLogFileDetailList = schInfEndrLogFileDetailRepository.schInfEndrLogFileDetailList(jobAssign.getTeam(), jobAssign.getJobTypeId());
                        if (!infEndrLogFileDetailList.isEmpty()) {
                            logger.info("listInfEndrLogFileDetail = {}", infEndrLogFileDetailList.size());

                            int count = 0;
                            for (SchInfEndrLogFileDetailEntity infDetail : infEndrLogFileDetailList) {
                                count++;
                                this.saveDataTrnsWorkList(trnsWorkJob.getWorkJobId(), count, infDetail);

                            }
                        }

                        //(3.1.2.3) process เตรียมข้อมูลก่อนแจกงาน
                        List<AssignUser> listAssignUser = new ArrayList<>();
                        //(1) query ข้อมูล งานที่ต้องแจก ---> Query:AssignGroupData
                        List<WorkListByTask> listAssignGroupData = trnsWorkListRepository.findWorkListByWorkJobId(trnsWorkJob.getWorkJobId());
                        if (!listAssignGroupData.isEmpty()) {
                            logger.info("listAssignGroupData = {}", listAssignGroupData.size());
                        }
                        //(2) query ข้อมูล user ที่ต้องแจกงาน
                        //--->Query: LastCheckpoing -->หา คนที่ถูกแจกงานล่าสุด ใช้ค่า rule_user_id
                        List<ConfAssignRuleUser> listConfAssignRuleUser = confAssignRuleUserRepository.findConfAssignRuleUser(jobAssign.getRuleId());
                        if (!listConfAssignRuleUser.isEmpty()) {
                            logger.info("listConfAssignRuleUser = {}", listConfAssignRuleUser.size());
                            //--->Query: AssignUser --->หา กลุ่ม user ที่ต้องแจกงาน
                            listAssignUser = confAssignRuleUserRepository.findAssignUserByRuleId(jobAssign.getRuleId(), jobAssign.getJobTypeId(), listConfAssignRuleUser.get(0).ruleUserId());
                            if (!listAssignUser.isEmpty()) {
                                logger.info("listAssignUser = {}", listAssignUser.size());
                            }
                        }

                        //(3.1.2.4) process แจกงาน ใช้ข้อมูลงาน จาก Query:AssignGroupData ไล่ทีละรายการ โดยหยิบ user คนแรกที่จัดเรียงแล้วจาก Query: AssignUser ตาม user_runno
                        //3.1.2 ถ้าเป็นการแจกงานแบบ round robin
                        String uniqueProcess = "ProcessTask_"+System.currentTimeMillis()+"-"+ UUID.randomUUID();
                        if (jobAssign.getAssignTypeId().intValue() == 1 || jobAssign.getAssignTypeId().intValue() == 3) {

                            Map<AssignUser, List<WorkListByTask>> result  = assignRoundRobinService.assignTaskRoundRobin(uniqueProcess,listAssignGroupData,listAssignUser);
                            // แสดงผลการแจกงาน
                            result.forEach((worker, assignedTasks) -> {
                                logger.info(" {} policyNo : " ,worker.userId());
                                assignedTasks.forEach(task ->  logger.info("  {} -  {}" ,task.taskNo(), task.policyNo()));
                            });


                            result.forEach((worker, tasks) ->
                                    tasks.forEach(task -> {

                                        int updTrnsWorkList  = trnsWorkListRepository.updateTrnsWorkListByTaskNo(worker.userId(), task.taskNo());
                                        if(updTrnsWorkList > 0)
                                            logger.info("Updated Assigned task {} to worker {} successfully.", task.taskNo(), worker.userId());

                                        int updConfRuleUser = confAssignRuleUserRepository.updateConfAssignRuleUserByRuleUserId(worker.ruleUserId());
                                        if(updConfRuleUser > 0)
                                            logger.info("Updated last checkpoint for ruleUserId {} successfully.", worker.ruleUserId());

                                    })
                            );

                        }
                        //3.1.3 ถ้าเป็นการแจกงานแบบ pool
                        else if (jobAssign.getAssignTypeId().intValue() == 2) {
//                            taskDistributorService.assignTaskPool(request.isWorkerDefault(), uniqueProcess, wt);
                        }





                    }//end for jobAssign
                }
            }




        } catch (Exception e) {
            stws.logException(e);
            logger.error("Error in processAssignJob: {}", e.getMessage());
        }finally {
            stws.logEnd();
        }

        return response;
    }


    private void saveDataTrnsWorkList(BigDecimal workJobId, int count, SchInfEndrLogFileDetailEntity infDetail){

        try{
            LocalDateTime edasDocDate = null;
            String edasDocStatus = null;
            DocEdasEntity dataDocEdas = docEdasRepository.findByPolicyNo(infDetail.getPolicyNo());
            if (dataDocEdas != null) {
                edasDocDate = dataDocEdas.getUpdDate();
                edasDocStatus = dataDocEdas.getDocStatus();
            }
            //(3.1.2.2) save ข้อมูลที่ได้ลง trns_work_list
            TrnsWorkListEntity trnsWorkList = new TrnsWorkListEntity();
            trnsWorkList.setWorkJobId(workJobId);
            trnsWorkList.setTaskNo(this.generateDate("yyMMdd")+"_"+infDetail.getClientNo());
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
            trnsWorkListRepository.save(trnsWorkList);
            logger.info("Saved TrnsWorkList Successfully.");


        }catch (Exception e){
            logger.error("Error in saveDataTrnsWorkList: {}", e.getMessage());
        }

    }



    public String generateWorkJobNo() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyMMddHHmmss");
        return LocalDateTime.now().format(formatter);
    }

    public String generateDate(String pattern) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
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









}
