package ph.edu.dlsu.lbycpob.gradetrackerwebapp.service;

import org.springframework.stereotype.Service;
import ph.edu.dlsu.lbycpob.gradetrackerwebapp.dto.StudentFormDTO;
import ph.edu.dlsu.lbycpob.gradetrackerwebapp.model.Student;
import ph.edu.dlsu.lbycpob.gradetrackerwebapp.util.GradeCalculator;
import ph.edu.dlsu.lbycpob.gradetrackerwebapp.util.IDVerifier;

@Service
public class GradeService {
    
    public Student buildStudent(StudentFormDTO dto) {

        // Replaces inputLabPerformance() -- compute average of 5 module scores
        double[] moduleScores = {
                dto.getModule1(), dto.getModule2(), dto.getModule3(),
                dto.getModule4(), dto.getModule5()
        };
        double labPerformance = GradeCalculator.computeAverage(moduleScores);

        // Replaces GradeCalculator.computeRawGrade(...) call in inputOneStudent()
        double rawGrade = GradeCalculator.computeRawGrade(
                labPerformance,
                dto.getClassParticipation(),
                dto.getTeacherEvaluation(),
                dto.getPracticalExam(),
                dto.getProject()
        );
        String numericGrade = GradeCalculator.assignNumericGrade(rawGrade);
        char   letterRank   = GradeCalculator.assignLetterRank(rawGrade);

        return new Student(
                dto.getName(),
                dto.getIdNumber(),
                rawGrade,
                numericGrade,
                letterRank
        );
    }

    public String verifyIdNumber(String idNumber) {
        return IDVerifier.validateID(idNumber == null ? "" : idNumber.trim());
    }
}
