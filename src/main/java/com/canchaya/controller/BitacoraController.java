package com.canchaya.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.canchaya.service.BitacoraService;

@Controller
public class BitacoraController {

    private final BitacoraService service;

    public BitacoraController(BitacoraService service) {
        this.service = service;
    }

    @GetMapping("/bitacora")
    public String ver(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("registros", service.ultimas(q));
        model.addAttribute("q", q);
        return "bitacora";
    }
}