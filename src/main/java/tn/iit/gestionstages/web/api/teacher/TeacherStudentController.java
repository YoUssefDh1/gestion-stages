package tn.iit.gestionstages.web.api.teacher;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.iit.gestionstages.security.AppUserPrincipal;
import tn.iit.gestionstages.service.StudentService;
import tn.iit.gestionstages.web.api.dto.SupervisedStudentResponse;

@RestController
@RequestMapping("/api/teacher/students")
@RequiredArgsConstructor
public class TeacherStudentController {

    private final StudentService studentService;

    @GetMapping
    public List<SupervisedStudentResponse> list(@AuthenticationPrincipal AppUserPrincipal principal) {
        return studentService.findBySupervisor(principal.personId()).stream()
                .map(SupervisedStudentResponse::from)
                .toList();
    }
}
