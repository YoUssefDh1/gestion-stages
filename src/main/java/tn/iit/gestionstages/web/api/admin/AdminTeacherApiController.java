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
import tn.iit.gestionstages.service.TeacherService;
import tn.iit.gestionstages.web.api.dto.TeacherRequest;
import tn.iit.gestionstages.web.api.dto.TeacherResponse;

@RestController
@RequestMapping("/api/admin/teachers")
@RequiredArgsConstructor
public class AdminTeacherApiController {

    private final TeacherService teacherService;

    @GetMapping
    public List<TeacherResponse> list() {
        return teacherService.findAll().stream().map(TeacherResponse::from).toList();
    }

    @GetMapping("/{id}")
    public TeacherResponse detail(@PathVariable Long id) {
        return TeacherResponse.from(teacherService.findById(id));
    }

    @PostMapping
    public ResponseEntity<TeacherResponse> create(@Valid @RequestBody TeacherRequest request) {
        var created = teacherService.create(request.toCommand());
        return ResponseEntity.created(URI.create("/api/admin/teachers/" + created.getId()))
                .body(TeacherResponse.from(created));
    }

    @PutMapping("/{id}")
    public TeacherResponse update(@PathVariable Long id, @Valid @RequestBody TeacherRequest request) {
        return TeacherResponse.from(teacherService.update(id, request.toCommand()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        teacherService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
