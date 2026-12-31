package com.tranverse.steps;

import com.thoughtworks.gauge.Step;
import com.tranverse.support.BookingApi;
import com.tranverse.support.Variables;

public class AuthStep {

    @Step("đăng nhập tài khoản admin, lưu token vào <variable>")
    public void login(String variable) {
        Variables.save(variable, BookingApi.login());
    }
}
