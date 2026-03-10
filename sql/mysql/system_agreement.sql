-- ----------------------------
-- 系统协议表（软件许可及服务协议、隐私政策）
-- ----------------------------
DROP TABLE IF EXISTS `system_agreement`;
CREATE TABLE `system_agreement` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `type` varchar(32) NOT NULL COMMENT '协议类型（software_agreement 软件许可及服务协议，privacy_policy 隐私政策）',
  `title` varchar(100) NOT NULL COMMENT '协议标题',
  `content` text NOT NULL COMMENT '协议内容（支持富文本 HTML）',
  `version` varchar(32) NULL DEFAULT '1.0' COMMENT '版本号',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_type_tenant` (`type`, `tenant_id`) USING BTREE COMMENT '同一租户下协议类型唯一'
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '系统协议表';

-- ----------------------------
-- Records of system_agreement
-- ----------------------------
BEGIN;
INSERT INTO `system_agreement` (`id`, `type`, `title`, `content`, `version`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`) VALUES
(1, 'software_agreement', '软件许可及服务协议', '<h2>软件许可及服务协议</h2>
<p><strong>更新日期：</strong>2025年2月</p>
<p><strong>生效日期：</strong>2025年2月</p>
<p>欢迎您使用本软件及相关服务！在使用前，请您务必仔细阅读并充分理解本协议的全部内容。您使用本软件即视为已阅读、理解并同意接受本协议的全部条款约束。</p>

<h3>一、协议的接受与修改</h3>
<p>1.1 本协议是您与本软件运营方之间关于使用本软件及服务所订立的权利义务的约定。</p>
<p>1.2 您点击「同意」、下载、安装、注册、登录、使用本软件或接受本软件提供的服务，即视为您已阅读并同意接受本协议的全部内容。</p>
<p>1.3 我们有权根据需要单方修改本协议条款，修改后的协议将在软件内或官网公示，公示后即生效。若您继续使用本软件，则视为您已接受修改后的协议；若您不同意修改内容，请停止使用本软件。</p>

<h3>二、软件的许可与使用</h3>
<p>2.1 我们授予您一项个人的、不可转让的、非排他性的、有限的许可，允许您在使用期限内按照本协议约定使用本软件及服务。</p>
<p>2.2 您承诺仅出于合法目的使用本软件，不得用于任何违法、侵害他人合法权益或违反公序良俗的活动。</p>
<p>2.3 您不得对本软件进行反编译、逆向工程、分解、修改、创作衍生作品，或以其他方式试图获取软件的源代码。</p>
<p>2.4 未经我们书面同意，您不得将本软件或服务出租、出借、转让、 sublicense 或提供给任何第三方使用。</p>

<h3>三、用户账号与安全</h3>
<p>3.1 您可能需要注册账号以使用本软件的全部或部分功能。您应当提供真实、准确、完整的信息，并对所提供信息的合法性负责。</p>
<p>3.2 您应妥善保管账号及密码，对在该账号下发生的所有活动承担责任。如发现账号被盗用或存在安全漏洞，请立即通知我们。</p>
<p>3.3 我们有权在合理认为账号存在违规或安全风险时，采取限制、冻结或注销账号等措施。</p>

<h3>四、用户行为规范</h3>
<p>4.1 您在使用本软件时，应遵守中华人民共和国相关法律法规及您所在国家/地区法律的有关规定。</p>
<p>4.2 您不得利用本软件从事以下行为：传播违法违规信息、侵犯他人知识产权或隐私、发布虚假信息、干扰或破坏我们的系统或网络、传播病毒或恶意代码、进行欺诈或不当营销等。</p>
<p>4.3 如因您的违规行为导致任何第三方或我们遭受损失，您应承担全部法律责任并赔偿损失。</p>

<h3>五、知识产权</h3>
<p>5.1 本软件及相关服务中的所有内容（包括但不限于文字、图片、图标、界面设计、数据、软件等）的知识产权均归我们或相关权利人所有。</p>
<p>5.2 除本协议明确授权外，您不得以任何方式使用我们的商标、商号、 logo 及其他知识产权。</p>

<h3>六、隐私保护</h3>
<p>6.1 我们重视用户隐私。关于我们如何收集、使用、存储及保护您的个人信息，请参阅我们的《隐私政策》。</p>
<p>6.2 您使用本软件即表示您已阅读并同意我们的《隐私政策》。</p>

<h3>七、免责声明与责任限制</h3>
<p>7.1 本软件及服务按「现状」和「现有」基础提供，我们不对其作任何明示或暗示的保证。</p>
<p>7.2 在法律允许的最大范围内，我们不就因使用或无法使用本软件所导致的任何直接、间接、附带、特殊或后果性损失承担责任。</p>
<p>7.3 因不可抗力、第三方原因或您自身原因导致的服务中断、数据丢失等，我们不承担责任。</p>

<h3>八、协议的终止</h3>
<p>8.1 您可随时停止使用本软件并注销账号。我们也可在您违反本协议或法律法规时，单方终止向您提供全部或部分服务。</p>
<p>8.2 协议终止后，您使用本软件的权利立即终止，我们有权删除您的账号及相关数据。</p>

<h3>九、法律适用与争议解决</h3>
<p>9.1 本协议的订立、效力、执行及解释均适用中华人民共和国法律（不包括冲突法规则）。</p>
<p>9.2 因本协议产生的争议，双方应友好协商解决；协商不成的，任何一方均可向我们有住所地的人民法院提起诉讼。</p>

<h3>十、其他</h3>
<p>10.1 本协议的任何条款无效或不可执行，不影响其余条款的效力。</p>
<p>10.2 如您对本协议有疑问，请通过我们在软件内公示的联系方式与我们联系。</p>
<p>感谢您选择使用本软件！</p>', '1.0', 'admin', NOW(), 'admin', NOW(), b'0', 1),
(2, 'privacy_policy', '隐私政策', '<h2>隐私政策</h2>
<p><strong>更新日期：</strong>2025年2月</p>
<p><strong>生效日期：</strong>2025年2月</p>
<p>我们非常重视您的隐私保护。本隐私政策旨在向您说明我们如何收集、使用、存储、共享及保护您的个人信息，以及您享有的相关权利。请您在使用我们的产品或服务前，仔细阅读并充分理解本政策。</p>

<h3>一、我们收集的信息</h3>
<p><strong>1.1 您主动提供的信息</strong></p>
<p>当您注册账号、完善资料、使用特定功能或与我们联系时，我们可能收集：</p>
<ul>
<li>账号信息：手机号、电子邮箱、用户名、密码等；</li>
<li>身份信息：姓名、身份证号（如涉及实名认证）；</li>
<li>工作信息：部门、岗位、工号等（如涉及企业/组织内使用）；</li>
<li>您主动上传或填写的内容，如头像、备注、工作记录等。</li>
</ul>
<p><strong>1.2 我们自动收集的信息</strong></p>
<p>在您使用服务过程中，我们可能自动收集：</p>
<ul>
<li>设备信息：设备型号、操作系统版本、设备标识符、屏幕分辨率等；</li>
<li>日志信息：访问时间、使用时长、点击记录、崩溃日志等；</li>
<li>位置信息：在您授权的前提下，用于打卡、考勤等功能的地理位置；</li>
<li>网络信息：IP 地址、网络类型、运营商等。</li>
</ul>
<p><strong>1.3 经您授权的第三方信息</strong></p>
<p>如您通过第三方账号登录或授权我们获取第三方平台信息，我们将在您授权范围内收集相关信息。</p>

<h3>二、我们如何使用信息</h3>
<p>2.1 我们收集的信息将用于以下目的：</p>
<ul>
<li>向您提供、维护、改进我们的产品与服务；</li>
<li>进行身份验证、账号安全与风险管理；</li>
<li>实现考勤、审批、消息通知等功能；</li>
<li>开展数据分析与统计，以改进产品体验和服务质量；</li>
<li>向您发送服务公告、安全提醒等重要通知；</li>
<li>遵守法律法规要求，履行法定义务。</li>
</ul>
<p>2.2 若我们将您的个人信息用于本政策未载明的其他用途，我们会事先征得您的同意。</p>

<h3>三、信息的共享、转让与公开披露</h3>
<p>3.1 我们不会与第三方共享您的个人信息，除非：</p>
<ul>
<li>获得您的明确同意；</li>
<li>为履行法定义务或配合监管、司法机关要求；</li>
<li>为完成合并、收购、重组等情形下的必要转移；</li>
<li>与我们的关联方、授权服务提供商共享（我们会要求其严格遵守保密义务）。</li>
</ul>
<p>3.2 我们不会将您的个人信息转让给任何公司、组织或个人，但法律另有规定或另行获得您同意的除外。</p>
<p>3.3 我们不会公开披露您的个人信息，除非获得您同意或基于法律法规、诉讼、政府要求。</p>

<h3>四、信息的存储与保护</h3>
<p>4.1 我们在中华人民共和国境内存储您的个人信息；若需向境外传输，我们会遵守相关法律法规并采取必要的安全措施。</p>
<p>4.2 我们采取合理的技术和管理措施（如加密、访问控制、安全审计等）保护您的个人信息安全。</p>
<p>4.3 若发生个人信息泄露等安全事件，我们将依法履行通知、报告义务，并采取补救措施。</p>

<h3>五、您的权利</h3>
<p>根据相关法律法规，您享有以下权利：</p>
<ul>
<li><strong>查询与更正：</strong>您有权查询、更正您的个人信息，可在应用内「个人中心」「账号与安全」等处进行操作；</li>
<li><strong>删除：</strong>在法定或约定情形下，您有权要求我们删除您的个人信息；</li>
<li><strong>撤回同意：</strong>您可通过关闭相关权限或注销账号等方式撤回此前对个人信息处理的同意；</li>
<li><strong>注销账号：</strong>您可申请注销账号，我们将按要求删除或匿名化您的个人信息。</li>
</ul>
<p>您可通过应用内设置或联系我们行使上述权利。我们将在合理期限内响应您的请求。</p>

<h3>六、Cookies 及类似技术</h3>
<p>我们及合作伙伴可能使用 Cookies、本地存储等同类技术收集设备与使用信息，以提供更好的服务体验。您可通过设备或浏览器的设置管理这些技术。</p>

<h3>七、未成年人保护</h3>
<p>我们的产品与服务主要面向成年人。若您为未成年人的监护人，发现我们在未获同意的情况下收集了未成年人个人信息，请及时联系我们，我们将尽快删除相关数据。</p>

<h3>八、本政策的更新</h3>
<p>我们可能会适时修订本隐私政策。修订后的政策将在应用内或官网公示，重大变更我们会通过显著方式通知您。若您继续使用我们的服务，即表示您接受更新后的政策。</p>

<h3>九、联系我们</h3>
<p>如您对本隐私政策或您的个人信息处理有任何疑问、意见或建议，请通过我们在应用内公示的联系方式或以下渠道与我们联系：</p>
<ul>
<li>应用内「设置」-「帮助与反馈」；</li>
<li>发送邮件至隐私联系邮箱（具体以应用内公示为准）。</li>
</ul>
<p>我们将在 15 个工作日内回复您的请求。</p>
<p>感谢您对我们的信任与支持！</p>', '1.0', 'admin', NOW(), 'admin', NOW(), b'0', 1);
COMMIT;

-- ----------------------------
-- 协议管理菜单（挂到 消息中心 2739 下）
-- 使用 ID 2820-2824 避免与主库已有菜单（2750 等）冲突
-- ----------------------------
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES (2820, '协议管理', '', 2, 5, 2739, 'agreement', 'ep:document', 'system/agreement/index', 'SystemAgreement', 0, b'1', b'1', b'1', 'sys.menu.agreement', 'admin', NOW(), 'admin', NOW(), b'0');
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES (2821, '协议查询', 'system:agreement:query', 3, 1, 2820, '', '', '', NULL, 0, b'1', b'1', b'1', NULL, 'admin', NOW(), 'admin', NOW(), b'0');
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES (2822, '协议新增', 'system:agreement:create', 3, 2, 2820, '', '', '', NULL, 0, b'1', b'1', b'1', NULL, 'admin', NOW(), 'admin', NOW(), b'0');
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES (2823, '协议修改', 'system:agreement:update', 3, 3, 2820, '', '', '', NULL, 0, b'1', b'1', b'1', NULL, 'admin', NOW(), 'admin', NOW(), b'0');
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES (2824, '协议删除', 'system:agreement:delete', 3, 4, 2820, '', '', '', NULL, 0, b'1', b'1', b'1', NULL, 'admin', NOW(), 'admin', NOW(), b'0');
