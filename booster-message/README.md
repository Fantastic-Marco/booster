## 使用文档
booster-message主要是为了实现基于本地消息表的消息发送一致性，同时提供消费记录、重试等特性

### 引入sdk依赖
``` xml
<!--mq的sdk-->
<dependency>
     <groupId>com.zjkj.booster</groupId>
     <artifactId>booster-message</artifactId>
     <version>0.0.2</version>
</dependency>
```


### 创建表
[message_record.sql](src/main/resources/META-INF/sql/message_record.sql)


### 消费mq-@RabbitListener加在类上
``` java
@Slf4j
@Component
@RequiredArgsConstructor
@RabbitListener(bindings = @QueueBinding(
          exchange = @Exchange(name = "exchange_test"),
          value = @Queue("queue_test"),
          key = "Key_test"
  ))
public class DemoListener extends BaseMessageHandler {

    /**
     * 业务处理方法
     */
    @Override
    public void onHandle(MqMessage listenerBody) {
        Demo msg = JSONObject.parseObject(listenerBody.getMqContent(), Demo.class);
        log.info("{}",msg);
    }

    @Override
    public String getBizType() {
        // 自定义一下业务类型，不能重复
        return "DEMO_XXX";
    }
}

```

### 消费mq-泛型实现
``` java
@Slf4j
@Component
@RequiredArgsConstructor
@RabbitListener(bindings = @QueueBinding(
          exchange = @Exchange(name = "exchange_test"),
          value = @Queue("queue_test"),
          key = "Key_test"
  ))
public class DemoListener extends GenericMessageHandler<DataDto> {

    /**
     * 业务处理方法
     */
    @Override
    public void onHandle(MqMessage msg,DataDto dto) {
        log.info("{}",msg);
        
    }

    @Override
    public String getBizType() {
        // 自定义一下业务类型，不能重复
        return "DEMO_XXX";
    }
}
```

### 消费mq-@RabbitListener加在方法上
``` java
@Slf4j
@Component
@RequiredArgsConstructor
public class DemoListener extends BaseMessageHandler {

     //默认模板，只需要修改一下Exchange、Queue、key即可
    @RabbitListener(bindings = @QueueBinding(
            exchange = @Exchange(name = "exchange_test"),
            value = @Queue("queue_test"),
            key = "Key_test"
    ))
    @Override
    public void listener(Message message, Channel channel) {
        super.listener(message, channel);
    }

    /**
     * 业务处理方法
     */
    @Override
    public void onHandle(MqMessage listenerBody) {
        Demo msg = JSONObject.parseObject(listenerBody.getMqContent(), Demo.class);
        log.info("{}",msg);
    }

    @Override
    public String getBizType() {
        // 自定义一下业务类型，不能重复
        return "DEMO_XXX";
    }
}

```


### 发送mq
``` java
    @Autowired
    private MessageProducer messageProducer;

    @Transactional
    public void doBuz(){
        //事务方法处理
        
        //事务提交后发送mq
        messageProducer.sendOnAfterCommit(MqMessage.build(
                "exchange_test",
                "Key_test",
                JSON.toJSONString(new Demo())
        ));
    }
```

### mq重试定时器配置
| header | header                                                        |
| ------ |---------------------------------------------------------------|
| 执行器 | http执行器                                                       |
| 任务描述 | xx服务mq重试job                                                   | 
| 调度类型 | CRON                                                          | 
| cron | 0 0/1 * * * ?                                                 | 
| JobHandler | httpJobHandler                                                | 
| 任务参数 | {"method":"POST","url":"/当前服务路径/jobs/mq/retry","param":{}} | 

### 手动重试mq
POST: https://qa1-api.yunbanfang.cn/当前服务路径/jobs/mq/retry
``` json
{
  "messageIds": [6874707452039528496]
}
```


### 手动插入mq记录
#### 调用此接口插入一条mq日志返回Id，再调上面的重试接口即可手动补偿数据
POST: https://qa1-api.yunbanfang.cn/当前服务路径/jobs/mq/record/add
``` json
{
    "type": 0, //类型  1：生产者，2：消息者
    "bizType": "", //消费者类型
    "exchange": "", //交换机
    "queue": "", 
    "routingKey": "", 
    "mqContent": {}, //消息内容json
    "creatorId":"",
    "creatorName":""
}
```

### 插入一条mq记录并且马上执行
POST: https://qa1-api.yunbanfang.cn/当前服务路径/jobs/mq/record/add-exec
``` json
{
    "type": 0, //类型  1：生产者，2：消息者
    "bizType": "", //消费者类型
    "exchange": "", //交换机
    "queue": "", 
    "routingKey": "", 
    "mqContent": {}, //消息内容json
    "creatorId":"",
    "creatorName":""
}
```