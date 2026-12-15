# 基于SpringBoot+Vue的窗帘定制化与管理

**项目编号** `A-183`  
**技术栈** SpringBoot / Vue

需要源码、SQL 或配套资料，请通过[领取说明](https://github.com/shiyecoder/project-showcase/blob/main/GET-PROJECT.md)里的微信或抖音联系，发送「领取项目 A-183，基于SpringBoot+Vue的窗帘定制化与管理」。具体材料以回复为准。

## 项目简介

本系统是一款基于SpringBoot框架的窗帘定制化与管理平台，结合Vue3前端框架和MySQL数据库，为用户提供个性化窗帘定制服务，同时实现从生产、库存到订单管理的全过程智能化管理。

为管理员提供用户、商品、订单、角色、Announcement、分类等后台管理能力，保证基础数据可维护、业务记录可追溯。

#### 适用角色

- **管理员（admin）**　系统最高权限，管理所有模块，包括系统管理、窗帘管理、订单管理、生产管理、库存管理等。
- **客户（customer）**　浏览窗帘产品，选择款式/材质/尺寸进行定制，提交订单，查看订单进度。

#### 核心功能

登录后根据角色动态加载菜单。

新增分类（名称、描述、图片上传、排序）。

新增产品（名称、分类、面料材质、描述、图片上传、基础价格、尺寸范围、风格）。

新增材质（名称、描述、图片上传、每米价格、颜色、质地、库存数量）。

**订单管理模块**

- 修改订单状态（待确认→已确认→生产中→已完成/已取消）。
- 搜索订单（按订单号、状态、客户名称）。
- **客户端**　创建定制订单（选择产品、材质、填写尺寸、数量、收货信息）。

**生产管理模块**

创建生产任务（关联订单、分配负责人）。更新生产进度（待生产→生产中→已完成/已暂停）。质量检查标记（未检查/合格/不合格）。搜索任务（按任务编号、状态、负责人）。

**库存管理模块**

新增库存项（物品名称、类型-原材料/成品、分类、数量、单位、最低库存、仓库位置）。库存预警（当前库存低于最低库存阈值）。

搜索用户（按用户名、手机号、状态）。

**菜单管理**

新增菜单（菜单名、父级、路径、组件、图标、排序、类型）。菜单管理选项在菜单树中隐藏。

**个人信息模块**

修改个人信息（昵称、手机、邮箱、性别）。上传头像（上传后右上角同步显示）。

- **界面采用经典后台三栏结构**　顶部栏（系统名称 + 当前用户 + 退出） + 左侧菜单（按模块折叠） + 右侧内容区（路由视图）。菜单项与路由表一一对应，登录后按角色加载。

- **展示列**　产品名称 / 分类ID / 默认材质ID / 产品描述 / 产品图片 / 基础价格 / 最小宽度(米) / 最大宽度(米)。

- **展示列**　订单编号 / 用户ID / 产品ID / 材质ID / 定制宽度(米) / 定制高度(米) / 数量 / 单价。

**界面设计原则**

- **布局**　管理端固定侧边栏 + 自适应内容区。小程序单列纵向滚动，底部 tabBar 不超过 5 项。
- **适配**　管理端最小宽度 1280px。小程序适配 iPhone 与主流安卓机型安全区。

该模块的接口由框架路由直接映射到处理函数，核心逻辑集中在服务端对数据表的读写与参数校验上。请求参数与返回结构遵循第 2 章 3.4 节的统一约定。

**安全设计**

- **认证机制**　登录成功后签发 Token，后续请求在请求头携带。服务端拦截器统一校验。
- **越权防护**　查询与修改操作均带当前登录用户 ID 作为条件，防止通过改 URL 参数访问他人数据。

- **静态资源**　图片统一存放于 uploads / static 目录，由服务端直接返回，避免重复读写数据库。

#### 系统设计

请求自上而下穿过各层，返回值再自下而上封装。跨域、登录态校验等横切逻辑放在拦截器 / 中间件中统一处理，避免在每个接口里重复编写。

## 界面截图

[![演示视频 00:10](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-183/01.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-183/01.jpg)
[![演示视频 00:12](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-183/02.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-183/02.jpg)

[![演示视频 00:35](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-183/03.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-183/03.jpg)
[![演示视频 00:53](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-183/04.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-183/04.jpg)

[![演示视频 01:13](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-183/05.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-183/05.jpg)
[![演示视频 01:33](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-183/06.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-183/06.jpg)

[![订单状态流转图](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-183/07.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-183/07.jpg)
[![项目界面 8](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-183/08.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-183/08.jpg)

[![项目界面 9](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-183/09.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-183/09.jpg)
[![项目界面 10](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-183/10.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-183/10.jpg)

图片来自项目原始截图、演示视频截帧、项目文档中的界面图。

### 演示视频

原项目包含演示视频。联系时发送「领取项目 A-183」，可一并询问对应视频。

[返回项目总目录](https://github.com/shiyecoder/project-showcase)
