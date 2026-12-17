package tn.iit.gestionstages.web.api.admin;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.iit.gestionstages.service.StudentService;
import tn.iit.gestionstages.web.api.dto.AssignSupervisorRequest;
import tn.iit.gestionstages.web.api.dto.StudentRequest;
import tn.iit.gestionstages.web.api.dto.StudentResponse;

@RestController
@RequestMapping("/api/admin/students")
@RequiredArgsConstructor
public class AdminStudentApiController {

    private final StudentService studentService;

    @GetMapping
    public List<StudentResponse> list() {
        return studentService.findAll().stream().map(StudentResponse::from).toList();
    }

    @GetMapping("/without-internship")
    public List<StudentResponse> withoutInternship() {
        return studentService.findWithoutInternship().stream().map(StudentResponse::from).toList();
    }

    @GetMapping("/{id}")
    public StudentResponse detail(@PathVariable Long id) {
        return StudentResponse.from(studentService.findById(id));
    }

    @PostMapping
    public ResponseEntity<StudentResponse> create(@Valid @RequestBody StudentRequest request) {
        var created = studentService.create(request.toCommand());
        return ResponseEntity.created(URI.create("/api/admin/students/" + created.getId()))
                .body(StudentResponse.from(created));
    }

    @PutMapping("/{id}")
    public StudentResponse update(@PathVariable Long id, @Valid @RequestBody StudentRequest request) {
        return StudentResponse.from(studentService.update(id, request.toCommand()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        studentService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/supervisor")
    public StudentResponse assignSupervisor(
            @PathVariable Long id, @Valid @RequestBody AssignSupervisorRequest request) {
        return StudentResponse.from(studentService.assignSupervisor(id, request.teacherId()));
    }

    @DeleteMapping("/{id}/supervisor")
    public StudentResponse removeSupervisor(@PathVariable Long id) {
        return StudentResponse.from(studentService.removeSupervisor(id));
    }
}
