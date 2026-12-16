package com.wayne.ddd.starter.snapshot.po;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.time.LocalDateTime;

@Data
@FieldNameConstants
@TableName("snapshot_records")
public class SnapshotRecord {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String aggregateType;

    private String aggregateId;

    private int version;

    private String snapshotData;

    private LocalDateTime occurredOn;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
