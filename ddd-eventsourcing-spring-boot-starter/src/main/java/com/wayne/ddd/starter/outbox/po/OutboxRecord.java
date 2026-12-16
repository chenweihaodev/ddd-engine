package com.wayne.ddd.starter.outbox.po;

import com.baomidou.mybatisplus.annotation.*;
import com.wayne.ddd.core.outbox.OutboxStatus;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.time.LocalDateTime;

@Data
@FieldNameConstants
@TableName("outbox_messages")
public class OutboxRecord {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String aggregateType;

    private String aggregateId;

    private int version;

    private String eventId;

    private String eventType;

    private String eventData;

    private LocalDateTime occurredOn;

    @TableField("is_remote")
    private boolean remote;

    private OutboxStatus status;

    private int retryCount;

    private String lastError;

    private LocalDateTime scheduledAfter;

    private LocalDateTime processedAt;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;

}
