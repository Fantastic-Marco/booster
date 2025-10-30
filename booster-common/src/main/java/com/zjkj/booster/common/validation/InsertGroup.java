package com.zjkj.booster.common.validation;

/**
 * <pre>
 *     插入组
 * </pre>
 * <pre>
 *     例子:
 *     {@code
 *     VO :
 *      public class Test {
 *          // 电话
 *          @NotEmpty(groups = {InsertGroup.class}, message = "电话不能为空")
 *          private String phone;
 *      }
 *      Controller :
 *      @RequestMapping(value = "/create", method = {RequestMethod.POST})
 *      public void create(@RequestBody @Validated({InsertGroup.class}) final Test testReq) {
 *
 *      }
 *     }
 * </pre>
 *
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/3/16 下午4:10
 */
public interface InsertGroup {
}
