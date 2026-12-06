package tn.iit.gestionstages.web.ssr.teacher;

final class TeacherRoutes {

    private TeacherRoutes() {
    }

    static String redirectToInternship(Long internshipId) {
        return "redirect:/teacher/internships/" + internshipId;
    }
}
