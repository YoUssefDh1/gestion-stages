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
import tn.iit.gestionstages.exception.BusinessRuleException;
import tn.iit.gestionstages.service.CompanyService;
import tn.iit.gestionstages.web.ssr.form.CompanyForm;

@Controller
@RequestMapping("/admin/companies")
@RequiredArgsConstructor
public class AdminCompanyController {

    private static final String LIST_REDIRECT = "redirect:/admin/companies";
    private static final String FORM_VIEW = "admin/companies/form";

    private final CompanyService companyService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("companies", companyService.findAll());
        return "admin/companies/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("companyForm", new CompanyForm());
        return FORM_VIEW;
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("companyForm") CompanyForm form, BindingResult bindingResult,
                         RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            return FORM_VIEW;
        }
        try {
            companyService.create(form.toCommand());
        } catch (BusinessRuleException e) {
            bindingResult.reject("business", e.getMessage());
            return FORM_VIEW;
        }
        success(redirect, "Entreprise ajoutée.");
        return LIST_REDIRECT;
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("companyId", id);
        model.addAttribute("companyForm", CompanyForm.from(companyService.findById(id)));
        return FORM_VIEW;
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("companyForm") CompanyForm form,
                         BindingResult bindingResult, Model model, RedirectAttributes redirect) {
        model.addAttribute("companyId", id);
        if (bindingResult.hasErrors()) {
            return FORM_VIEW;
        }
        try {
            companyService.update(id, form.toCommand());
        } catch (BusinessRuleException e) {
            bindingResult.reject("business", e.getMessage());
            return FORM_VIEW;
        }
        success(redirect, "Entreprise mise à jour.");
        return LIST_REDIRECT;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            companyService.delete(id);
            success(redirect, "Entreprise supprimée.");
        } catch (BusinessRuleException e) {
            error(redirect, e.getMessage());
        }
        return LIST_REDIRECT;
    }
}
