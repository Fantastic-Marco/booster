package ${package}.sdk.constant;


import com.zjkj.booster.common.constant.UrlVersionConstant;

/**
 * @author zhongym
 */
public interface ${rootArtifactIdCapitalized}PathConstant {
    /**
     * 项目名称
     */
    String APPLICATION_NAME = "${rootArtifactId}-service";

    /**
     * 项目前缀路径
     */
    String CONTEXT_PATH = "/${rootArtifactId}";

    /**
     * 项目inner基本路径
     */
    String INNER_BASE_PATH = CONTEXT_PATH + UrlVersionConstant.INNER;
}
