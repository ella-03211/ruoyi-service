package com.ruoyi.system.service;

import com.xxl.job.core.handler.annotation.XxlJob;
import org.springframework.stereotype.Component;

@Component
public class JobTest {
    @XxlJob("demoJobHandler")  // 名称必须与调度中心的任务配置一致
    public void execute() {
        System.out.println("任务执行成功！");
    }
}
