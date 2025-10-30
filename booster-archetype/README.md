# booster-archetype

### booster-archetype是什么
`booster-archetype`是自定义的`maven-archetype`，通过使用`mvn archetype:generate`可以生成满足我们项目需求的工程模板，提高开发效率的同时可以统一团队内的项目结构风格

### 开发环境  
- maven3.6.1
- jdk11
- IntelliJ IDEA 2019

### 修改方法

```
booster-archetype/src/main/resources/archetype-resources/__rootArtifactId__-sdk/pom.xml
```


```
booster-archetype/src/main/resources/archetype-resources/__rootArtifactId__-service/pom.xml
```


```
booster-archetype/src/main/resources/archetype-resources/pom.xml
```

### 安装
```
mvn deploy
```

## 生成

### Linux/Mac
```
例子：生成2个模块的demo项目
mvn archetype:generate \
       -DgroupId=com.zjkj.scf \
       -DartifactId=demo \
       -Dpackage=com.zjkj.scf.demo \
       -DarchetypeGroupId=com.zjkj.booster \
       -DarchetypeArtifactId=booster-archetype2 \
       -DarchetypeVersion=1.0-SNAPSHOT \ 
       -DarchetypeCatalog=local
       
例子：生成3个模块的demo项目
mvn archetype:generate \
       -DgroupId=com.zjkj.scf \
       -DartifactId=order \
       -Dpackage=com.zjkj.scf.order \
       -DarchetypeGroupId=com.zjkj.booster \
       -DarchetypeArtifactId=booster-archetype3 \
       -DarchetypeVersion=1.0-SNAPSHOT \ （填写booster最新版本）
       -DarchetypeCatalog=local
       
说明：
mvn archetype:generate \
       -DgroupId=生成项目的groupId \
       -DartifactId=生成项目的artifactId \
       -Dpackage=生成项目的根包 \
       -DarchetypeGroupId=模板项目的groupId \
       -DarchetypeArtifactId=模板项目的artifactId \
       -DarchetypeVersion=模板项目的版本 \
       -DarchetypeCatalog=local # 是否使用本地的Archetype目录
```

### Windows
```
mvn archetype:generate ^
       -DgroupId=com.zjkj.robot ^
       -DartifactId=commodity ^
       -Dpackage=com.zjkj.robot.commodity ^
       -DarchetypeGroupId=com.zjkj.booster ^
       -DarchetypeArtifactId=booster-archetype3 ^
       -DarchetypeVersion=0.0.6-robot-RELEASE ^
       -DarchetypeCatalog=local
```