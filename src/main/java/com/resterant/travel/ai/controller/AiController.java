package com.resterant.travel.ai.controller;

import com.resterant.travel.ai.Dto.AgentRequest;
import com.resterant.travel.ai.Dto.AgentResponse;
import com.resterant.travel.ai.Dto.ChatHistoryDto;
import com.resterant.travel.ai.Dto.ThreadSummaryDto;
import com.resterant.travel.ai.service.AiService;
import com.resterant.travel.anno.LogOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.*;

import com.resterant.travel.commen.response.Result;  // ✅ 你的响应类

import java.util.List;
//@Scope("prototype")//表明bean是多例的，即每次使用都要创建一个，作用域很小，
// 如果是单例则1个项目只有一个，作用域很大,项目启动时就开始创建
//ioc容器是专门用于管理bean的
@RestController
@RequestMapping("/ai")
public class  AiController
{
   //bean默认都是单例的，如一个controller，一个Service
private AiService aiService;
public AiController (AiService aiService)
{
    this.aiService=aiService;

}

@PostMapping("/add")
    public Result<AgentResponse> addAi(@RequestBody AgentRequest agentRequest)
    {
        AgentResponse agentResponse = aiService.agent(agentRequest);
        return Result.success(agentResponse);
    }

    /**
     * 我的历史会话列表
     * GET /ai/threads
     */
    @GetMapping("/threads")
    public Result<List<ThreadSummaryDto>> myThreads()
    {
        return Result.success(aiService.listMyThreads());
    }

    /**
     * 某个会话的历史对话
     * GET /ai/threads/{threadId}/history
     */
    @GetMapping("/threads/{threadId}/history")
    public Result<ChatHistoryDto> history(@PathVariable String threadId)
    {
        return Result.success(aiService.getHistory(threadId));
    }



}
/*Service 在启动时创建的那个对象，和 Controller 里注入后使用的，是同一个实例。*/