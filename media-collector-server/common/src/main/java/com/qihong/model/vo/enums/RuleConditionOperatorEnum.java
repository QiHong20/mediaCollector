package com.qihong.model.vo.enums;

import com.qihong.model.vo.rule.FileSize;
import com.qihong.model.vo.rule.Resolution;
import com.qihong.utils.DateUtils;
import com.qihong.utils.FileUtils;
import com.qihong.utils.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.function.BiPredicate;
import java.util.stream.Collectors;


@Slf4j
public enum RuleConditionOperatorEnum {


    /**
     * 大于
     */
    GT("gt", "大于", new Class[]{Number.class, FileSize.class}, (a, b) -> {
        log.debug("gt: {}==={}", JsonUtils.toJson(a), JsonUtils.toJson(b));
        if (a instanceof Integer aa) {
            return aa > Integer.parseInt(b.toString());
        }
        if (a instanceof Float aa) {
            return aa > Float.parseFloat(b.toString());
        }
        if (a instanceof Double aa) {
            return aa > Double.parseDouble(b.toString());
        }
        if (a instanceof Long aa) {
            return aa > Long.parseLong(b.toString());
        }
        if (a instanceof String aa) {
            if (NumberUtils.isParsable(aa)) {
                return Double.parseDouble(aa) > Double.parseDouble(b.toString());
            }
        }

        if (a instanceof FileSize fileSize) {
            return fileSize.getFileSize() > FileUtils.prettyFileSizeToByteSize(b.toString());
        }

        throw new RuntimeException("未知的类型");
    }),
    /**
     * 小于
     */
    LT("lt", "小于", new Class[]{Number.class, Resolution.class, FileSize.class}, (a, b) -> {
        log.debug("lt: {}==={}", JsonUtils.toJson(a), JsonUtils.toJson(b));
        if (a instanceof Integer aa) {
            return aa < Integer.parseInt(b.toString());
        }
        if (a instanceof Float aa) {
            return aa < Float.parseFloat(b.toString());
        }
        if (a instanceof Double aa) {
            return aa < Double.parseDouble(b.toString());
        }
        if (a instanceof Long aa) {
            return aa < Long.parseLong(b.toString());
        }
        if (a instanceof String aa) {
            if (NumberUtils.isParsable(aa)) {
                return Double.parseDouble(aa) < Double.parseDouble(b.toString());
            }
        }
        if (a instanceof FileSize fileSize) {
            return fileSize.getFileSize() < FileUtils.prettyFileSizeToByteSize(b.toString());
        }
        throw new RuntimeException("未知的类型");
    }),
    /**
     * 大于等于
     */
    GTE("gte", "大于等于", new Class[]{Number.class, Resolution.class, FileSize.class}, (a, b) -> {
        log.debug("gte: {}==={}", JsonUtils.toJson(a), JsonUtils.toJson(b));
        if (a instanceof Integer aa) {
            return aa >= Integer.parseInt(b.toString());
        }
        if (a instanceof Float aa) {
            return aa >= Float.parseFloat(b.toString());
        }
        if (a instanceof Double aa) {
            return aa >= Double.parseDouble(b.toString());
        }
        if (a instanceof Long aa) {
            return aa >= Long.parseLong(b.toString());
        }
        if (a instanceof String aa) {
            if (NumberUtils.isParsable(aa)) {
                return Double.parseDouble(aa) >= Double.parseDouble(b.toString());
            }
        }
        if (a instanceof Resolution resolution) {
            return resolution.getResolution() >= Long.parseLong(b.toString());
        }
        if (a instanceof FileSize fileSize) {
            return fileSize.getFileSize() >= FileUtils.prettyFileSizeToByteSize(b.toString());
        }
        throw new RuntimeException("未知的类型");
    }),
    /**
     * 小于等于
     */
    LTE("lte", "小于等于", new Class[]{Number.class, Resolution.class, FileSize.class}, (a, b) -> {
        log.debug("lte: {}==={}", JsonUtils.toJson(a), JsonUtils.toJson(b));
        if (a instanceof Integer aa) {
            return aa <= Integer.parseInt(b.toString());
        }
        if (a instanceof Float aa) {
            return aa <= Float.parseFloat(b.toString());
        }
        if (a instanceof Double aa) {
            return aa <= Double.parseDouble(b.toString());
        }
        if (a instanceof Long aa) {
            return aa <= Long.parseLong(b.toString());
        }
        if (a instanceof String aa) {
            if (NumberUtils.isParsable(aa)) {
                return Double.parseDouble(aa) <= Double.parseDouble(b.toString());
            }
        }
        if (a instanceof Resolution resolution) {
            return resolution.getResolution() <= Long.parseLong(b.toString());
        }
        if (a instanceof FileSize fileSize) {
            return fileSize.getFileSize() <= FileUtils.prettyFileSizeToByteSize(b.toString());
        }
        throw new RuntimeException("未知的类型");
    }),
    /**
     * 包含
     */
    CONTAIN("contain", "包含", new Class[]{String.class, List.class}, (a, b) -> {
        log.debug("contain: {}==={}", JsonUtils.toJson(a), JsonUtils.toJson(b));
        if (a instanceof List<?> aa) {
            return aa.contains(b);
        }
        if (a instanceof String aa) {
            return StringUtils.containsIgnoreCase(aa, b.toString());
        }
        throw new RuntimeException("未知的类型");
    }),
    /**
     * 不包含
     */
    NOT_CONTAIN("not_contain", "不包含", new Class[]{String.class, List.class}, (a, b) -> {
        log.debug("not_contain: {}==={}", JsonUtils.toJson(a), JsonUtils.toJson(b));
        if (a instanceof List<?> aa) {
            return !aa.contains(b);
        }
        if (a instanceof String aa) {
            return !StringUtils.containsIgnoreCase(aa, b.toString());
        }
        throw new RuntimeException("未知的类型");
    }),
    /**
     * 开头是
     */
    START_WITH("start", "开头是...", new Class[]{String.class}, (a, b) -> {

        if (a instanceof String aa) {
            boolean b1 = StringUtils.startsWithIgnoreCase(aa, b.toString());
            if (b1) {
                log.debug("start: {}==={}", JsonUtils.toJson(a), JsonUtils.toJson(b));
            }
            return b1;
        }
        throw new RuntimeException("未知的类型");
    }),
    /**
     * 开头不是
     */
    START_NOT_WITH("not_start", "开头不是...", new Class[]{String.class}, (a, b) -> {

        if (a instanceof String aa) {
            boolean b1 = !StringUtils.startsWithIgnoreCase(aa, b.toString());
            if (b1) {
                log.debug("not_start: {}==={}", JsonUtils.toJson(a), JsonUtils.toJson(b));
            }
            return b1;
        }
        throw new RuntimeException("未知的类型");
    }),
    /**
     * 结尾是
     */
    END_WITH("end", "结尾是...", new Class[]{String.class}, (a, b) -> {
        log.debug("end: {}==={}", JsonUtils.toJson(a), JsonUtils.toJson(b));
        if (a instanceof String aa) {
            return StringUtils.endsWithIgnoreCase(aa, b.toString());
        }
        throw new RuntimeException("未知的类型");
    }),
    /**
     * 结尾不是
     */
    END_NOT_WITH("not_end", "结尾不是...", new Class[]{String.class}, (a, b) -> {
        log.debug("end: {}==={}", JsonUtils.toJson(a), JsonUtils.toJson(b));
        if (a instanceof String aa) {
            return !StringUtils.endsWithIgnoreCase(aa, b.toString());
        }
        throw new RuntimeException("未知的类型");
    }),
    /**
     * 相等
     */
    EQUAL("equal", "相等", new Class[]{String.class, Number.class, Boolean.class}, (a, b) -> {
        log.debug("equal: {}==={}", JsonUtils.toJson(a), JsonUtils.toJson(b));
        if (a == null) {
            return false;
        }
        if (a instanceof Boolean aa) {
            return aa && StringUtils.equals(b.toString(), "1");
        }
        return StringUtils.equalsIgnoreCase(a.toString(), b.toString());
    }),


    /**
     * 不相等
     */
    NOT_EQUAL("not_equal", "不相等", new Class[]{String.class, Number.class, Boolean.class}, (a, b) -> {
        log.debug("not_equal: {}==={}", JsonUtils.toJson(a), JsonUtils.toJson(b));
        if (a instanceof Boolean aa) {
            return !(aa && StringUtils.equals(b.toString(), "1"));
        }
        return !StringUtils.equalsIgnoreCase(a.toString(), b.toString());
    }),
    /**
     * 在...之间
     */
    BETWEEN("between", "在...之间", new Class[]{Number.class, Date.class}, (a, b) -> {
        log.debug("between: {}==={}", JsonUtils.toJson(a), JsonUtils.toJson(b));
        String[] split = StringUtils.split(b.toString(), "||||");
        if (a == null) {
            return false;
        }
        if (a instanceof String aStr) {
            Date aa = DateUtils.parse(DateUtils.format(DateUtils.parse(aStr), "yyyy-MM-dd") + " 10:00:00");
            //时间
            Date start = DateUtils.parse(DateUtils.format(DateUtils.parse(split[0]), "yyyy-MM-dd") + " 00:00:00");
            Date end = DateUtils.parse(DateUtils.format(DateUtils.parse(split[1]), "yyyy-MM-dd") + " 23:59:59");
            return aa.after(start) && aa.before(end);
        } else if (a instanceof Date aa) {
            //时间
            Date start = DateUtils.parse(DateUtils.format(DateUtils.parse(split[0]), "yyyy-MM-dd") + " 00:00:00");
            Date end = DateUtils.parse(DateUtils.format(DateUtils.parse(split[1]), "yyyy-MM-dd") + " 23:59:59");
            return aa.after(start) && aa.before(end);

        } else {
            if (NumberUtils.isParsable(a.toString())) {
                return Double.parseDouble(a.toString()) >= Double.parseDouble(split[0]) && Double.parseDouble(a.toString()) <= Double.parseDouble(split[1]);
            }
        }
        throw new RuntimeException("未知的类型");
    }),
    /**
     * 为空
     */
    IS_NULL("is_null", "为空", new Class[]{String.class, Date.class, List.class, Number.class}, (a, b) -> {
        log.debug("is_null: {}==={}", JsonUtils.toJson(a), JsonUtils.toJson(b));
        if (a == null) {
            return true;
        }

        if (a instanceof Collection aa) {
            return CollectionUtils.isEmpty(aa);
        }
        return false;
    }),

    /**
     * 不为空
     */
    NOT_NULL("not_null", "不为空", new Class[]{String.class, Date.class, List.class, Number.class}, (a, b) -> {
        log.debug("not_null: {}==={}", JsonUtils.toJson(a), JsonUtils.toJson(b));
        return a != null;
    });


    private final String operator;
    private final String operatorLabel;
    private final Class[] supportClass;
    public final BiPredicate<Object, Object> operatorFun;

    private static final Map<String, RuleConditionOperatorEnum> DICT = new HashMap<String, RuleConditionOperatorEnum>();

    static {

        for (RuleConditionOperatorEnum item : values()) {
            DICT.put(item.operator, item);
        }
    }

    RuleConditionOperatorEnum(String operator, String operatorLabel, Class[] supportClass, BiPredicate<Object, Object> operatorFun) {
        this.operator = operator;
        this.operatorLabel = operatorLabel;
        this.supportClass = supportClass;
        this.operatorFun = operatorFun;
    }

    public static RuleConditionOperatorEnum parse(String operator) {
        return DICT.get(operator);
    }


    public static List<RuleConditionOperatorEnum> typeOperators(Class clazz) {
        return Arrays.stream(values()).filter(v -> ArrayUtils.contains(v.supportClass, clazz)).collect(Collectors.toList());
    }

    public String getOperator() {
        return operator;
    }

    public String getOperatorLabel() {
        return operatorLabel;
    }


    public boolean check(Object target, Object value) {
        return operatorFun.test(target, value);
    }
}
