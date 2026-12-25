package com.flow_orchestrator.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.flow_orchestrator.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/** 流程分类 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("wf_process_category")
public class WfProcessCategory extends BaseEntity {
    /** 上级分类ID */
    @TableField("parent_id")
    private Long parentId;
    /** 分类编码 */
    @TableField("category_code")
    private String categoryCode;
    /** 分类名称 */
    @TableField("category_name")
    private String categoryName;
    /** 排序号 */
    @TableField("sort_no")
    private Integer sortNo;
    /** 是否末级 0否 1是 */
    @TableField("is_leaf")
    private Integer isLeaf;
}
