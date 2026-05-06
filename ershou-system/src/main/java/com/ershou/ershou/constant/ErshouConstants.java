package com.ershou.ershou.constant;

/**
 * 二手业务状态常量（与库表注释一致）
 */
public final class ErshouConstants
{
    private ErshouConstants()
    {
    }

    /** 分类：正常 */
    public static final String CATEGORY_STATUS_NORMAL = "0";
    /** 分类：停用 */
    public static final String CATEGORY_STATUS_DISABLE = "1";

    /** 商品审核：待审 */
    public static final String GOODS_AUDIT_PENDING = "0";
    /** 商品审核：通过 */
    public static final String GOODS_AUDIT_PASS = "1";
    /** 商品审核：驳回 */
    public static final String GOODS_AUDIT_REJECT = "2";

    /** 商品售卖：下架 */
    public static final String GOODS_SALE_OFF = "0";
    /** 商品售卖：在售 */
    public static final String GOODS_SALE_ON = "1";
    /** 商品售卖：交易中 */
    public static final String GOODS_SALE_TRADING = "2";
    /** 商品售卖：已售 */
    public static final String GOODS_SALE_SOLD = "3";

    /** 订单：待支付 */
    public static final String ORDER_STATUS_PENDING_PAY = "0";
    /** 订单：交易中（已支付） */
    public static final String ORDER_STATUS_TRADING = "1";
    /** 订单：已完成 */
    public static final String ORDER_STATUS_COMPLETED = "2";
    /** 订单：已取消 */
    public static final String ORDER_STATUS_CANCELLED = "3";
    /** 订单：已关闭 */
    public static final String ORDER_STATUS_CLOSED = "4";

    /** 支付状态：未支付 */
    public static final String PAY_STATUS_UNPAID = "0";
    /** 支付状态：已支付 */
    public static final String PAY_STATUS_PAID = "1";

    /** 流水：处理中 */
    public static final String RECORD_STATUS_PENDING = "0";
    /** 流水：成功 */
    public static final String RECORD_STATUS_SUCCESS = "1";
    /** 流水：失败 */
    public static final String RECORD_STATUS_FAIL = "2";

    public static final String DEL_FLAG_NORMAL = "0";
    public static final String DEL_FLAG_REMOVED = "2";
}