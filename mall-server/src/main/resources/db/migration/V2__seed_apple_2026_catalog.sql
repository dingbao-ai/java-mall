-- =====================================================================
-- V2: Apple 2026 Official Lineup Seed (China Store Official Price + 10%)
-- 7 Categories | 25 Flagship SPUs | 64 Multi-Spec SKUs | 3 Launch Coupons
-- Selling price = ROUND(official_price * 1.10) in integer RMB cents
-- =====================================================================

-- 1. Categories
INSERT INTO pms_category (id, name, slug, icon, sort_order, status) VALUES
(1, 'iPhone', 'iphone', 'smartphone', 10, 'ACTIVE'),
(2, 'Mac', 'mac', 'laptop', 20, 'ACTIVE'),
(3, 'iPad', 'ipad', 'tablet', 30, 'ACTIVE'),
(4, 'Apple Watch', 'watch', 'watch', 40, 'ACTIVE'),
(5, 'Apple Vision Pro', 'vision', 'glasses', 50, 'ACTIVE'),
(6, 'AirPods 与家居', 'audio', 'headphones', 60, 'ACTIVE'),
(7, '官方精选配件', 'accessories', 'package', 70, 'ACTIVE')
ON CONFLICT (id) DO NOTHING;

-- 2. SPUs (25 latest 2026 Apple China official products)
INSERT INTO pms_spu (id, category_id, title, sub_title, badge, cover_image, description, highlights, sales_count, sort_order) VALUES
-- iPhone (101-106)
(101, 1, 'iPhone Duo', 'Apple 首款折叠屏旗舰，无折痕双屏与星光钛金属机身', '重磅新品', '/assets/products/iphone-duo.jpg', '展开即享平板级宽阔视野，折叠后纤薄贴合掌心。搭载全新旗舰仿生芯片与专业三摄系统，支持 5G 与全天候长续航。', '折叠双屏|星光钛金属|A20 Pro|iOS 27', 318, 10),
(102, 1, 'iPhone 18 Pro Max', '6.9 英寸超视网膜 XDR 屏，勃艮第酒红新配色', '新品首发', '/assets/products/iphone-pro.jpg', '航空级钛金属边框，专业级潜望长焦与视频拍摄能力，全新勃艮第酒红色与钛黑外观，国行全网通 5G。', '6.9英寸 XDR|勃艮第酒红|潜望长焦|5G', 842, 20),
(103, 1, 'iPhone 18 Pro', '6.3 英寸黄金手感 Pro 旗舰，极致性能与影像', '新品首发', '/assets/products/iphone-pro.jpg', '兼具单手握持舒适度与 Pro 级算力，支持 ProRes 视频录制与高速 USB-C 传输。', '6.3英寸 XDR|钛金属|专业三摄|iOS 27', 965, 30),
(104, 1, 'iPhone Air', '极致纤薄轻盈设计，大屏高刷与强劲续航兼得', '人气爆款', '/assets/products/iphone-pro.jpg', '前所未有的超薄一体化机身，轻若无物却具备全天候续航与旗舰级单摄计算摄影。', '超薄机身|轻盈手感|120Hz 高刷|全网通 5G', 612, 40),
(105, 1, 'iPhone 17', '多彩轻旗舰，青雾蓝配色与全天候电池续航', '官方热卖', '/assets/products/iphone-pro.jpg', '均衡全能主力机，支持 5G 双卡与超瓷晶面板，耐用更省心。', '青雾蓝色|超瓷晶面板|5G 双卡|iOS 27', 1240, 50),
(106, 1, 'iPhone 17e', '亲民全能入门新机，旗舰芯片下放', '超值之选', '/assets/products/iphone-pro.jpg', '以更亲民的价格畅享最新 iOS 27 生态与强劲芯片体验，日常流畅耐用。', '高性价比|5G 芯片|长续航|国行正品', 735, 60),

-- Mac (201-208)
(201, 2, 'MacBook Pro 14 英寸 (M6 芯片)', '全新 M6 芯片架构，Liquid Retina XDR 专业移动工作站', '新品首发', '/assets/products/macbook-pro.jpg', '面向开发者、视频剪辑师与 AI 创作者的全新 M6 芯片 MacBook Pro，静谧高效、续航惊人。', 'M6 芯片|14英寸 XDR|全天续航|macOS 27', 428, 70),
(202, 2, 'MacBook Pro (PROLED XDR 显示屏)', '突破性 PROLED XDR 顶级屏，极致色彩与算力旗舰', '专业旗舰', '/assets/products/macbook-pro.jpg', '配备双层串联 PROLED XDR 显示屏与 M6 Pro / Max 顶级算力，专业影像与本地大模型开发利器。', 'PROLED XDR|高配统一内存|专业雷雳接口', 186, 80),
(203, 2, 'MacBook Air (M5 芯片)', '13 / 15 英寸轻薄全能本，强势动力现来自 M5', '热销主力', '/assets/products/macbook-pro.jpg', '无风扇静音设计，铝金属一体化超薄机身，轻松驾驭办公、编码与创意设计。', 'M5 芯片|无风扇静音|13/15英寸|超长续航', 1105, 90),
(204, 2, 'MacBook Neo', '全新超值 Mac 笔记本，轻快顺滑开启 macOS 体验', '超值新品', '/assets/products/macbook-pro.jpg', '这个 Mac 好赞好超值。专为学生、日常办公与轻量创作打造，精致银色与午夜色可选。', '超值新品|轻薄便携|macOS 27|256G/512G', 920, 100),
(205, 2, 'Mac mini (M6 / M5 Pro 芯片)', '巴掌大的桌面 AI 性能小钢炮，前后端口全配齐', '新品首发', '/assets/products/mac-desktop.jpg', '紧凑方形铝合金机身，搭载 M6 或 M5 Pro 芯片，支持高速 Wi-Fi 与蓝牙 6，桌面开发部署神器。', 'M6 / M5 Pro|前后满血接口|Wi-Fi & 蓝牙6', 540, 110),
(206, 2, 'iMac (新款一体机)', '24 英寸 4.5K 视网膜显示屏，超薄多彩桌面美学', '新品首发', '/assets/products/mac-desktop.jpg', '一线极简桌面体验，内置高保真六扬声器与影棚级麦克风，开箱即用。', '4.5K 视网膜屏|超薄一体机|含妙控键鼠', 214, 120),
(207, 2, 'Mac Studio (新款)', '工作站级紧凑桌面主机，为极限 AI 与渲染而生', '专业旗舰', '/assets/products/mac-desktop.jpg', '澎湃多核 CPU/GPU 与超大统一内存带宽，从容应对 8K 剪辑、3D 渲染与本地大模型推理。', '旗舰工作站|超大统一内存|多屏输出', 132, 130),
(208, 2, 'Studio Display', '27 英寸 5K 视网膜专业显示器，原彩精准显色', '经典专业', '/assets/products/mac-desktop.jpg', '600 尼特亮度、P3 广色域、内置 1200 万像素人物居中摄像头与空间音频扬声器。', '27英寸 5K|600尼特|纳米纹理可选', 265, 140),

-- iPad (301-304)
(301, 3, 'iPad Pro (M5 芯片)', '超薄超精妙 OLED 屏，M5 芯片赋予终极平板性能', '旗舰平板', '/assets/products/ipad-pro.jpg', '配备 11 英寸与 13 英寸双层串联 OLED 屏，支持 Apple Pencil Pro 与全新铝金属妙控键盘。', 'M5 芯片|双层 OLED|支持 Pencil Pro|5G 可选', 489, 150),
(302, 3, 'iPad Air (M4 芯片)', '11 / 13 英寸双尺寸可选，强势动力现来自 M4', '热卖新品', '/assets/products/ipad-pro.jpg', '轻薄高颜值机身，深空灰、蓝、紫、星光四色可选，学习绘图娱乐样样拿手。', 'M4 芯片|11/13英寸|Liquid 视网膜屏', 780, 160),
(303, 3, 'iPad mini (新款)', '一手掌握的旗舰小钢炮，阅读笔记手游神机', '新品首发', '/assets/products/ipad-pro.jpg', '极致便携的 8.3 英寸全屏设计，支持 Apple Pencil Pro，随时随地记录灵感。', '8.3英寸便携|支持 Pencil Pro|午夜/星光色', 530, 170),
(304, 3, 'iPad (标准版)', '全面屏高性价比平板，128GB 起步更耐用', '经典热卖', '/assets/products/ipad-pro.jpg', '大屏网课、影音娱乐与日常轻办公的实用之选，128GB / 256GB / 512GB 多容量可选。', '128GB 起步|全面屏|高性价比', 1020, 180),

-- Apple Watch (401-403)
(401, 4, 'Apple Watch Ultra 4', '49mm 钛金属 5G 户外旗舰表，3000 尼特与 50 小时续航', '新品首发', '/assets/products/watch-ultra.jpg', '配备 S11 芯片、双频精准 GPS、100 米防水与 40 米深度计，硬核运动与全天候健康守护。', '49mm 钛金属|S11 芯片|5G 蜂窝|50小时续航', 392, 190),
(402, 4, 'Apple Watch Series 12', 'LTPO3 大屏 + S11 芯片，铝金属/钛金属/陶瓷三材质', '新品首发', '/assets/products/watch-ultra.jpg', '纤薄轻巧全天候视网膜显示屏，支持 5G 蜂窝、睡眠呼吸暂停提示与全面生命体征监测。', 'S11 芯片|LTPO3 屏|5G 支持|多材质表壳', 674, 200),
(403, 4, 'Apple Watch SE 3', 'S10 芯片与 5G 蜂窝可选，年轻人的第一块 Apple Watch', '超值热卖', '/assets/products/watch-ultra.jpg', '轻盈铝金属表壳，覆盖心率、睡眠评分、摔倒检测、车祸检测与 50 米游泳防水。', 'S10 芯片|50米防水|轻盈高性价比', 810, 210),

-- Vision Pro (501)
(501, 5, 'Apple Vision Pro (M5 芯片)', '全新 M5 芯片 + 双圈编织头带，空间计算新纪元', '空间旗舰', '/assets/products/vision-pro.jpg', '突破性双目超高分辨率 Micro-OLED 显示系统，M5 芯片驱动更流畅的 3D 影院、空间办公与沉浸交互体验。', 'M5 芯片|双圈编织头带|Micro-OLED|空间计算', 94, 220),

-- AirPods & Home (601-604)
(601, 6, 'AirPods Max 2', '包耳式旗舰头戴降噪耳机，全新配色与无损音质', '新品首发', '/assets/products/airpods-audio.jpg', '阳极氧化铝耳罩配记忆棉耳垫，全新一代计算音频主动降噪与个性化空间音频体验。', '包耳式旗舰|主动降噪|银色/红色/午夜色', 415, 230),
(602, 6, 'AirPods Pro 3', '入耳式主动降噪入主新声代，支持红色腕带特别款', '人气爆款', '/assets/products/airpods-audio.jpg', '更深度的降噪静谧感、自适应音频与防尘抗汗抗水设计，日常通勤与运动绝配。', '入耳式主动降噪|空间音频|USB-C 充电盒', 1420, 240),
(603, 6, 'AirPods 5', '半入耳舒适佩戴，全新主动降噪与无线充电盒可选', '新品首发', '/assets/products/airpods-audio.jpg', '经典半入耳轮廓升级声学架构，提供标准版与配无线充电盒版，续航持久开盖即连。', '半入耳舒适|新款声学|无线充电盒可选', 1180, 250),
(604, 6, 'HomePod mini 2', '360 度震撼空间音效，全新红色配色点亮桌面', '新品首发', '/assets/products/airpods-audio.jpg', '小巧球形声学设计，支持立体声配对与智能家居中枢控制，轻松融入现代家居。', '360度声场|智能家居中枢|红/白/午夜色', 520, 260),

-- Accessories (701-703)
(701, 7, 'AirTag (新款)', '扬声器音量提升 50%，精确查找范围扩大至 1.5 倍', '新品首发', '/assets/products/accessories.jpg', '挂在钥匙、背包或行李箱上，打开“查找”App 即可厘米级精确引导找回重要物品。', '精确查找 1.5x|单件/四件装/钥匙扣套装', 1560, 270),
(702, 7, 'iPhone 18 Pro 系列 MagSafe 官方保护壳', '科技织物 / 硅胶 / 透明三款原厂磁吸壳', '新品配件', '/assets/products/accessories.jpg', '严丝合缝贴合机身，内置精准 MagSafe 磁体，无线快充与磁吸配件一贴即合。', '原厂 MagSafe|勃艮第酒红/海军蓝/透明', 890, 280),
(703, 7, 'iPhone Duo 官方保护壳与带支架双面夹', '专为折叠屏 iPhone Duo 精密打造', '新品配件', '/assets/products/accessories.jpg', '纤薄轻盈包裹转轴与双屏边缘，双面夹版本自带多角度磁吸支架，观影办公更惬意。', '折叠屏专用|沙砾色/浅褐色支架款', 340, 290)
ON CONFLICT (id) DO NOTHING;

-- 3. SKUs (Official Price in RMB cents; Selling Price = Official * 110 / 100 = +10% exact)
WITH raw_skus(spu_id, sku_code, spec_label, spec_json, official_yuan, image_url, init_stock) AS (
    VALUES
    -- iPhone Duo (Official: 15999 / 17999 / 19999)
    (101, 'APL-IPDUO-256-SL', '星光白 · 256GB', '{"颜色":"星光白","容量":"256GB"}', 15999, '/assets/products/iphone-duo.jpg', 35),
    (101, 'APL-IPDUO-512-SL', '星光白 · 512GB', '{"颜色":"星光白","容量":"512GB"}', 17999, '/assets/products/iphone-duo.jpg', 25),
    (101, 'APL-IPDUO-1T-BK',  '深空钛黑 · 1TB', '{"颜色":"深空钛黑","容量":"1TB"}', 19999, '/assets/products/iphone-duo.jpg', 15),

    -- iPhone 18 Pro Max (Official: 10999 / 12999 / 14999)
    (102, 'APL-IP18PM-256-BG', '勃艮第酒红 · 256GB', '{"颜色":"勃艮第酒红","容量":"256GB"}', 10999, '/assets/products/iphone-pro.jpg', 60),
    (102, 'APL-IP18PM-512-BG', '勃艮第酒红 · 512GB', '{"颜色":"勃艮第酒红","容量":"512GB"}', 12999, '/assets/products/iphone-pro.jpg', 45),
    (102, 'APL-IP18PM-256-BK', '钛金属黑 · 256GB',   '{"颜色":"钛金属黑","容量":"256GB"}', 10999, '/assets/products/iphone-pro.jpg', 55),
    (102, 'APL-IP18PM-1T-BK',  '钛金属黑 · 1TB',     '{"颜色":"钛金属黑","容量":"1TB"}', 14999, '/assets/products/iphone-pro.jpg', 25),

    -- iPhone 18 Pro (Official: 9999 / 11999 / 13999)
    (103, 'APL-IP18P-256-BG', '勃艮第酒红 · 256GB', '{"颜色":"勃艮第酒红","容量":"256GB"}', 9999,  '/assets/products/iphone-pro.jpg', 80),
    (103, 'APL-IP18P-512-BG', '勃艮第酒红 · 512GB', '{"颜色":"勃艮第酒红","容量":"512GB"}', 11999, '/assets/products/iphone-pro.jpg', 50),
    (103, 'APL-IP18P-1T-TI',  '原色钛金属 · 1TB',   '{"颜色":"原色钛金属","容量":"1TB"}', 13999, '/assets/products/iphone-pro.jpg', 30),

    -- iPhone Air (Official: 7999 / 9999)
    (104, 'APL-IPAIR-256-SL', '星光银 · 256GB', '{"颜色":"星光银","容量":"256GB"}', 7999, '/assets/products/iphone-pro.jpg', 70),
    (104, 'APL-IPAIR-512-BK', '深空黑 · 512GB', '{"颜色":"深空黑","容量":"512GB"}', 9999, '/assets/products/iphone-pro.jpg', 40),

    -- iPhone 17 (Official: 5999 / 7999)
    (105, 'APL-IP17-256-MB', '青雾蓝色 · 256GB', '{"颜色":"青雾蓝色","容量":"256GB"}', 5999, '/assets/products/iphone-pro.jpg', 120),
    (105, 'APL-IP17-512-MB', '青雾蓝色 · 512GB', '{"颜色":"青雾蓝色","容量":"512GB"}', 7999, '/assets/products/iphone-pro.jpg', 80),
    (105, 'APL-IP17-256-MN', '午夜色 · 256GB',   '{"颜色":"午夜色","容量":"256GB"}', 5999, '/assets/products/iphone-pro.jpg', 100),

    -- iPhone 17e (Official: 4499 / 5499)
    (106, 'APL-IP17E-128-BK', '黑色 · 128GB', '{"颜色":"黑色","容量":"128GB"}', 4499, '/assets/products/iphone-pro.jpg', 150),
    (106, 'APL-IP17E-256-WH', '白色 · 256GB', '{"颜色":"白色","容量":"256GB"}', 5499, '/assets/products/iphone-pro.jpg', 110),

    -- MacBook Pro 14 M6 (Official: 15999 / 18999)
    (201, 'APL-MBP14-M6-16-512', '深空黑 · M6 16G+512GB', '{"外观":"深空黑","配置":"M6 16G+512GB"}', 15999, '/assets/products/macbook-pro.jpg', 40),
    (201, 'APL-MBP14-M6-24-1T',  '深空黑 · M6 24G+1TB',   '{"外观":"深空黑","配置":"M6 24G+1TB"}',   18999, '/assets/products/macbook-pro.jpg', 25),
    (201, 'APL-MBP14-M6-SL-512', '银色 · M6 16G+512GB',   '{"外观":"银色","配置":"M6 16G+512GB"}',   15999, '/assets/products/macbook-pro.jpg', 35),

    -- MacBook Pro PROLED XDR (Official: 22999 / 29999)
    (202, 'APL-MBP-PROLED-24-1T', '深空黑 · 24G+1TB PROLED XDR', '{"外观":"深空黑","配置":"24G+1TB PROLED XDR"}', 22999, '/assets/products/macbook-pro.jpg', 20),
    (202, 'APL-MBP-PROLED-48-2T', '深空黑 · 48G+2TB PROLED XDR', '{"外观":"深空黑","配置":"48G+2TB PROLED XDR"}', 29999, '/assets/products/macbook-pro.jpg', 12),

    -- MacBook Air M5 (Official: 9999 / 11499)
    (203, 'APL-MBA13-M5-16-512', '13 英寸 · M5 16G+512GB · 午夜色', '{"尺寸":"13英寸","配置":"M5 16G+512GB"}', 9999,  '/assets/products/macbook-pro.jpg', 90),
    (203, 'APL-MBA15-M5-16-512', '15 英寸 · M5 16G+512GB · 星光色', '{"尺寸":"15英寸","配置":"M5 16G+512GB"}', 11499, '/assets/products/macbook-pro.jpg', 75),

    -- MacBook Neo (Official: 5499 / 6999)
    (204, 'APL-MBNEO-256-SL', '银色 · 256GB',   '{"外观":"银色","存储":"256GB"}',   5499, '/assets/products/macbook-pro.jpg', 120),
    (204, 'APL-MBNEO-512-MN', '午夜色 · 512GB', '{"外观":"午夜色","存储":"512GB"}', 6999, '/assets/products/macbook-pro.jpg', 85),

    -- Mac mini M6 / M5 Pro (Official: 6999 / 10999)
    (205, 'APL-MMINI-M6-16-512',    'M6 芯片 · 16G+512GB',   '{"芯片":"M6","配置":"16G+512GB"}',   6999,  '/assets/products/mac-desktop.jpg', 65),
    (205, 'APL-MMINI-M5PRO-24-1T',  'M5 Pro 芯片 · 24G+1TB', '{"芯片":"M5 Pro","配置":"24G+1TB"}', 10999, '/assets/products/mac-desktop.jpg', 35),

    -- iMac (Official: 12499 / 14499)
    (206, 'APL-IMAC-16-512-SL', '银色 · 24英寸 4.5K · 16G+512GB', '{"外观":"银色","配置":"16G+512GB"}', 12499, '/assets/products/mac-desktop.jpg', 30),
    (206, 'APL-IMAC-24-1T-BL',  '蓝色 · 24英寸 4.5K · 24G+1TB',   '{"外观":"蓝色","配置":"24G+1TB"}',   14499, '/assets/products/mac-desktop.jpg', 20),

    -- Mac Studio (Official: 19999 / 34999)
    (207, 'APL-MSTUDIO-36-1T',  '标准版 · 36G+1TB',  '{"配置":"36G+1TB"}',  19999, '/assets/products/mac-desktop.jpg', 18),
    (207, 'APL-MSTUDIO-128-2T', 'Ultra 版 · 128G+2TB', '{"配置":"128G+2TB"}', 34999, '/assets/products/mac-desktop.jpg', 8),

    -- Studio Display (Official: 11999 / 13999)
    (208, 'APL-SDISP-STD',  '27 英寸 5K · 标准玻璃',     '{"玻璃":"标准玻璃"}',     11999, '/assets/products/mac-desktop.jpg', 25),
    (208, 'APL-SDISP-NANO', '27 英寸 5K · 纳米纹理玻璃', '{"玻璃":"纳米纹理玻璃"}', 13999, '/assets/products/mac-desktop.jpg', 15),

    -- iPad Pro M5 (Official: 10799 / 12499 / 15899 / 20099)
    (301, 'APL-IPADP-M5-256-BK', '深空黑 · M5 12G+256GB', '{"颜色":"深空黑","配置":"256GB"}', 10799, '/assets/products/ipad-pro.jpg', 50),
    (301, 'APL-IPADP-M5-512-BK', '深空黑 · M5 12G+512GB', '{"颜色":"深空黑","配置":"512GB"}', 12499, '/assets/products/ipad-pro.jpg', 40),
    (301, 'APL-IPADP-M5-1T-SL',  '银色 · M5 16G+1TB',     '{"颜色":"银色","配置":"1TB"}',     15899, '/assets/products/ipad-pro.jpg', 20),
    (301, 'APL-IPADP-M5-2T-BK',  '深空黑 · M5 16G+2TB',   '{"颜色":"深空黑","配置":"2TB"}',   20099, '/assets/products/ipad-pro.jpg', 10),

    -- iPad Air M4 (Official: 5999 / 7499)
    (302, 'APL-IPADA-11-128-BL', '11 英寸 · 蓝色 · M4 128GB',   '{"尺寸":"11英寸","容量":"128GB"}', 5999, '/assets/products/ipad-pro.jpg', 90),
    (302, 'APL-IPADA-13-256-SG', '13 英寸 · 深空灰 · M4 256GB', '{"尺寸":"13英寸","容量":"256GB"}', 7499, '/assets/products/ipad-pro.jpg', 60),

    -- iPad mini (Official: 5499 / 6499)
    (303, 'APL-IPADM-128-MN', '午夜色 · 128GB', '{"颜色":"午夜色","容量":"128GB"}', 5499, '/assets/products/ipad-pro.jpg', 75),
    (303, 'APL-IPADM-256-SL', '星光色 · 256GB', '{"颜色":"星光色","容量":"256GB"}', 6499, '/assets/products/ipad-pro.jpg', 50),

    -- iPad (Official: 3799 / 4299 / 5999)
    (304, 'APL-IPAD-128-SL', '银色 · 128GB', '{"颜色":"银色","容量":"128GB"}', 3799, '/assets/products/ipad-pro.jpg', 140),
    (304, 'APL-IPAD-256-BL', '蓝色 · 256GB', '{"颜色":"蓝色","容量":"256GB"}', 4299, '/assets/products/ipad-pro.jpg', 100),
    (304, 'APL-IPAD-512-SL', '银色 · 512GB', '{"颜色":"银色","容量":"512GB"}', 5999, '/assets/products/ipad-pro.jpg', 55),

    -- Apple Watch Ultra 4 (Official: 6499)
    (401, 'APL-AWU4-49-BK-TR', '49mm 黑色钛金属 · 野径回环表带', '{"表壳":"黑色钛金属","表带":"野径回环"}', 6499, '/assets/products/watch-ultra.jpg', 45),
    (401, 'APL-AWU4-49-TI-OC', '49mm 原色钛金属 · 海洋表带',     '{"表壳":"原色钛金属","表带":"海洋表带"}', 6499, '/assets/products/watch-ultra.jpg', 40),

    -- Apple Watch Series 12 (Official: 2999 / 5799 / 7499)
    (402, 'APL-AWS12-42-AL', '42mm 铝金属 · GPS 版',           '{"表壳":"铝金属","网络":"GPS"}',     2999, '/assets/products/watch-ultra.jpg', 110),
    (402, 'APL-AWS12-46-TI', '46mm 钛金属 · GPS + 5G 蜂窝',    '{"表壳":"钛金属","网络":"GPS+5G"}',  5799, '/assets/products/watch-ultra.jpg', 45),
    (402, 'APL-AWS12-46-CE', '46mm 精密陶瓷 · GPS + 5G 蜂窝',  '{"表壳":"精密陶瓷","网络":"GPS+5G"}', 7499, '/assets/products/watch-ultra.jpg', 20),

    -- Apple Watch SE 3 (Official: 1999 / 2399)
    (403, 'APL-AWSE3-40-GPS', '40mm 铝金属 · GPS 版',        '{"尺寸":"40mm","网络":"GPS"}',    1999, '/assets/products/watch-ultra.jpg', 130),
    (403, 'APL-AWSE3-44-5G',  '44mm 铝金属 · GPS + 5G 蜂窝', '{"尺寸":"44mm","网络":"GPS+5G"}', 2399, '/assets/products/watch-ultra.jpg', 85),

    -- Apple Vision Pro M5 (Official: 31999 / 33499 / 34999)
    (501, 'APL-AVP-M5-256', 'M5 芯片 · 256GB · 双圈编织头带', '{"容量":"256GB"}', 31999, '/assets/products/vision-pro.jpg', 15),
    (501, 'APL-AVP-M5-512', 'M5 芯片 · 512GB · 双圈编织头带', '{"容量":"512GB"}', 33499, '/assets/products/vision-pro.jpg', 10),
    (501, 'APL-AVP-M5-1T',  'M5 芯片 · 1TB · 双圈编织头带',   '{"容量":"1TB"}',   34999, '/assets/products/vision-pro.jpg', 6),

    -- AirPods Max 2 (Official: 3999)
    (601, 'APL-APM2-SL', '银色 · USB-C 旗舰版', '{"颜色":"银色"}', 3999, '/assets/products/airpods-audio.jpg', 60),
    (601, 'APL-APM2-RD', '特别红色 · USB-C 旗舰版', '{"颜色":"红色"}', 3999, '/assets/products/airpods-audio.jpg', 40),

    -- AirPods Pro 3 (Official: 1899 / 2049)
    (602, 'APL-APP3-STD', '经典白 · 标准版',         '{"版本":"标准版"}',     1899, '/assets/products/airpods-audio.jpg', 200),
    (602, 'APL-APP3-RED', '经典白 · 配红色腕带特别款', '{"版本":"红色腕带款"}', 2049, '/assets/products/airpods-audio.jpg', 110),

    -- AirPods 5 (Official: 999 / 1149)
    (603, 'APL-AP5-STD', '标准版 · USB-C 充电盒',     '{"版本":"标准版"}',       999,  '/assets/products/airpods-audio.jpg', 220),
    (603, 'APL-AP5-WLC', '高配版 · 配无线充电盒',     '{"版本":"无线充电盒版"}', 1149, '/assets/products/airpods-audio.jpg', 160),

    -- HomePod mini 2 (Official: 1099)
    (604, 'APL-HPM2-RD', '特别红色 · 新款', '{"颜色":"红色"}',   1099, '/assets/products/airpods-audio.jpg', 90),
    (604, 'APL-HPM2-MN', '午夜色 · 新款',   '{"颜色":"午夜色"}', 1099, '/assets/products/airpods-audio.jpg', 90),

    -- Accessories (Official: 249 / 849 / 499 / 449 / 399 / 599 / 999)
    (701, 'APL-ATAG-1P',     'AirTag 新款 · 单件装',       '{"规格":"单件装"}',         249, '/assets/products/accessories.jpg', 300),
    (701, 'APL-ATAG-4P',     'AirTag 新款 · 四件装',       '{"规格":"四件装"}',         849, '/assets/products/accessories.jpg', 150),
    (701, 'APL-ATAG-KEY-RD', 'AirTag + 红色精织斜纹钥匙扣', '{"规格":"配红色钥匙扣"}',   499, '/assets/products/accessories.jpg', 120),
    (702, 'APL-CASE-18P-WF', 'iPhone 18 Pro · 勃艮第酒红科技织物壳', '{"款式":"科技织物壳"}', 449, '/assets/products/accessories.jpg', 200),
    (702, 'APL-CASE-18P-SI', 'iPhone 18 Pro Max · 海军蓝硅胶壳',     '{"款式":"硅胶保护壳"}', 399, '/assets/products/accessories.jpg', 200),
    (703, 'APL-CASE-DUO-SD', 'iPhone Duo 专用保护壳 · 沙砾色',       '{"款式":"轻薄保护壳"}', 599, '/assets/products/accessories.jpg', 100),
    (703, 'APL-CASE-DUO-FL', 'iPhone Duo 带支架双面夹 · 浅褐色',     '{"款式":"带支架双面夹"}', 999, '/assets/products/accessories.jpg', 80)
)
INSERT INTO pms_sku (spu_id, sku_code, spec_label, spec_json, official_price, price, image_url, status)
SELECT
    spu_id,
    sku_code,
    spec_label,
    spec_json,
    official_yuan * 100,
    CAST(ROUND(official_yuan * 100 * 1.10) AS BIGINT),
    image_url,
    'ON_SALE'
FROM raw_skus
ON CONFLICT (sku_code) DO NOTHING;

-- 4. Initialize Stock for all seeded SKUs
INSERT INTO inv_sku_stock (sku_id, warehouse_id, total_stock, locked_stock, version)
SELECT s.id, 1,
       CASE
           WHEN s.official_price >= 2000000 THEN 15
           WHEN s.official_price >= 1000000 THEN 45
           WHEN s.official_price >= 500000  THEN 80
           ELSE 160
       END,
       0, 0
FROM pms_sku s
ON CONFLICT (sku_id, warehouse_id) DO NOTHING;

-- 5. Sync min_price & official_min_price on all SPUs
UPDATE pms_spu spu
SET min_price = sub.min_p,
    official_min_price = sub.min_off
FROM (
    SELECT spu_id, MIN(price) AS min_p, MIN(official_price) AS min_off
    FROM pms_sku
    WHERE status = 'ON_SALE'
    GROUP BY spu_id
) sub
WHERE spu.id = sub.spu_id;

-- 6. Seed 3 Launch Coupons (for demonstrating exact proportional discount allocation!)
INSERT INTO mkt_coupon_template (id, name, description, min_threshold, discount_amount, total_count, claimed_count, valid_until, status) VALUES
(1, '首发尝鲜立减券',   '全场满 ¥5,000 立减 ¥200（自动按 SKU 比例分摊）',  500000,  20000, 1000, 0, NOW() + INTERVAL '180 days', 'ACTIVE'),
(2, '旗舰机型专享券',   '全场满 ¥10,000 立减 ¥500（自动按 SKU 比例分摊）', 1000000, 50000, 500,  0, NOW() + INTERVAL '180 days', 'ACTIVE'),
(3, '苹果全家桶礼遇券', '全场满 ¥25,000 立减 ¥1,500（支持部分退款精准核退）', 2500000, 150000, 200, 0, NOW() + INTERVAL '180 days', 'ACTIVE')
ON CONFLICT (id) DO NOTHING;

-- Reset sequences after explicit IDs
SELECT setval('pms_category_id_seq', COALESCE((SELECT MAX(id) FROM pms_category), 1));
SELECT setval('pms_spu_id_seq', COALESCE((SELECT MAX(id) FROM pms_spu), 1));
SELECT setval('mkt_coupon_template_id_seq', COALESCE((SELECT MAX(id) FROM mkt_coupon_template), 1));
