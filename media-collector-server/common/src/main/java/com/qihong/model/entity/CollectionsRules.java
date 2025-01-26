package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.qihong.model.vo.RuleConditionVO;
import com.qihong.utils.JsonUtils;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 集合规则
 *
 * @TableName collections_rules
 */
@TableName(value = "collections_rules")
@Data
public class CollectionsRules implements Serializable {
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 类型  1 规则组  2 规则
     */
    private Integer type;

    /**
     * 集合id
     */
    private Integer collectionId;

    /**
     * 父规则id
     */
    private Long parentId;

    /**
     * 库id
     */
    private Integer libraryId;

    /**
     * 逻辑操作符 AND/OR
     */
    private String operator;

    /**
     * 规则条件
     */
    @TableField("`condition`")
    private String condition;


    public RuleConditionVO getConditionVO() {
        if (StringUtils.isEmpty(this.condition)) {
            return null;
        }
        return JsonUtils.parse(this.condition, RuleConditionVO.class);
    }

    /**
     *
     */
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    /**
     *
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;


    @TableField(exist = false)
    private List<CollectionsRules> child = new ArrayList<>();

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
