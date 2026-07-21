package ph.edu.dlsu.lbycpob.gradetrackerwebapp.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ph.edu.dlsu.lbycpob.gradetrackerwebapp.dto.ClassStatsResult;
import ph.edu.dlsu.lbycpob.gradetrackerwebapp.dto.IDVerifyFormDTO;
import ph.edu.dlsu.lbycpob.gradetrackerwebapp.dto.StudentFormDTO;
import ph.edu.dlsu.lbycpob.gradetrackerwebapp.model.Student;
import ph.edu.dlsu.lbycpob.gradetrackerwebapp.service.GradeService;
import ph.edu.dlsu.lbycpob.gradetrackerwebapp.service.StudentSessionRepository;
import ph.edu.dlsu.lbycpob.gradetrackerwebapp.util.GradeCalculator;
import ph.edu.dlsu.lbycpob.gradetrackerwebapp.util.GradeConstants;
import ph.edu.dlsu.lbycpob.gradetrackerwebapp.util.IDVerifier;

import java.util.List;

@Controller
public class GradeController {

    private final StudentSessionRepository repo;
    private final GradeService gradeService;

    public GradeController(StudentSessionRepository repo, GradeService gradeService) {
        this.repo         = repo;
        this.gradeService = gradeService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("studentCount", repo.getCount());
        model.addAttribute("maxStudents", GradeConstants.MAX_STUDENTS);
        model.addAttribute("repoFull",     repo.isFull());
        return "index";
    }

    @GetMapping("/students/enter")
    public String showEntryForm(Model model) {

        if (!model.containsAttribute("studentForm")) {
            model.addAttribute("studentForm", new StudentFormDTO());
        }
        model.addAttribute("students",     repo.getAllStudents());
        model.addAttribute("studentCount", repo.getCount());
        model.addAttribute("maxStudents",  GradeConstants.MAX_STUDENTS);
        model.addAttribute("repoFull",     repo.isFull());
        model.addAttribute("numModules",   GradeConstants.NUM_MODULES);
        model.addAttribute("minScore",     GradeConstants.MIN_SCORE);
        model.addAttribute("maxScore",     GradeConstants.MAX_SCORE);
        return "enter-students";
    }

    @PostMapping("/students/add")
    public String addStudent(@Valid @ModelAttribute("studentForm") StudentFormDTO dto,
                             BindingResult bindingResult,
                             RedirectAttributes redirectAttrs,
                             Model model) {

        if (!bindingResult.hasErrors()) {
            String idResult = IDVerifier.validateID(dto.getIdNumber());
            if (idResult.startsWith("Invalid")) {
                bindingResult.rejectValue("idNumber", "id.invalid", idResult);
            }
        }
        if (bindingResult.hasErrors()) {

            model.addAttribute("students",     repo.getAllStudents());
            model.addAttribute("studentCount", repo.getCount());
            model.addAttribute("maxStudents",  GradeConstants.MAX_STUDENTS);
            model.addAttribute("repoFull",     repo.isFull());
            model.addAttribute("numModules",   GradeConstants.NUM_MODULES);
            model.addAttribute("minScore",     GradeConstants.MIN_SCORE);
            model.addAttribute("maxScore",     GradeConstants.MAX_SCORE);
            return "enter-students";
        }

        if (repo.isFull()) {
            redirectAttrs.addFlashAttribute("errorMessage",
                    "Maximum of " + GradeConstants.MAX_STUDENTS
                            + " students reached. Clear data to start over.");
            return "redirect:/students/enter";
        }

        Student student = gradeService.buildStudent(dto);
        repo.addStudent(student);

        redirectAttrs.addFlashAttribute("successMessage",
                "Student \"" + student.getName() + "\" added successfully.");
        return "redirect:/students/enter";

    }

    @PostMapping("/students/clear")
    public String clearStudents(RedirectAttributes redirectAttrs) {
        repo.clear();
        redirectAttrs.addFlashAttribute("successMessage", "All student data cleared.");
        return "redirect:/";
    }

    @GetMapping("/report")
    public String viewReport(Model model) {
        List<Student> students = repo.getAllStudents();
        model.addAttribute("students", students);
        model.addAttribute("hasData", !students.isEmpty());

        return "report";
    }

    @GetMapping("/stats")
    public String viewStats(Model model) {
        List<Student> students = repo.getAllStudents();

        if (students.isEmpty()) {
            model.addAttribute("hasData", false);
            return "stats";
        }

        double highest      = students.getFirst().getRawGrade();
        double lowest       = students.getFirst().getRawGrade();
        double sum          = students.getFirst().getRawGrade();
        int    highestIndex = 0;
        int    lowestIndex  = 0;

        for (int i = 1; i < students.size(); i++) {
            double g = students.get(i).getRawGrade();
            sum += g;
            if (g > highest) { highest = g; highestIndex = i; }
            if (g < lowest)  { lowest = g;  lowestIndex = i; }
        }

        double classMean = sum / students.size();

        ClassStatsResult stats = new ClassStatsResult();
        stats.setTotalStudents(students.size());
        stats.setHighestName(students.get(highestIndex).getName());
        stats.setHighestGrade(highest);
        stats.setHighestRank(GradeCalculator.assignLetterRank(highest));
        stats.setLowestName(students.get(lowestIndex).getName());
        stats.setLowestGrade(lowest);
        stats.setLowestRank(GradeCalculator.assignLetterRank(lowest));
        stats.setClassMean(classMean);
        stats.setMeanRank(GradeCalculator.assignLetterRank(classMean));

        model.addAttribute("stats",   stats);
        model.addAttribute("hasData", true);
        return "stats";
    }

    @GetMapping("/verify")
    public String showVerifyForm(Model model) {
        if (!model.containsAttribute("verifyForm")) {
            model.addAttribute("verifyForm", new IDVerifyFormDTO());
        }
        return "verify-id";
    }

    @PostMapping("/verify")
    public String verifyId(@Valid @ModelAttribute("verifyForm") IDVerifyFormDTO dto,
                           BindingResult bindingResult,
                           RedirectAttributes redirectAttrs) {
        if (bindingResult.hasErrors()) {
            return "verify-id";
        }

        String result = gradeService.verifyIdNumber(dto.getIdNumber());
        redirectAttrs.addFlashAttribute("verifyResult", result);
        redirectAttrs.addFlashAttribute("verifiedId",   dto.getIdNumber());
        redirectAttrs.addFlashAttribute("isValid",      !result.startsWith("Invalid"));
        redirectAttrs.addFlashAttribute("verifyForm",   new IDVerifyFormDTO());
        return "redirect:/verify";
    }
}
