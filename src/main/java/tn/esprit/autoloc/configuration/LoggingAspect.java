package tn.esprit.autoloc.configuration;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class LoggingAspect {
    @Before("execution(public * tn.esprit.autoloc.service.*.*(..))")
    public void logMethodEntry(JoinPoint joinPoint) {
        log.info("Debut methode : " + joinPoint.getSignature().getName() + " : ");
    }
    @After("execution(public * tn.esprit.autoloc.service.*.*(..))")
    public void logMethodExit(JoinPoint joinPoint) {
        log.info("Fin methode : " + joinPoint.getSignature().getName() + " : ");
    }

    @AfterReturning("execution(public * tn.esprit.autoloc.service.*.*(..))")
    public void logMethodReturn(JoinPoint joinPoint) {
        log.info("Methode : " + joinPoint.getSignature().getName() + " a retourné avec succès.");
    }
}
