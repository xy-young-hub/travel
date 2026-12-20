package com.resterant.travel.AopLog.service;

import com.resterant.travel.utils.JwtUtils;
import com.resterant.travel.AopLog.entity.OperateLog;
import com.resterant.travel.AopLog.mapper.OperateLogMapper;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.Arrays;

//一次请求对应一个线程，所以可以直接把id存到当前线程里面
@Component
@Aspect
public class OperateLogservice {
    private static final Logger log = LoggerFactory.getLogger(OperateLogservice.class);

    private OperateLogMapper operateLogMapper;

    public OperateLogservice(OperateLogMapper operateLogMapper) {
        this.operateLogMapper = operateLogMapper;
    }

    @Around("execution(* com.resterant.travel.*.controller.*.*(..))")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        // 记录方法操作时间
        long start = System.currentTimeMillis();

        // 先执行业务方法。业务抛出的异常直接往外抛，不要被日志逻辑掩盖。
        Object proceed = joinPoint.proceed();

        // 日志记录失败不能影响接口返回，所以整段包在 try 里。
        try {
            OperateLog operateLog = new OperateLog();
            operateLog.setOperateTime(LocalDateTime.now());
            operateLog.setCostTime(System.currentTimeMillis() - start);
            operateLog.setClassName(joinPoint.getSignature().getDeclaringTypeName());
            operateLog.setMethodName(joinPoint.getSignature().getName());
            operateLog.setReturnValue(String.valueOf(proceed));
            operateLog.setMethodParams(Arrays.toString(joinPoint.getArgs()));

            // 解析 token 拿 userId（登录/注册等接口没有 token，必须允许为空）
            ServletRequestAttributes attributes =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes == null) {
                return proceed;
            }
            HttpServletRequest request = attributes.getRequest();
            String token = request.getHeader("Authorization");
            if (token == null || token.isBlank()) {
                // 未登录请求，没有操作人
                operateLog.setOperateEmpId(null);
            } else {
                try {
                    Claims claims = JwtUtils.parseToken(token);
                    operateLog.setOperateEmpId(claims.get("userId", Integer.class));
                } catch (Exception tokenEx) {
                    // token 非法/过期时也不要影响业务
                    log.warn("解析 token 失败，跳过操作人记录: {}", tokenEx.getMessage());
                    operateLog.setOperateEmpId(null);
                }
            }

            operateLogMapper.insert(operateLog);
        } catch (Exception logEx) {
            log.error("记录操作日志失败: {}", logEx.getMessage());
        }

        return proceed;
    }
}
