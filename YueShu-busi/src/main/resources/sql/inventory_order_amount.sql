-- 库存订单金额/成本字段（PostgreSQL）
-- 目的：所有库存订单可联动金额、成本、利润分析。

-- 1) 批次成本：用于出库按批次结转成本（FIFO/FEFO 拆分后精确到批次）
ALTER TABLE "public"."busi_pms_stock_batch"
  ADD COLUMN IF NOT EXISTS "unit_cost" numeric(18, 2) NOT NULL DEFAULT 0;

COMMENT ON COLUMN "public"."busi_pms_stock_batch"."unit_cost" IS '批次单位成本（用于出库结转成本）';

-- 2) 库存单主表：汇总金额/成本
ALTER TABLE "public"."busi_wms_inventory_order"
  ADD COLUMN IF NOT EXISTS "total_amount" numeric(18, 2) NOT NULL DEFAULT 0,
  ADD COLUMN IF NOT EXISTS "total_cost_amount" numeric(18, 2) NOT NULL DEFAULT 0;

COMMENT ON COLUMN "public"."busi_wms_inventory_order"."total_amount" IS '订单合计金额（按明细金额汇总）';
COMMENT ON COLUMN "public"."busi_wms_inventory_order"."total_cost_amount" IS '订单合计成本（按明细成本汇总）';

-- 3) 库存单明细：单价/金额 + 成本单价/成本金额
ALTER TABLE "public"."busi_wms_inventory_order_item"
  ADD COLUMN IF NOT EXISTS "unit_price" numeric(18, 2) NOT NULL DEFAULT 0,
  ADD COLUMN IF NOT EXISTS "amount" numeric(18, 2) NOT NULL DEFAULT 0,
  ADD COLUMN IF NOT EXISTS "unit_cost" numeric(18, 2) NOT NULL DEFAULT 0,
  ADD COLUMN IF NOT EXISTS "cost_amount" numeric(18, 2) NOT NULL DEFAULT 0;

COMMENT ON COLUMN "public"."busi_wms_inventory_order_item"."unit_price" IS '业务单价（采购价/销售价等）';
COMMENT ON COLUMN "public"."busi_wms_inventory_order_item"."amount" IS '业务金额（abs(change_qty) * unit_price）';
COMMENT ON COLUMN "public"."busi_wms_inventory_order_item"."unit_cost" IS '单位成本（出库按批次成本；入库通常=采购价/成本价）';
COMMENT ON COLUMN "public"."busi_wms_inventory_order_item"."cost_amount" IS '成本金额（abs(change_qty) * unit_cost）';

