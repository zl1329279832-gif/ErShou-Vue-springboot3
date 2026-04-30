-- ----------------------------
-- 校园二手业务表结构（建议在 ry_20260417.sql 初始化后执行）
-- ----------------------------

-- 商品分类
DROP TABLE IF EXISTS es_category;
CREATE TABLE es_category (
  category_id   bigint(20)      NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  parent_id     bigint(20)      DEFAULT 0 COMMENT '父分类ID',
  ancestors     varchar(500)    DEFAULT '0' COMMENT '祖级列表',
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
  KEY idx_es_category_parent (parent_id, del_flag),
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

-- 商品咨询会话
DROP TABLE IF EXISTS es_chat_session;
CREATE TABLE es_chat_session (
  session_id           bigint(20)      NOT NULL AUTO_INCREMENT COMMENT '会话ID',
  goods_id             bigint(20)      NOT NULL COMMENT '商品ID',
  buyer_id             bigint(20)      NOT NULL COMMENT '买家ID',
  seller_id            bigint(20)      NOT NULL COMMENT '卖家ID',
  last_message_id      bigint(20)      DEFAULT NULL COMMENT '最后消息ID',
  last_message_content varchar(1000)   DEFAULT '' COMMENT '最后消息内容',
  last_sender_id       bigint(20)      DEFAULT NULL COMMENT '最后发送人',
  buyer_unread         int(11)         NOT NULL DEFAULT 0 COMMENT '买家未读数',
  seller_unread        int(11)         NOT NULL DEFAULT 0 COMMENT '卖家未读数',
  create_time          datetime        DEFAULT NULL COMMENT '创建时间',
  update_time          datetime        DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (session_id),
  UNIQUE KEY uk_es_chat_goods_buyer_seller (goods_id, buyer_id, seller_id),
  KEY idx_es_chat_buyer (buyer_id, update_time),
  KEY idx_es_chat_seller (seller_id, update_time)
) ENGINE=InnoDB COMMENT='商品咨询会话';

-- 商品咨询消息
DROP TABLE IF EXISTS es_chat_message;
CREATE TABLE es_chat_message (
  message_id  bigint(20)      NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  session_id  bigint(20)      NOT NULL COMMENT '会话ID',
  goods_id    bigint(20)      NOT NULL COMMENT '商品ID',
  sender_id   bigint(20)      NOT NULL COMMENT '发送人ID',
  receiver_id bigint(20)      NOT NULL COMMENT '接收人ID',
  content     varchar(1000)   NOT NULL COMMENT '消息内容',
  read_flag   char(1)         NOT NULL DEFAULT '0' COMMENT '已读（0未读 1已读）',
  create_time datetime        DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (message_id),
  KEY idx_es_chat_msg_session (session_id, create_time),
  KEY idx_es_chat_msg_receiver (receiver_id, read_flag)
) ENGINE=InnoDB COMMENT='商品咨询消息';

-- ----------------------------
-- 初始化数据
-- ----------------------------
INSERT INTO es_category (category_id, parent_id, ancestors, category_name, order_num, status, del_flag, create_by, create_time) VALUES
(1, 0, '0', '教材图书', 1, '0', '0', 'admin', NOW()),
(101, 1, '0,1', '公共课教材', 1, '0', '0', 'admin', NOW()),
(102, 1, '0,1', '专业课教材', 2, '0', '0', 'admin', NOW()),
(103, 1, '0,1', '课外读物', 3, '0', '0', 'admin', NOW()),
(2, 0, '0', '数码电器', 2, '0', '0', 'admin', NOW()),
(201, 2, '0,2', '电脑配件', 1, '0', '0', 'admin', NOW()),
(202, 2, '0,2', '手机平板', 2, '0', '0', 'admin', NOW()),
(203, 2, '0,2', '耳机音箱', 3, '0', '0', 'admin', NOW()),
(3, 0, '0', '生活用品', 3, '0', '0', 'admin', NOW()),
(301, 3, '0,3', '宿舍用品', 1, '0', '0', 'admin', NOW()),
(302, 3, '0,3', '学习文具', 2, '0', '0', 'admin', NOW()),
(4, 0, '0', '运动户外', 4, '0', '0', 'admin', NOW()),
(401, 4, '0,4', '球类运动', 1, '0', '0', 'admin', NOW()),
(402, 4, '0,4', '健身器材', 2, '0', '0', 'admin', NOW()),
(5, 0, '0', '服装鞋帽', 5, '0', '0', 'admin', NOW()),
(501, 5, '0,5', '服饰', 1, '0', '0', 'admin', NOW()),
(502, 5, '0,5', '鞋包', 2, '0', '0', 'admin', NOW()),
(6, 0, '0', '其他物品', 6, '0', '0', 'admin', NOW());

-- 示例商品（用户ID 2 为 ry 测试账号：一条待审一条已上架）
INSERT INTO es_goods (goods_id, title, category_id, price, quality_tag, images, description, seller_user_id, stock, audit_status, audit_remark, sale_status, del_flag, create_by, create_time) VALUES
(1, '示例二手大学教材', 101, 15.00, '八成新', '', '<p>无笔记，封面略有磨损</p>', 2, 1, '0', '', '0', '0', 'ry', NOW()),
(2, '示例无线鼠标', 201, 35.00, '九成新', '', '<p>功能正常</p>', 2, 1, '1', '', '1', '0', 'ry', NOW());
