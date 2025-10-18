package com.syonai.common.utils;

import com.syonai.common.core.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 分布式任务工具类
 * 通过Feign客户端调用job模块接口
 *
 * @author syoNai
 * @since 2024-01-01
 */
public class JobUtils {
    
    private static JobFeignClient jobFeignClient;
    
    /**
     * 设置任务Feign客户端
     */
    public static void setJobFeignClient(JobFeignClient client) {
        JobUtils.jobFeignClient = client;
    }
    
    /**
     * 启动任务
     *
     * @param jobName 任务名称
     * @param jobGroup 任务组名
     * @return 操作结果
     */
    public static R<Void> startJob(String jobName, String jobGroup) {
        if (jobFeignClient == null) {
            return R.fail("任务服务未初始化");
        }
        return jobFeignClient.startJob(jobName, jobGroup);
    }
    
    /**
     * 停止任务
     *
     * @param jobName 任务名称
     * @param jobGroup 任务组名
     * @return 操作结果
     */
    public static R<Void> stopJob(String jobName, String jobGroup) {
        if (jobFeignClient == null) {
            return R.fail("任务服务未初始化");
        }
        return jobFeignClient.stopJob(jobName, jobGroup);
    }
    
    /**
     * 查询任务状态
     *
     * @param jobName 任务名称
     * @param jobGroup 任务组名
     * @return 任务状态
     */
    public static R<String> getJobStatus(String jobName, String jobGroup) {
        if (jobFeignClient == null) {
            return R.fail("任务服务未初始化");
        }
        return jobFeignClient.getJobStatus(jobName, jobGroup);
    }
    
    /**
     * 立即执行一次任务
     *
     * @param jobName 任务名称
     * @param jobGroup 任务组名
     * @param param 任务参数
     * @return 操作结果
     */
    public static R<Void> triggerJob(String jobName, String jobGroup, String param) {
        if (jobFeignClient == null) {
            return R.fail("任务服务未初始化");
        }
        return jobFeignClient.triggerJob(jobName, jobGroup, param);
    }
    
    /**
     * 任务执行日志记录
     *
     * @param jobName 任务名称
     * @param result 执行结果
     * @return 操作结果
     */
    public static R<Void> logJobExecution(String jobName, String result) {
        if (jobFeignClient == null) {
            return R.fail("任务服务未初始化");
        }
        return jobFeignClient.logJobExecution(jobName, result);
    }
    
    /**
     * 任务Feign客户端接口
     */
    @FeignClient(name = "syoNai-job", contextId = "jobFeignClient")
    public interface JobFeignClient {
        
        @PostMapping("/job/api/start")
        R<Void> startJob(@RequestParam("jobName") String jobName, 
                        @RequestParam("jobGroup") String jobGroup);
        
        @PostMapping("/job/api/stop")
        R<Void> stopJob(@RequestParam("jobName") String jobName, 
                       @RequestParam("jobGroup") String jobGroup);
        
        @GetMapping("/job/api/status")
        R<String> getJobStatus(@RequestParam("jobName") String jobName, 
                              @RequestParam("jobGroup") String jobGroup);
        
        @PostMapping("/job/api/trigger")
        R<Void> triggerJob(@RequestParam("jobName") String jobName, 
                          @RequestParam("jobGroup") String jobGroup,
                          @RequestParam(value = "param", required = false) String param);
        
        @PostMapping("/job/api/log")
        R<Void> logJobExecution(@RequestParam("jobName") String jobName, 
                               @RequestParam("result") String result);
    }
}