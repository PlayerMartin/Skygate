package cz.muni.fi.pa165.airportservice.application.messaging.aspect;

import jakarta.jms.Message;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class JmsCorrelationFilter {
    @Around("@annotation(org.springframework.jms.annotation.JmsListener)")
    public Object injectCorrelationId(ProceedingJoinPoint joinPoint) throws Throwable {
        Object[] args = joinPoint.getArgs();
        for (Object arg : args) {
            if (arg instanceof Message message) {
                String correlationId = message.getStringProperty("correlationId");
                if (correlationId != null)
                    MDC.put("correlationId", correlationId);
                break;
            }
        }
        try {
            return joinPoint.proceed();
        } finally {
            MDC.remove("correlationId");
        }
    }
}
