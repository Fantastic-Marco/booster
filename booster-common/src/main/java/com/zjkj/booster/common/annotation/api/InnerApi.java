/*
 * Copyright (c) 2020 pig4cloud Authors. All Rights Reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.zjkj.booster.common.annotation.api;

import java.lang.annotation.*;

/**
 * {@code @InnerApi} 用于标记仅用于服务间调用的接口。可以通过{@code @InnerApi(auth = true)}标记是否校验登陆态
 * <p>
 * 请求时必须携带"Inner"请求头
 *
 * <pre>
 * 1、api-gateway 统一移除"Inner"请求头
 *
 * 2、controller方法标记为Inner接口
 * {@code @InnerApi}
 * {@code @GetMapping(value = "/api")}
 * {@code Result<String> get();}
 *
 * 3、Feign接口访问必须带上"Inner=Y"请求头：
 * {@code @InnerApi}
 * {@code @GetMapping(value = "/api")}
 * {@code Result<String> get();}
 * 或者
 *
 * {@code @GetMapping(value = "/api", headers = {"Inner=Y"})}
 * {@code Result<String> get();}
 *
 * 或者
 * {@code @GetMapping("/api")}
 * {@code Result<String> get(@RequestHeader(HeaderParamsConstants.INNER) String inner);}
 * </pre>
 *
 * @author zhongym
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface InnerApi {
    /**
     * @return 是否需要校验登陆态
     */
    boolean auth() default false;
}
