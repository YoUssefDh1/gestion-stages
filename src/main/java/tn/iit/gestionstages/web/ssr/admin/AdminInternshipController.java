package tn.iit.gestionstages.web.ssr.admin;

import static tn.iit.gestionstages.web.ssr.common.FlashMessages.error;
import static tn.iit.gestionstages.web.ssr.common.FlashMessages.success;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.iit.gestionstages.domain.InternshipStatus;
import tn.iit.gestionstages.exception.BusinessRuleException;
import tn.iit.gestionstages.service.CompanyService;
import tn.iit.gestionstages.service.InternshipService;
import tn.iit.gestionstages.service.StudentService;
import tn.iit.gestionstages.web.ssr.form.InternshipForm;

@Controller
@RequestMapping("/admin/internships")
@RequiredArgsConstructor
public class AdminInternshipController {

    private static final String LIST_REDIRECT = "redirect:/admin/internships";
    private static final String FORM_VIEW = "admin/internships/form";

    private final InternshipService internshipService;
    private final StudentService studentService;
    private final CompanyService companyService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("internships", internshipService.findAll());
        return "admin/internships/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("internship", internshipService.findById(id));
        return "admin/internships/detail";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("internshipForm", new InternshipForm());
        return showForm(null, model);
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("internshipForm") InternshipForm form, BindingResult bindingResult,
                         Model model, RedirectAttributes redirect) {
        if (form.getStudentId() == null) {
            bindingResult.rejectValue("studentId", "required", "L'étudiant est obligatoire");
        }
        if (bindingResult.hasErrors()) {
            return showForm(null, model);
        }
        try {
            internshipService.create(form.toCommand());
        } catch (BusinessRuleException e) {
            bindingResult.reject("business", e.getMessage());
            return showForm(null, model);
        }
        success(redirect, "Stage créé.");
        return LIST_REDIRECT;
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("internshipForm", InternshipForm.from(internshipService.findById(id)));
        return showForm(id, model);
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("internshipForm") InternshipForm form,
                         BindingResult bindingResult, Model model, RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            return showForm(id, model);
        }
        try {
            internshipService.update(id, form.toCommand());
        } catch (BusinessRuleException e) {
            bindingResult.reject("business", e.getMessage());
            return showForm(id, model);
        }
        success(redirect, "Stage mis à jour.");
        return "redirect:/admin/internships/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            internshipService.delete(id);
            success(redirect, "Stage supprimé.");
        } catch (BusinessRuleException e) {
            error(redirect, e.getMessage());
        }
        return LIST_REDIRECT;
    }

    /** On creation the admin picks a student without internship; on edit the student is shown read-only. */
    private String showForm(Long internshipId, Model model) {
        boolean creating = internshipId == null;
        model.addAttribute("internshipId", internshipId);
        model.addAttribute("companies", companyService.findAll());
        model.addAttribute("statuses", InternshipStatus.values());
        if (creating) {
            model.addAttribute("students", studentService.findWithoutInternship());
        } else {
            model.addAttribute("internship", internshipService.findById(internshipId));
        }
        return FORM_VIEW;
    }
}
