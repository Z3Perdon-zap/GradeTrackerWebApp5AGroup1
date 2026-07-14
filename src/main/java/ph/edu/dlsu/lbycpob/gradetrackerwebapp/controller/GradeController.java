package ph.edu.dlsu.lbycpob.gradetracker.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ph.edu.dlsu.lbycpob.gradetracker.dto.ClassStatsResult;
import ph.edu.dlsu.lbycpob.gradetracker.dto.IDVerifyFormDTO;
import ph.edu.dlsu.lbycpob.gradetracker.dto.StudentFormDTO;
import ph.edu.dlsu.lbycpob.gradetracker.model.Student;
import ph.edu.dlsu.lbycpob.gradetracker.service.GradeService;
import ph.edu.dlsu.lbycpob.gradetracker.service.StudentSessionRepository;
import ph.edu.dlsu.lbycpob.gradetracker.util.GradeCalculator;
import ph.edu.dlsu.lbycpob.gradetracker.util.GradeConstants;
import ph.edu.dlsu.lbycpob.gradetracker.util.IDVerifier;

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