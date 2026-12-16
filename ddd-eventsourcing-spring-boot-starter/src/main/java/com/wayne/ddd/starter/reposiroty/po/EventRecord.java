package com.wayne.ddd.starter.reposiroty.po;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.time.LocalDateTime;

@Data
@FieldNameConstants
@TableName("event_records")
public class EventRecord {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String aggregateType;

    private String aggregateId;

    private int version;

    private String eventId;

    private String eventType;

    private String eventData;

    private LocalDateTime occurredOn;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
