package tn.iit.gestionstages.web.ssr;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.iit.gestionstages.security.JwtTokenService;
import tn.iit.gestionstages.security.SecurityConfig;
import tn.iit.gestionstages.service.CompanyService;
import tn.iit.gestionstages.service.DeliverableService;
import tn.iit.gestionstages.service.InternshipService;
import tn.iit.gestionstages.service.MeetingService;
import tn.iit.gestionstages.service.MilestoneService;
import tn.iit.gestionstages.service.ObservationService;
import tn.iit.gestionstages.service.ProgressReportService;
import tn.iit.gestionstages.service.StatisticsService;
import tn.iit.gestionstages.service.StudentService;
import tn.iit.gestionstages.service.TeacherService;

/**
 * Web-layer slice: real controllers, real Thymeleaf rendering, real security rules,
 * services replaced by mocks. Lets the SSR layer be tested independently of persistence.
 */
@WebMvcTest
@Import(SecurityConfig.class)
public abstract class SsrWebTestSupport {

    @Autowired
    protected MockMvc mvc;

    @MockitoBean
    protected JwtTokenService jwtTokenService;

    @MockitoBean
    protected StudentService studentService;
    @MockitoBean
    protected TeacherService teacherService;
    @MockitoBean
    protected CompanyService companyService;
    @MockitoBean
    protected InternshipService internshipService;
    @MockitoBean
    protected MilestoneService milestoneService;
    @MockitoBean
    protected MeetingService meetingService;
    @MockitoBean
    protected ObservationService observationService;
    @MockitoBean
    protected ProgressReportService progressReportService;
    @MockitoBean
    protected DeliverableService deliverableService;
    @MockitoBean
    protected StatisticsService statisticsService;
}
