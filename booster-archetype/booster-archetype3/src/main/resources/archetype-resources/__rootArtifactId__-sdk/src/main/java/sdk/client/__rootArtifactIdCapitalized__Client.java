package ${package}.sdk.client;

import com.zjkj.booster.common.protocol.DataResponse;
import ${package}.sdk.constant.${rootArtifactIdCapitalized}PathConstant;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * @author zhongym
 */
@FeignClient(contextId = "${rootArtifactIdCapitalized}Client",
        value = ${rootArtifactIdCapitalized}PathConstant.APPLICATION_NAME,
        path = ${rootArtifactIdCapitalized}PathConstant.INNER_BASE_PATH + "/${rootArtifactId}")
public interface ${rootArtifactIdCapitalized}Client {

    /**
     * 详情
     *
     * @param id 主键
     * @return 响应结果
     */
    @GetMapping("/{id}")
    DataResponse<Void> getById(@PathVariable(value = "id") Long id);

}
