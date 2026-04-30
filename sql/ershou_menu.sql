-- 校园二手业务菜单（执行前请确认 menu_id 与现有数据不冲突，必要时调整 ID）
-- 超级管理员在「角色管理」中为角色勾选菜单后方可访问

INSERT INTO sys_menu VALUES(3500, '校园二手', 0, 5, 'ershou', NULL, '', '', 1, 0, 'M', '0', '0', '', 'shopping', 'admin', sysdate(), '', NULL, '校园二手业务');

INSERT INTO sys_menu VALUES(3501, '分类管理', 3500, 1, 'category', 'ershou/category/index', '', '', 1, 0, 'C', '0', '0', 'ershou:category:list', 'tree', 'admin', sysdate(), '', NULL, '');
INSERT INTO sys_menu VALUES(3502, '商品审核', 3500, 2, 'audit', 'ershou/goods/audit', '', '', 1, 0, 'C', '0', '0', 'ershou:goods:audit', 'eye-open', 'admin', sysdate(), '', NULL, '');
INSERT INTO sys_menu VALUES(3503, '商品管理', 3500, 3, 'goods', 'ershou/goods/admin', '', '', 1, 0, 'C', '0', '0', 'ershou:goods:list', 'list', 'admin', sysdate(), '', NULL, '');
INSERT INTO sys_menu VALUES(3504, '订单管理', 3500, 4, 'order', 'ershou/order/index', '', '', 1, 0, 'C', '0', '0', 'ershou:order:list', 'order', 'admin', sysdate(), '', NULL, '');
INSERT INTO sys_menu VALUES(3505, '支付流水', 3500, 5, 'payRecord', 'ershou/payRecord/index', '', '', 1, 0, 'C', '0', '0', 'ershou:pay:list', 'money', 'admin', sysdate(), '', NULL, '');
INSERT INTO sys_menu VALUES(3506, '数据统计', 3500, 6, 'stats', 'ershou/stats/index', '', '', 1, 0, 'C', '0', '0', 'ershou:stats:view', 'chart', 'admin', sysdate(), '', NULL, '');

INSERT INTO sys_menu VALUES(3510, '分类查询', 3501, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'ershou:category:query', '#', 'admin', sysdate(), '', NULL, '');
INSERT INTO sys_menu VALUES(3511, '分类新增', 3501, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'ershou:category:add', '#', 'admin', sysdate(), '', NULL, '');
INSERT INTO sys_menu VALUES(3512, '分类修改', 3501, 3, '#', '', '', '', 1, 0, 'F', '0', '0', 'ershou:category:edit', '#', 'admin', sysdate(), '', NULL, '');
INSERT INTO sys_menu VALUES(3513, '分类删除', 3501, 4, '#', '', '', '', 1, 0, 'F', '0', '0', 'ershou:category:remove', '#', 'admin', sysdate(), '', NULL, '');

INSERT INTO sys_menu VALUES(3520, '强制下架', 3503, 1, '#', '', '', '', 1, 0, 'F', '0', '0', 'ershou:goods:offline', '#', 'admin', sysdate(), '', NULL, '');
INSERT INTO sys_menu VALUES(3521, '商品查询', 3503, 2, '#', '', '', '', 1, 0, 'F', '0', '0', 'ershou:goods:query', '#', 'admin', sysdate(), '', NULL, '');
INSERT INTO sys_menu VALUES(3522, '商品新增', 3503, 3, '#', '', '', '', 1, 0, 'F', '0', '0', 'ershou:goods:add', '#', 'admin', sysdate(), '', NULL, '');
INSERT INTO sys_menu VALUES(3523, '商品修改', 3503, 4, '#', '', '', '', 1, 0, 'F', '0', '0', 'ershou:goods:edit', '#', 'admin', sysdate(), '', NULL, '');
