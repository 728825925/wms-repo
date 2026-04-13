package com.yueshu.core.auth.processor;

import com.yueshu.core.system.domain.entity.SysUserDO;
import org.springframework.core.annotation.AnnotationAwareOrderComparator;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AfterLoginEventChain {
    private final List<AfterLoginEvent> events;

    public AfterLoginEventChain(List<AfterLoginEvent> events) {
        this.events = events.stream()
                .sorted(AnnotationAwareOrderComparator.INSTANCE)
                .toList();
    }

    public void execute(SysUserDO user) {
        for (AfterLoginEvent event : events) {
            event.afterLogin(user);
        }
    }
}
