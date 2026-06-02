package org.example.nowspringboot1.proxy;

import org.example.nowspringboot1.annotation.NumberRange;
import org.example.nowspringboot1.annotation.StringLength;

import java.lang.reflect.Field;

public class ValidationInvocationHandler {

    public static void validate(Object target) {
        if (target == null) return;

        Class<?> clazz = target.getClass();
        Field[] fields = clazz.getDeclaredFields();

        for (Field field : fields) {
            field.setAccessible(true);
            try {
                Object value = field.get(target);

                // 验证 @StringLength
                StringLength stringLength = field.getAnnotation(StringLength.class);
                if (stringLength != null && value instanceof String) {
                    String strVal = (String) value;
                    int len = strVal.length();
                    if (len < stringLength.min() || len > stringLength.max()) {
                        throw new IllegalArgumentException(stringLength.message()
                                + " (当前长度: " + len + ", 要求: " + stringLength.min() + "-" + stringLength.max() + ")");
                    }
                }

                // 验证 @NumberRange
                NumberRange numberRange = field.getAnnotation(NumberRange.class);
                if (numberRange != null && value instanceof Number) {
                    int numVal = ((Number) value).intValue();
                    if (numVal < numberRange.min() || numVal > numberRange.max()) {
                        throw new IllegalArgumentException(numberRange.message()
                                + " (当前值: " + numVal + ", 要求: " + numberRange.min() + "-" + numberRange.max() + ")");
                    }
                }
            } catch (IllegalArgumentException e) {
                throw e;
            } catch (Exception e) {
                // skip fields that can't be read
            }
        }
    }
}
