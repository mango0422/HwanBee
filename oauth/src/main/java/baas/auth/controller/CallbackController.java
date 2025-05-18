package baas.auth.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CallbackController {
    @GetMapping("/callback")
    public String callback(@RequestParam String code, @RequestParam String state) {
        // 인가 코드를 브라우저에 그대로 표시
        return "Authorization code: " + code + ", state: " + state;
    }
}
