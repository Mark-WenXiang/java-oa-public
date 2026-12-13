INSERT IGNORE INTO department (departmentid, name, introduce, createtime, updatetime, del, informationdepartment)
VALUES ('D001', '技术部', '研发部门', NOW(), NOW(), '0', '技术部');

INSERT IGNORE INTO position (positionid, departmentid, name)
VALUES (1, 'D001', '管理员');

INSERT IGNORE INTO user (userid, username, departmentid, positionid, sex, createtime, email, phone, introduce, del)
VALUES ('admin', '系统管理员', 'D001', '1', '1', NOW(), 'admin@example.com', '13800000000', '系统默认管理员账号', '0');

INSERT IGNORE INTO login (userid, psd)
VALUES ('admin', '$2a$10$p/rmdUXy2OwJeriSIdFeZuYRMGhTBbmH0G5VuGXLBS5cE4mSDzMey');
