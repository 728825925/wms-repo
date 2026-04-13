package com.yueshu.core.auth.processor;

import com.yueshu.core.system.domain.entity.SysUserDO;
import org.springframework.core.annotation.AnnotationAwareOrderComparator;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class LoginPreProcessorChain {
    private final List<LoginPreProcessor> processors;

    public LoginPreProcessorChain(List<LoginPreProcessor> processors) {
        this.processors = processors.stream()
                .sorted(AnnotationAwareOrderComparator.INSTANCE)
                .toList();
    }

    public void execute(SysUserDO user) {
        for (LoginPreProcessor processor : processors) {
            processor.process(user);
        }
    }
}
