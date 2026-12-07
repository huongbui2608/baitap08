package vn.iotstar.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ViewController {

    @GetMapping("/")
    public String home() {
        return "redirect:/categories";
    }

    @GetMapping({"/categories", "/admin/categories/ajax"})
    public String categoriesPage() {
        return "categories";
    }

    @GetMapping({"/products", "/admin/products/ajax"})
    public String productsPage() {
        return "products";
    }
}
