package com.ruoyi.job.service;

import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;

import com.xxl.job.core.log.XxlJobFileAppender;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class JobTestService {
    @XxlJob("demoJobHandler")
    public void execute() {
        log.info("若依执行XXL-JOB任务成功！");
        XxlJobHelper.handleSuccess("第一个HandJob");
        System.out.println("若依执行XXL-JOB任务成功！");

    }
}
