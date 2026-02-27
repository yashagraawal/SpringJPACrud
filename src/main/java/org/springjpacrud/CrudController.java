package org.springjpacrud;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.view.RedirectView;

@Controller
@RequestMapping("/users")
public class CrudController {

    private final UserService userService;

    public CrudController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String usersPage(@RequestParam(name = "editId", required = false) Integer editId, Model model) {
        model.addAttribute("users", userService.getAll());
        if (editId != null) {
            model.addAttribute("user", userService.getById(editId).orElse(null));
        }
        return "index";
    }

    @PostMapping("/save")
    public RedirectView save(Users user) {
        if (user.getId() == null) {
            userService.create(user);
        } else {
            userService.update(user.getId(), user);
        }
        return new RedirectView("/users", true);
    }

    @PostMapping("/{id}/delete")
    public RedirectView delete(@PathVariable("id") Integer id) {
        userService.delete(id);
        return new RedirectView("/users", true);
    }
}
