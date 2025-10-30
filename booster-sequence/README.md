# booster

id生成器-[爱克]

### 配置

```yaml

# cosid配置
cosid:
  namespace: ${spring.application.name}
  snowflake:
    enabled: true
    epoch: 1654016400
  machine:
    enabled: true
    distributor:
      type: redis
    guarder:
      enabled: true

```

