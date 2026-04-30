-- ----------------------------
-- 校园二手业务表结构（建议在 ry_20260417.sql 初始化后执行）
-- ----------------------------

-- 商品分类
DROP TABLE IF EXISTS es_category;
CREATE TABLE es_category (
  category_id   bigint(20)      NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  category_name varchar(64)     NOT NULL DEFAULT '' COMMENT '分类名称',
  order_num     int(4)          DEFAULT 0 COMMENT '排序',
  status        char(1)         DEFAULT '0' COMMENT '状态（0正常 1停用）',
  del_flag      char(1)         DEFAULT '0' COMMENT '删除（0正常 2删除）',
  create_by     varchar(64)     DEFAULT '' COMMENT '创建者',
  create_time   datetime        DEFAULT NULL COMMENT '创建时间',
  update_by     varchar(64)     DEFAULT '' COMMENT '更新者',
  update_time   datetime        DEFAULT NULL COMMENT '更新时间',
  remark        varchar(255)    DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (category_id),
  KEY idx_es_category_status (status, del_flag)
) ENGINE=InnoDB AUTO_INCREMENT=100 COMMENT='二手商品分类';

-- 二手商品
DROP TABLE IF EXISTS es_goods;
CREATE TABLE es_goods (
  goods_id       bigint(20)      NOT NULL AUTO_INCREMENT COMMENT '商品ID',
  title          varchar(128)    NOT NULL DEFAULT '' COMMENT '商品标题',
  category_id    bigint(20)      NOT NULL COMMENT '分类ID',
  price          decimal(10,2)   NOT NULL DEFAULT 0.00 COMMENT '价格',
  quality_tag    varchar(32)     DEFAULT '' COMMENT '成色',
  images         varchar(2000)   DEFAULT '' COMMENT '图片URL，逗号分隔',
  description    text            COMMENT '描述',
  seller_user_id bigint(20)      NOT NULL COMMENT '卖家用户ID',
  stock          int(11)         NOT NULL DEFAULT 1 COMMENT '库存（本系统固定为1）',
  audit_status   char(1)         NOT NULL DEFAULT '0' COMMENT '审核（0待审 1通过 2驳回）',
  audit_remark   varchar(500)    DEFAULT '' COMMENT '审核备注',
  sale_status    char(1)         NOT NULL DEFAULT '0' COMMENT '售卖（0下架 1在售 2交易中 3已售）',
  del_flag       char(1)         DEFAULT '0' COMMENT '删除（0正常 2删除）',
  create_by      varchar(64)     DEFAULT '' COMMENT '创建者',
  create_time    datetime        DEFAULT NULL COMMENT '创建时间',
  update_by      varchar(64)     DEFAULT '' COMMENT '更新者',
  update_time    datetime        DEFAULT NULL COMMENT '更新时间',
  remark         varchar(255)    DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (goods_id),
  KEY idx_es_goods_cat_audit_sale (category_id, audit_status, sale_status, del_flag),
  KEY idx_es_goods_seller (seller_user_id),
  KEY idx_es_goods_title (title)
) ENGINE=InnoDB AUTO_INCREMENT=1 COMMENT='二手商品';

-- 收藏
DROP TABLE IF EXISTS es_favorite;
CREATE TABLE es_favorite (
  favorite_id bigint(20)      NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
  user_id       bigint(20)      NOT NULL COMMENT '用户ID',
  goods_id      bigint(20)      NOT NULL COMMENT '商品ID',
  create_time   datetime        DEFAULT NULL COMMENT '收藏时间',
  PRIMARY KEY (favorite_id),
  UNIQUE KEY uk_user_goods (user_id, goods_id),
  KEY idx_es_fav_user (user_id),
  KEY idx_es_fav_goods (goods_id)
) ENGINE=InnoDB COMMENT='商品收藏';

-- 订单
DROP TABLE IF EXISTS es_order;
CREATE TABLE es_order (
  order_id       bigint(20)      NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  order_no       varchar(64)     NOT NULL COMMENT '订单号',
  goods_id       bigint(20)      NOT NULL COMMENT '商品ID',
  buyer_id       bigint(20)      NOT NULL COMMENT '买家ID',
  seller_id      bigint(20)      NOT NULL COMMENT '卖家ID',
  total_amount   decimal(10,2)   NOT NULL DEFAULT 0.00 COMMENT '订单金额',
  order_status   char(1)         NOT NULL DEFAULT '0' COMMENT '订单（0待支付 1交易中 2已完成 3已取消 4已关闭）',
  pay_status     char(1)         NOT NULL DEFAULT '0' COMMENT '支付（0未支付 1已支付）',
  pay_channel    varchar(32)     DEFAULT '' COMMENT '支付方式',
  pay_time       datetime        DEFAULT NULL COMMENT '支付时间',
  pay_deadline   datetime        DEFAULT NULL COMMENT '支付截止时间',
  finish_time    datetime        DEFAULT NULL COMMENT '完成时间',
  create_time    datetime        DEFAULT NULL COMMENT '创建时间',
  update_time    datetime        DEFAULT NULL COMMENT '更新时间',
  remark         varchar(500)    DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (order_id),
  UNIQUE KEY uk_order_no (order_no),
  KEY idx_es_order_buyer (buyer_id, order_status),
  KEY idx_es_order_seller (seller_id, order_status),
  KEY idx_es_order_goods (goods_id)
) ENGINE=InnoDB COMMENT='二手订单';

-- 支付流水
DROP TABLE IF EXISTS es_pay_record;
CREATE TABLE es_pay_record (
  record_id     bigint(20)      NOT NULL AUTO_INCREMENT COMMENT '流水ID',
  order_id      bigint(20)      NOT NULL COMMENT '订单ID',
  order_no      varchar(64)     NOT NULL COMMENT '订单号',
  amount        decimal(10,2)   NOT NULL DEFAULT 0.00 COMMENT '支付金额',
  pay_channel   varchar(32)     DEFAULT 'alipay' COMMENT '渠道',
  pay_status    char(1)         NOT NULL DEFAULT '0' COMMENT '状态（0处理中 1成功 2失败）',
  trade_no      varchar(128)    DEFAULT '' COMMENT '第三方支付流水号',
  create_time   datetime        DEFAULT NULL COMMENT '创建时间',
  pay_time      datetime        DEFAULT NULL COMMENT '支付完成时间',
  remark        varchar(500)    DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (record_id),
  KEY idx_es_pay_order (order_id),
  KEY idx_es_pay_order_no (order_no),
  KEY idx_es_pay_trade (trade_no)
) ENGINE=InnoDB COMMENT='支付流水';

-- ----------------------------
-- 初始化数据
-- ----------------------------
INSERT INTO es_category (category_id, category_name, order_num, status, del_flag, create_by, create_time) VALUES
(1, '教材图书', 1, '0', '0', 'admin', NOW()),
(2, '数码电器', 2, '0', '0', 'admin', NOW()),
(3, '生活用品', 3, '0', '0', 'admin', NOW()),
(4, '运动户外', 4, '0', '0', 'admin', NOW()),
(5, '服装鞋帽', 5, '0', '0', 'admin', NOW()),
(6, '其他物品', 6, '0', '0', 'admin', NOW());

-- 示例商品（用户ID 2 为 ry 测试账号：一条待审一条已上架）
INSERT INTO es_goods (goods_id, title, category_id, price, quality_tag, images, description, seller_user_id, stock, audit_status, audit_remark, sale_status, del_flag, create_by, create_time) VALUES
(1, '示例二手大学教材', 1, 15.00, '八成新', '', '<p>无笔记，封面略有磨损</p>', 2, 1, '0', '', '0', '0', 'ry', NOW()),
(2, '示例无线鼠标', 2, 35.00, '九成新', '', '<p>功能正常</p>', 2, 1, '1', '', '1', '0', 'ry', NOW());