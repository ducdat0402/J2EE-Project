package com.predictionmarket.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Trả về index.html cho mọi GET không phải API / static file,
 * để React Router xử lý (SPA).
 */
@Controller
public class SpaController {

    @GetMapping(value = { "/", "/markets", "/markets/**", "/login", "/register", "/leaderboard",
            "/my-bets", "/profile", "/transactions", "/create-market" })
    public String index() {
        return "forward:/index.html";
    }
}
