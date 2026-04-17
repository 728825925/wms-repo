package com.yueshu.busi.inventory.service.support;

import com.yueshu.busi.inventory.enumclass.InventoryOrderStatus;
import com.yueshu.busi.inventory.enumclass.InventoryOrderType;
import com.yueshu.core.common.ResultCode;
import com.yueshu.core.exception.BusinessException;

/**
 * 库存单状态机：统一约束状态跳转，避免绕过流程直接改库存。
 */
public final class InventoryOrderStateMachine {
    private InventoryOrderStateMachine() {
    }

    public static InventoryOrderStatus onSubmit(InventoryOrderStatus current, InventoryOrderType type) {
        if (current != InventoryOrderStatus.DRAFT) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "仅草稿单可提交");
        }
        return type.isAutoApprove() ? InventoryOrderStatus.APPROVED : InventoryOrderStatus.PENDING_APPROVAL;
    }

    public static InventoryOrderStatus onApprove(InventoryOrderStatus current, boolean approved) {
        if (current != InventoryOrderStatus.PENDING_APPROVAL) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "当前状态不允许审批");
        }
        return approved ? InventoryOrderStatus.APPROVED : InventoryOrderStatus.REJECTED;
    }

    public static void assertCanExecute(InventoryOrderStatus current) {
        if (current != InventoryOrderStatus.APPROVED) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "当前状态不允许过账");
        }
    }
}

