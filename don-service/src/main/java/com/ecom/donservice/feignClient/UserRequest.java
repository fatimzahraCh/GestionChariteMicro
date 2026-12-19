package com.ecom.donservice.feignClient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "user-service", url = "${app.user-service.url:}")
public interface UserRequest {

    @GetMapping("/users/{id}")
    UserDto getUserById(@PathVariable("id") Long id);
}