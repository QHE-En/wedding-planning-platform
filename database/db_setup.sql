-- ============================================================
-- 禧联云 · 婚礼企划与资源协同云平台  数据库脚本（方案完整版 v4）
-- 严格按《完整细化方案》实现：三类角色 / 9 张核心业务表 / 状态机 / 档期冲突
-- 技术栈：SSM（Spring + SpringMVC + MyBatis + MySQL）
-- 任务书硬性要求：merchant 含 商家编号/名称/价格/图片/状态 五个字段（均保留）
-- 用法：MySQL 直接执行本文件（可重复执行，会重建整个 hq 库）
-- ============================================================

drop database if exists hq;
create database hq default character set utf8mb4 collate utf8mb4_0900_ai_ci;
use hq;

-- ============================================================
-- 一、账号与基础字典
-- ============================================================

-- 1. 用户信息表：存管理员 / 普通用户（新人、策划师）/ 入驻商家
-- role: admin 系统管理员 / planner 婚礼策划师（普通用户）/ couple 新人 / merchant 入驻商家
-- failCount 连续输错密码次数；locked 0正常 1临时锁定；mid 商家账号关联的店铺编号
create table userInfo(
    account varchar(16) primary key,
    password varchar(16),
    phone varchar(20),
    nickname varchar(30),
    role varchar(10) default 'couple',
    mid varchar(16) default null,
    failCount int default 0,
    locked int default 0
);

-- 2. 服务分类表：管理员维护，替代原来从商家表去重
create table category(
    id int auto_increment primary key,
    name varchar(20) not null unique,
    createTime datetime default current_timestamp
);

-- 3. 入驻申请表：商家提交 → 管理员审核 → 通过后生成商家账号和店铺
-- status: pending 待审核 / approved 已通过 / rejected 已驳回
create table apply(
    account varchar(16) primary key,
    password varchar(16),
    phone varchar(20),
    company varchar(50),
    category varchar(20),
    applyTime datetime default current_timestamp,
    status varchar(10) default 'pending'
);

-- ============================================================
-- 二、商家资源（任务书要求 + 方案扩展）
-- ============================================================

-- 4. 商家信息表：任务书 5 字段(mid/name/price/image/status) + 方案扩展字段
-- status: 待审核 / 已合作 / 已驳回 / 停用 / 黑名单
-- holidayRate 节假日加价比例(%)，如 20 表示节假日加价 20%
create table merchant(
    mid varchar(16) primary key,
    name varchar(50),
    price double,
    image varchar(500),
    status varchar(20) default '待审核',
    category varchar(20),
    holidayRate int default 0,
    phone varchar(20),
    intro varchar(300),
    address varchar(100)
);

-- ============================================================
-- 三、婚礼业务核心（项目 / 预算 / 邀约 / 档期）
-- ============================================================

-- 5. 婚礼项目表：一个用户可建多条
-- status: draft 草稿 / pending 待商家确认 / preparing 筹备中 / done 已完成 / cancelled 已取消
create table wedding_project(
    id int auto_increment primary key,
    account varchar(16) comment '项目归属人',
    name varchar(50) comment '项目名称',
    weddingDate varchar(20) comment '婚礼举办日期 yyyy-MM-dd',
    address varchar(100) comment '举办地点',
    budgetId int default null comment '绑定的预算方案编号',
    status varchar(15) default 'draft',
    createTime datetime default current_timestamp
);

-- 6. 项目商家表：草稿阶段自由增减的意向商家（此时不占档期、不做冲突校验）
create table project_merchant(
    id int auto_increment primary key,
    projectId int,
    mid varchar(16),
    addTime datetime default current_timestamp,
    unique key(projectId, mid)
);

-- 7. 预算总表：一个婚礼项目配套一套预算
create table budget(
    id int auto_increment primary key,
    projectId int,
    totalAmount double comment '总预算金额',
    createTime datetime default current_timestamp
);

-- 8. 预算分项表：记录每个分项预估金额
create table budget_item(
    id int auto_increment primary key,
    budgetId int,
    name varchar(50) comment '分项名称，如 婚宴、摄影',
    estimated double comment '预估金额'
);

-- 9. 支出记录表：实际支出与支付状态
-- payStatus: 已支付 / 待支付 / 待结算
create table expense(
    id int auto_increment primary key,
    budgetId int,
    name varchar(50) comment '支出项目名称',
    amount double comment '支出金额',
    payStatus varchar(10) default '待支付',
    createTime datetime default current_timestamp
);

-- 10. 商家档期表：冲突判断的核心表
-- status: free 空闲 / locked 临时锁定 / booked 已预约占用 / rest 休息日
-- lockExpire 临时锁定到期时间；超时未处理邀约时自动释放
create table schedule(
    id int auto_increment primary key,
    mid varchar(16),
    weddingDate varchar(20),
    timeSlot varchar(20) comment '时段：上午/下午/晚上/全天',
    status varchar(10) default 'free',
    lockExpire datetime default null,
    invitationId int default null,
    unique key(mid, weddingDate, timeSlot)
);

-- 11. 预约邀约表（由原 booking 升级）：归属婚礼项目 + 被邀约商家
-- status: pending 待确认 / accepted 已接受 / rejected 已拒绝 / cancelled 已取消 / done 已完成
-- rejectReason 商家拒绝理由；expectPrice 用户期望价；startSlot/endSlot 服务起止时段
create table booking(
    id int auto_increment primary key,
    projectId int comment '归属婚礼项目',
    account varchar(16) comment '发起人（冗余便于查询）',
    mid varchar(16) comment '被邀约商家',
    weddingDate varchar(20),
    timeSlot varchar(20) default '全天' comment '主时段（兼容原视图）',
    startSlot varchar(20) comment '服务开始时段',
    endSlot varchar(20) comment '服务结束时段',
    expectPrice double comment '用户期望价格',
    message varchar(200) comment '用户备注',
    status varchar(12) default 'pending',
    rejectReason varchar(200) default null,
    createTime datetime default current_timestamp
);

-- ============================================================
-- 四、通知 / 评价 / 日志 / 拓展功能
-- ============================================================

-- 12. 站内消息表
create table notice(
    id int auto_increment primary key,
    account varchar(16),
    title varchar(50),
    content varchar(300),
    isRead int default 0,
    createTime datetime default current_timestamp
);

-- 13. 评价表
create table review(
    id int auto_increment primary key,
    account varchar(16),
    mid varchar(16),
    score int,
    comment varchar(300),
    createTime datetime default current_timestamp
);

-- 14. 用户收藏表
create table plan_item(
    account varchar(16),
    mid varchar(16),
    addTime datetime default current_timestamp,
    primary key(account, mid)
);

-- 15. 操作日志表：记录关键操作，保存操作人和时间
create table operation_log(
    id int auto_increment primary key,
    operator varchar(16) comment '操作人账号',
    action varchar(50) comment '操作类型',
    detail varchar(300) comment '操作详情',
    createTime datetime default current_timestamp
);

-- 16. 婚礼筹备流程 guide（拓展功能，保留）
create table guide(
    id int auto_increment primary key,
    stepNo int, phase varchar(20), title varchar(50), advance varchar(20),
    category varchar(20), detail varchar(300), tip varchar(200)
);

-- 17. 全包套餐 package（拓展功能，保留）
create table package(
    id int auto_increment primary key,
    name varchar(50), category varchar(20), image varchar(500),
    originalPrice double, packagePrice double, feature varchar(300),
    status varchar(10) default 'on'
);

-- 18. 套餐明细 package_item
create table package_item(
    id int auto_increment primary key,
    packageId int, mid varchar(16), category varchar(20),
    itemName varchar(50), singlePrice double
);

-- ============================================================
-- 演示数据（覆盖全部状态与冲突场景）
-- ============================================================

-- 账号：1 管理员 + 1 策划师(普通用户) + 2 新人 + 1 商家
insert into userInfo(account,password,phone,nickname,role,mid,failCount,locked) values
('admin','123456','13800000000','平台管理员','admin',null,0,0),
('planner','123456','13800000001','婚礼策划师','planner',null,0,0),
('xiaomei','123456','13800000002','小美','couple',null,0,0),
('xiaoming','123456','13800000003','小明','couple',null,0,0),
('meilian','123456','13900000001','美恋婚礼摄影','merchant','m013',0,0);

-- 服务分类（管理员维护）
insert into category(name) values
('婚纱摄影'),('婚礼策划'),('婚宴酒店'),('主持司仪'),('婚车租赁'),('花艺布置'),('婚品甜点'),('珠宝首饰');

-- 待审核入驻申请
insert into apply(account,password,phone,company,category,applyTime,status) values
('xingguang','123456','13900000002','星光婚典策划','婚礼策划',now(),'pending'),
('huayuan','123456','13900000003','花园花艺工作室','花艺布置',now(),'pending');

-- 商家：覆盖 已合作 / 停用 / 已驳回 / 黑名单 / 待审核 五种状态
insert into merchant(mid,name,price,image,status,category,holidayRate,phone,intro,address) values
('m001','禧悦婚纱摄影',   6999, '📷','已合作','婚纱摄影',20,'13811110001','户外草坪与纪实风格摄影，十年经验','市中心摄影基地'),
('m002','良缘婚礼策划',  12800, '💐','已合作','婚礼策划',15,'13811110002','一站式婚礼策划，含督导与流程设计','婚庆大厦3楼'),
('m003','玫瑰园婚宴酒店',29999, '🏛️','已合作','婚宴酒店',30,'13811110003','可容纳50桌，含舞台与投影','玫瑰路88号'),
('m004','金牌司仪主持',   3800, '🎤','已合作','主持司仪',25,'13811110004','温馨搞笑风格，百场婚礼经验','市区文化宫'),
('m005','奔驰婚车车队',   5600, '🚗','已合作','婚车租赁',20,'13811110005','奔驰S级车队，含扎花','全市可接送'),
('m006','花开半夏花艺',   2680, '🌸','停用',  '花艺布置',10,'13811110006','手捧花与现场花艺设计','花卉市场A区'),
('m007','甜蜜时光甜品台', 1880, '🍰','已合作','婚品甜点',10,'13811110007','定制翻糖甜品台','烘焙街12号'),
('m008','永恒珠宝定制',  15800, '💍','已合作','珠宝首饰', 5,'13811110008','对戒与三金定制，含证书','珠宝城一层'),
('m009','白纱馆婚纱礼服', 8800, '👰','已合作','婚纱摄影',15,'13811110009','主纱与敬酒服定制租赁','婚纱街66号'),
('m010','喜帖印务定制',   1200, '💌','已合作','婚品甜点', 0,'13811110010','请柬与喜糖盒定制','印刷厂路5号'),
('m011','星梦婚礼策划',   9800, '✨','已驳回','婚礼策划',10,'13811110011','资料不全，待补充资质','暂不展示'),
('m012','云顶花园婚宴',  25800, '🌹','已合作','婚宴酒店',30,'13811110012','花园式户外婚宴，30桌','云顶路1号'),
('m013','美恋婚礼摄影',   5200, '📸','已合作','婚纱摄影',20,'13900000001','已授权服务商店铺，纪实风格','高新区影像中心'),
('m014','星光婚典策划',   9800, '🌟','待审核','婚礼策划',10,'13900000002','新提交入驻申请','暂不展示'),
('m015','低价婚车促销',    999, '🚙','黑名单','婚车租赁',50,'13900000009','虚假报价投诉属实，已拉黑','不展示'),
-- 婚礼策划团队池：同一分类多家可选，供新人挑团队 / 满档换团队
('m016','初心婚礼策划',  11800, '🌷','已合作','婚礼策划',15,'13811110016','团队A：森系与户外仪式专长，8人策划组','婚庆大厦2楼'),
('m017','遇见婚礼策划',   9600, '🌿','已合作','婚礼策划',10,'13811110017','团队B：高性价比，擅长小型精致婚礼','创意园6号'),
('m018','嘉年华婚礼策划',15800, '🎊','已合作','婚礼策划',20,'13811110018','团队C：大型婚礼与目的地婚礼策划','会展中心旁'),
('m019','唯爱婚礼策划',   7200, '💗','已合作','婚礼策划',  8,'13811110019','团队D：纪实风格与定制主持联动','老城区工作室');

-- 婚礼项目：草稿 / 待确认 / 筹备中 / 已完成 四种状态演示
insert into wedding_project(account,name,weddingDate,address,budgetId,status) values
('xiaomei','小美の草坪婚礼','2027-05-20','云顶花园户外草坪',1,'draft'),
('xiaomei','小美の海边婚礼','2027-09-10','海边度假酒店',2,'preparing'),
('xiaoming','小明の秋季婚礼','2027-10-01','玫瑰园婚宴酒店',3,'pending'),
('xiaoming','小明の冬季婚礼','2026-12-20','市中心礼堂',4,'done');

-- 项目内意向商家（草稿阶段，不占档期）
insert into project_merchant(projectId,mid) values
(1,'m001'),(1,'m002'),(1,'m007'),
(2,'m012'),(2,'m004'),
(3,'m003'),(3,'m005');

-- 预算方案：项目1 总预算 10 万、项目2 15 万、项目3 20 万、项目4 8 万
insert into budget(projectId,totalAmount) values
(1,100000),(2,150000),(3,200000),(4,80000);
insert into budget_item(budgetId,name,estimated) values
(1,'婚宴',40000),(1,'摄影',15000),(1,'策划',20000),(1,'司仪',5000),(1,'花艺',5000),(1,'其他',5000),
(2,'婚宴',60000),(2,'摄影',20000),(2,'策划',30000),(2,'婚车',10000),(2,'其他',30000),
(3,'婚宴',90000),(3,'珠宝',30000),(3,'策划',25000),(3,'其他',55000),
(4,'婚宴',40000),(4,'摄影',10000),(4,'其他',30000);

-- 支出记录：项目1 已支出 108000 > 总预算 100000，用于演示超支预警
insert into expense(budgetId,name,amount,payStatus) values
(1,'婚宴定金',45000,'已支付'),(1,'摄影全款',15000,'已支付'),(1,'策划首款',20000,'已支付'),
(1,'司仪定金',3000,'待支付'),(1,'花艺订金',25000,'待结算'),
(2,'婚宴定金',50000,'已支付'),(2,'策划首款',15000,'已支付'),
(3,'珠宝定制',20000,'已支付');

-- 商家档期：覆盖 4 种状态
-- m001 5-20 上午 已占用（小明已接受的邀约）；小美草稿想约这天会被四层校验挡下
-- m001 5-21 全天 休息日
-- m003 10-01 全天 已占用（小明项目）
-- m013 10-01 全天 临时锁定（待商家处理的邀约）
insert into schedule(mid,weddingDate,timeSlot,status,lockExpire,invitationId) values
('m001','2027-05-20','上午','booked',null,1),
('m001','2027-05-21','全天','rest',null,null),
('m003','2027-10-01','全天','booked',null,2),
('m013','2027-10-01','全天','locked',date_add(now(), interval 48 hour),4),
-- ===== 选团队演示：2027-06-18 同一天，婚礼策划团队忙闲对比 =====
-- m002 良缘：上午/下午/晚上全占用 = 满档（新人要换时段或换团队）
('m002','2027-06-18','上午','booked',null,null),
('m002','2027-06-18','下午','booked',null,null),
('m002','2027-06-18','晚上','booked',null,null),
-- m016 初心：仅上午占用，下午/晚上可约（换时段可选）
('m016','2027-06-18','上午','booked',null,null),
-- m017 遇见：全天休息（满档-休息）
('m017','2027-06-18','全天','rest',null,null),
-- m019 唯爱：仅下午占用，上午/晚上可约
('m019','2027-06-18','下午','booked',null,null);

-- 邀约：覆盖 已接受 / 待确认 / 已拒绝 / 已完成
insert into booking(projectId,account,mid,weddingDate,timeSlot,startSlot,endSlot,expectPrice,message,status,rejectReason) values
(3,'xiaoming','m001','2027-05-20','上午','上午','中午',7000,'户外草坪婚纱','accepted',null),
(3,'xiaoming','m003','2027-10-01','全天','上午','晚上',28000,'40桌含舞台','accepted',null),
(2,'xiaomei','m012','2027-09-10','全天','上午','晚上',24000,'海边花园仪式','rejected','当天已有其他项目，建议改期'),
(2,'xiaomei','m013','2027-10-01','全天','上午','晚上',5000,'纪实风格拍摄','pending',null),
(4,'xiaoming','m004','2026-12-20','全天','上午','晚上',3500,'温馨主持风格','done',null);

-- 收藏
insert into plan_item(account,mid) values
('xiaomei','m001'),('xiaomei','m002'),('xiaomei','m008'),('xiaomei','m013'),
('xiaoming','m003'),('xiaoming','m005');

-- 消息
insert into notice(account,title,content,isRead) values
('admin','新商家入驻申请','星光婚典策划提交了入驻申请，请审核',0),
('xiaomei','邀约被拒绝','你邀约的「云顶花园婚宴」9月10日未通过，原因：当天已有其他项目',0),
('xiaoming','邀约已接受','你邀约的「禧悦婚纱摄影」5月20日上午已被商家接受',1),
('meilian','收到新邀约','用户 xiaomei 邀约你 10月1日全天拍摄，请尽快处理',0),
('xiaomei','预算超支提醒','项目「草坪婚礼」实际支出已超过总预算，请查看预算中心',0);

-- 评价
insert into review(account,mid,score,comment) values
('xiaoming','m003',5,'场地很漂亮，宴会厅服务周到'),
('xiaomei','m009',4,'婚纱款式多，试穿体验不错'),
('xiaoming','m013',5,'摄影师很专业，成片满意');

-- 操作日志
insert into operation_log(operator,action,detail) values
('admin','商家审核','通过商家 m013「美恋婚礼摄影」入驻申请'),
('admin','黑名单','将商家 m015「低价婚车促销」加入黑名单'),
('admin','商家停用','商家 m006「花开半夏花艺」因业务关联改为停用');

-- 筹备流程（保留）
insert into guide(stepNo,phase,title,advance,category,detail,tip) values
(1,'筹备期','定婚期与总预算','提前12个月','','和双方家庭敲定日子、估算总预算、列出必须项','先定预算上限，后面选择才有依据'),
(2,'筹备期','预订婚宴酒店','提前10-12个月','婚宴酒店','看场地、问桌数、试菜单、确认档期','热门酒店好日子常提前一年就满'),
(3,'筹备期','确定婚礼策划','提前10个月','婚礼策划','定主题色系、布置方案、流程脚本','策划师能帮你把控整体节奏'),
(4,'筹备期','拍摄婚纱照','提前8个月','婚纱摄影','选工作室、定内外景风格、预约档期','春秋季外景最热门，留出修片时间'),
(5,'筹备期','定制婚纱礼服','提前6个月','婚纱摄影','试纱、定制主纱与敬酒服','定制周期2-3个月，别拖到临期'),
(6,'筹备期','选购婚戒珠宝','提前5个月','珠宝首饰','挑对戒、三金，索取检测证书','认准正规证书，保留发票'),
(7,'临近期','预订主持司仪','提前4个月','主持司仪','定主持风格，沟通串词和互动','好司仪档期紧张，先看过往视频'),
(8,'临近期','安排婚车与花艺','提前3个月','婚车租赁','定车队和路线，确认手捧花布置','路线实地跑一遍，预留堵车时间'),
(9,'临近期','甜品台与喜帖','提前2个月','婚品甜点','定甜品台、印请柬、核对宾客名单','名单反复确认，避免漏发'),
(10,'婚礼当天','彩排与确认','提前1天','','走流程，确认各家服务商到场时间','关键联系人电话存进手机');

-- 全包套餐（保留）
insert into package(name,category,image,originalPrice,packagePrice,feature,status) values
('经济实惠全包','经济','🎁',15359,12800,'摄影+司仪+花艺+甜品，小婚礼也能拍好看','on'),
('精选品质全包','精选','💎',33759,28800,'策划+摄影+司仪+婚车+花艺+甜品，省心一站式','on'),
('尊享奢华全包','尊享','👑',86478,72800,'酒店+策划+珠宝+摄影+司仪+婚车+婚纱+花艺，全案托管','on');

insert into package_item(packageId,mid,category,itemName,singlePrice) values
(1,'m001','婚纱摄影','婚纱摄影跟拍',6999),(1,'m004','主持司仪','金牌司仪主持',3800),
(1,'m006','花艺布置','现场花艺布置',2680),(1,'m007','婚品甜点','甜蜜甜品台',1880),
(2,'m002','婚礼策划','全程婚礼策划',12800),(2,'m001','婚纱摄影','婚纱摄影跟拍',6999),
(2,'m004','主持司仪','金牌司仪主持',3800),(2,'m005','婚车租赁','婚车车队',5600),
(2,'m006','花艺布置','现场花艺布置',2680),(2,'m007','婚品甜点','甜蜜甜品台',1880),
(3,'m003','婚宴酒店','婚宴酒店 40 桌',29999),(3,'m002','婚礼策划','全程婚礼策划',12800),
(3,'m008','珠宝首饰','婚戒珠宝定制',15800),(3,'m001','婚纱摄影','婚纱摄影跟拍',6999),
(3,'m004','主持司仪','金牌司仪主持',3800),(3,'m005','婚车租赁','婚车车队',5600),
(3,'m009','婚纱摄影','婚纱礼服定制',8800),(3,'m006','花艺布置','现场花艺布置',2680);
