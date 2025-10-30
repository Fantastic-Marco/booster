package ${package};

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * @author booster archetype
 * <p>
 * 项目启动类
 */
@EnableFeignClients
@SpringBootApplication
public class ${rootArtifactIdCapitalized}Application {

    public static void main(String[] args) {
        SpringApplication.run(${rootArtifactIdCapitalized}Application.class, args);
    }
}
