package ro.calitateaapei.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** The frontend's routes other than "/" answer with the React app, so a reload keeps the page. */
@Controller
public class SpaController {

  @GetMapping("/login")
  public String login() {
    return "forward:/index.html";
  }
}
