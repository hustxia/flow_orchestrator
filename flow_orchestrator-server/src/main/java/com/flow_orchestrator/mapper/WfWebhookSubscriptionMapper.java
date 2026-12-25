package com.flow_orchestrator.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.flow_orchestrator.entity.WfWebhookSubscription;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface WfWebhookSubscriptionMapper extends BaseMapper<WfWebhookSubscription> {
}
