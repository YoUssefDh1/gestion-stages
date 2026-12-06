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
import tn.iit.gestionstages.service.StudentService;
import tn.iit.gestionstages.service.TeacherService;
import tn.iit.gestionstages.web.ssr.form.AssignSupervisorForm;
import tn.iit.gestionstages.web.ssr.form.StudentForm;

@Controller
@RequestMapping("/admin/students")
@RequiredArgsConstructor
public class AdminStudentController {

    private static final String LIST_REDIRECT = "redirect:/admin/students";
    private static final String FORM_VIEW = "admin/students/form";
    private static final String ASSIGN_VIEW = "admin/students/assign";

    private final StudentService studentService;
    private final TeacherService teacherService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("students", studentService.findAll());
        return "admin/students/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("studentForm", new StudentForm());
        return FORM_VIEW;
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("studentForm") StudentForm form, BindingResult bindingResult,
                         RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            return FORM_VIEW;
        }
        try {
            studentService.create(form.toCommand());
        } catch (BusinessRuleException e) {
            bindingResult.reject("business", e.getMessage());
            return FORM_VIEW;
        }
        success(redirect, "Étudiant ajouté. Son compte utilise son email comme identifiant.");
        return LIST_REDIRECT;
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("studentId", id);
        model.addAttribute("studentForm", StudentForm.from(studentService.findById(id)));
        return FORM_VIEW;
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("studentForm") StudentForm form,
                         BindingResult bindingResult, Model model, RedirectAttributes redirect) {
        model.addAttribute("studentId", id);
        if (bindingResult.hasErrors()) {
            return FORM_VIEW;
        }
        try {
            studentService.update(id, form.toCommand());
        } catch (BusinessRuleException e) {
            bindingResult.reject("business", e.getMessage());
            return FORM_VIEW;
        }
        success(redirect, "Étudiant mis à jour.");
        return LIST_REDIRECT;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            studentService.delete(id);
            success(redirect, "Étudiant supprimé.");
        } catch (BusinessRuleException e) {
            error(redirect, e.getMessage());
        }
        return LIST_REDIRECT;
    }

    @GetMapping("/{id}/supervisor")
    public String assignForm(@PathVariable Long id, Model model) {
        AssignSupervisorForm form = new AssignSupervisorForm();
        var student = studentService.findById(id);
        if (student.hasSupervisor()) {
            form.setTeacherId(student.getSupervisor().getId());
        }
        model.addAttribute("assignForm", form);
        return showAssignPage(id, model);
    }

    @PostMapping("/{id}/supervisor")
    public String assign(@PathVariable Long id, @Valid @ModelAttribute("assignForm") AssignSupervisorForm form,
                         BindingResult bindingResult, Model model, RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            return showAssignPage(id, model);
        }
        studentService.assignSupervisor(id, form.getTeacherId());
        success(redirect, "Encadrant affecté.");
        return LIST_REDIRECT;
    }

    @PostMapping("/{id}/supervisor/remove")
    public String removeSupervisor(@PathVariable Long id, RedirectAttributes redirect) {
        studentService.removeSupervisor(id);
        success(redirect, "Affectation retirée.");
        return LIST_REDIRECT;
    }

    private String showAssignPage(Long studentId, Model model) {
        model.addAttribute("student", studentService.findById(studentId));
        model.addAttribute("teachers", teacherService.findAll());
        return ASSIGN_VIEW;
    }
}
