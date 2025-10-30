package feign.hystrix;

/**
 * <pre>
 *     解决旧项目SDK依赖
 * </pre>
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/6/2 下午3:46
 */
@Deprecated
public interface FallbackFactory<T> extends org.springframework.cloud.openfeign.FallbackFactory<T> {
}
