package com.example.weather;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@FeignClient(name = "twilioClient", url = "http://localhost:9090")
interface TwilioClient {
    @PostMapping("/api/v1/sms")
    String sendSms(@RequestBody SmsRequest smsRequest);
}
