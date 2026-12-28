package shop.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class OrderController {

  @GetMapping("/orders")
  String list() {
    return "";
  }

  @PostMapping("/orders")
  String place(String cart) {
    return cart;
  }
}
