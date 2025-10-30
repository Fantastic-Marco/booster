## 数据权限框架-使用文档
* 根据配置自动添加数据所有者字段查询条件

### 导入依赖
```xml
  <!--基于sso数据简档的数据权限实现-->
  <dependency>
    <groupId>com.zjkj.scf</groupId>
    <artifactId>sso-data-permission</artifactId>
    <version>${sso-center-sdk-version}</version>
  </dependency>
```

### 可自定义OwnerIdProvider （可选）
- 已提供`com.zjkj.scf:sso-data-permission`sdk实现SsoOwnerIdProvider

```java
@Configuration
public class MyConfig {
    @Bean
    public OwnerIdProvider ownerIdProvider(){
        return new OwnerIdProvider(){
            public List<Serializable> get(){
                // 获取当前登录用户
               Long userId = UserContext.getUserId();
               // 查询自有系统的简档配置
               return queryOwnerIdByUserId(userId);
            }
        };
    }
}

```


### 添加配置 
```yaml
booster:
  data:
    permission:
      enabled: true #启用数据权限功能
      global: false #是否全局启用、默认需要在方法上添加注解@DataPermission开启
      cache-in-seconds: 60 # 用户可查看的数据范围id缓存时间
      tables:
        - table-name: style_info
          column-name: creator_id
```


### 使用注解
```java

public class Table1Service{
    private Table1Mapper table1Mapper;

    @DataPermission
    public Table1Vo find(){
        // table1会拼接owner_id查询条件
        table1Mapper.selectPageList(null);
        // table1不会拼接查询条件
        table1Mapper.selectPageList1(null);
    }


    public Table1Vo find1(){
        // table1不会拼接查询条件
        table1Mapper.selectPageList(null);
        // table1不会拼接查询条件
        table1Mapper.selectPageList1(null);
        // table1会拼接owner_id查询条件
        table1Mapper.selectPageList2(null);
        // table1会拼接reviser_id查询条件
        table1Mapper.selectPageList3(null);
    }
}

public interface Table1Mapper extends BaseMapper<Table1> {
    
    List<Table1Vo> selectPageList(DataReq req);

    @DataPermission(enable = false)
    List<Table1Vo> selectPageList1(DataReq req);
    
    @DataPermission
    List<Table1Vo> selectPageList2(DataReq req);

    // 配置特殊的表和字段
    @DataPermission(tables = @Table(value = "table1", column = "reviser_id"))
    List<Table1Vo> selectPageList3(DataReq req);
}
```
