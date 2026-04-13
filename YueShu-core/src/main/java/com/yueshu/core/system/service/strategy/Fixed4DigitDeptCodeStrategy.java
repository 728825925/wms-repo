package com.yueshu.core.system.service.strategy;

import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

/**
 * @author yuetao
 */
@Component
public class Fixed4DigitDeptCodeStrategy implements DeptCodeStrategy {
    private static final int SEGMENT_LENGTH = 4;
    private static final Pattern PATTERN = Pattern.compile("^(?:[0-9]{4})+$");

    @Override
    public String generateChildCode(String parentCode, String maxExistingChildCode) {
        if (parentCode == null || parentCode.isEmpty()) {
            // 一级部门
            int nextSeq = 1;
            if (maxExistingChildCode != null && isValid(maxExistingChildCode)) {
                if (maxExistingChildCode.length() != SEGMENT_LENGTH) {
                    throw new IllegalArgumentException("Root level code must be 4 digits");
                }
                int lastSeq = Integer.parseInt(maxExistingChildCode);
                if (lastSeq >= 9999) {
                    throw new IllegalArgumentException("Max department sequence reached (9999)");
                }
                nextSeq = lastSeq + 1;
            }
            return String.format("%04d", nextSeq);
        }

        // 校验父编码
        if (!isValid(parentCode)) {
            throw new IllegalArgumentException("Invalid parent dept code: " + parentCode);
        }

        int nextSeq = 1;
        if (maxExistingChildCode != null && !maxExistingChildCode.isEmpty()) {
            if (!maxExistingChildCode.startsWith(parentCode)) {
                throw new IllegalArgumentException("Child code must start with parent code");
            }
            if (maxExistingChildCode.length() != parentCode.length() + SEGMENT_LENGTH) {
                throw new IllegalArgumentException("Child code length mismatch");
            }
            String lastSegment = maxExistingChildCode.substring(parentCode.length());
            int lastSeq = Integer.parseInt(lastSegment);
            if (lastSeq >= 9999) {
                throw new IllegalArgumentException("Max department sequence reached (9999)");
            }
            nextSeq = lastSeq + 1;
        }

        return parentCode + String.format("%04d", nextSeq);
    }

    @Override
    public boolean isDescendant(String parentCode, String childCode) {
        return childCode != null && childCode.startsWith(parentCode)
                && childCode.length() > parentCode.length();
    }

    @Override
    public boolean isValid(String code) {
        return code != null && PATTERN.matcher(code).matches();
    }

    @Override
    public String getStrategyName() {
        return "FIXED_4_DIGIT";
    }
}
