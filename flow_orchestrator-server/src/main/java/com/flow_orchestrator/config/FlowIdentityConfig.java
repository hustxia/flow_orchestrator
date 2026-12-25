package com.flow_orchestrator.config;

import org.activiti.api.runtime.shared.identity.UserGroupManager;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Collections;
import java.util.List;

/** 宿主无 Spring Security 时兜底，避免 Activiti 8 身份自动配置强依赖 UserDetailsService。 */
@Configuration
public class FlowIdentityConfig {

    @Bean
    @ConditionalOnMissingBean(UserGroupManager.class)
    public UserGroupManager defaultUserGroupManager() {
        return new UserGroupManager() {
            @Override public List<String> getUserGroups(String userId) { return Collections.emptyList(); }
            @Override public List<String> getUserRoles(String userId) { return Collections.emptyList(); }
            @Override public List<String> getGroups() { return Collections.emptyList(); }
            @Override public List<String> getUsers() { return Collections.emptyList(); }
        };
    }
}
