package com.gojoego.portfolio.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ProjectController {

    @GetMapping("/projects/moriah")
    public String moriah() {
        return "projects/moriah";
    }

    @GetMapping("/projects/painting-gallery")
    public String paintingGallery() {
        return "projects/painting-gallery";
    }
}
