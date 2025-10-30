Author: qinwenxuan <qinwenxuan@zj.tech>
Date:   Tue Mar 28 11:09:19 2023 +0800

    refactor(v0.0.1): 调整SensitiveAnnotationIntrospector名称
    
    SensitiveAnnotationIntrospector名称改为BoosterAnnotationIntrospector名称

Author: qinwenxuan <qinwenxuan@zj.tech>
Date:   Tue Mar 28 11:05:28 2023 +0800

    fix(v0.0.1): 修复JsonFormat注解失效BUG
    
    该BUG曾导致:
    JSON序列化的时候JsonFormat注解失效;
    JSON序列化的时候时区失效
    原因是SensitiveSerialize继承NopAnnotationIntrospector导致其他注解失效

Author: qinwenxuan <qinwenxuan@zj.tech>
Date:   Tue Mar 28 10:56:49 2023 +0800

    build(v0.0.1): 调整booster-testing依赖
    
    booster-web-dependencies引入booster-testing依赖
    booster-testing引入spring-boot-starter-test改scope为compile

Author: qinwenxuan <qinwenxuan@zj.tech>
Date:   Tue Mar 28 10:50:10 2023 +0800

    feat(v0.0.1): 新增日期常量
    
    提取时区常量到日期常量

Author: qinwenxuan <qinwenxuan@zj.tech>
Date:   Mon Mar 27 15:12:25 2023 +0800

    docs(v0.0.1): 调整项目结构文档
    
    新增booster-web-dependencies

Author: qinwenxuan <qinwenxuan@zj.tech>
Date:   Mon Mar 27 14:33:12 2023 +0800

    feat: 调整MybatisPlusConfiguration配置注入

Author: qinwenxuan <qinwenxuan@zj.tech>
Date:   Mon Mar 27 14:32:51 2023 +0800

    feat: 调整booster-web-dependencies&&booster各种starter打包

Author: qinwenxuan <qinwenxuan@zj.tech>
Date:   Fri Mar 24 16:47:43 2023 +0800

    feat: 调整初始化条件

Author: qinwenxuan <qinwenxuan@zj.tech>
Date:   Fri Mar 24 10:23:37 2023 +0800

    doc: 调整结构说明文件

Author: qinwenxuan <qinwenxuan@zj.tech>
Date:   Fri Mar 24 10:22:10 2023 +0800

    refactor: 调整包名

Author: qinwenxuan <qinwenxuan@zj.tech>
Date:   Fri Mar 24 10:19:19 2023 +0800

    build: 调整依赖scope

Author: qinwenxuan <qinwenxuan@zj.tech>
Date:   Fri Mar 24 10:17:22 2023 +0800

    feat: 迁移sequence模块

Author: qinwenxuan <qinwenxuan@zj.tech>
Date:   Wed Mar 22 11:32:07 2023 +0800

    doc: 调整项目结构文档

Author: qinwenxuan <qinwenxuan@zj.tech>
Date:   Wed Mar 22 11:28:23 2023 +0800

    doc: 新增项目结构文档

Author: qinwenxuan <qinwenxuan@zj.tech>
Date:   Wed Mar 22 11:26:45 2023 +0800

    build: 调整mybatis日志依赖

Author: qinwenxuan <qinwenxuan@zj.tech>
Date:   Wed Mar 22 11:24:54 2023 +0800

    feat: 迁移Feign相关代码

Author: qinwenxuan <qinwenxuan@zj.tech>
Date:   Wed Mar 22 10:17:21 2023 +0800

    feat: 迁移Redis相关代码

Author: qinwenxuan <qinwenxuan@zj.tech>
Date:   Tue Mar 21 17:33:58 2023 +0800

    build: 调整starter

Author: qinwenxuan <qinwenxuan@zj.tech>
Date:   Tue Mar 21 17:29:07 2023 +0800

    feat: 迁移mybatis代码

Author: qinwenxuan <qinwenxuan@zj.tech>
Date:   Mon Mar 20 18:04:43 2023 +0800

    feat: 新增threading模块

Author: qinwenxuan <qinwenxuan@zj.tech>
Date:   Fri Mar 17 15:26:54 2023 +0800

    build: 调整单元测试依赖

Author: qinwenxuan <qinwenxuan@zj.tech>
Date:   Fri Mar 17 15:21:29 2023 +0800

    feat: 迁移core代码

Author: qinwenxuan <qinwenxuan@zj.tech>
Date:   Wed Mar 15 15:58:12 2023 +0800

    build: 调整项目依赖

Author: qinwenxuan <qinwenxuan@zj.tech>
Date:   Tue Mar 14 18:46:44 2023 +0800

    build: 初始化项目结构

Author: 覃康 <qinkang@zj.tech>
Date:   Fri Aug 12 08:16:18 2022 +0000

    Update README.md

Author: 覃康 <qinkang@zj.tech>
Date:   Fri Aug 12 07:59:03 2022 +0000

    Update README.md

Author: 覃康 <qinkang@zj.tech>
Date:   Fri Aug 12 07:55:46 2022 +0000

    Initial commit
