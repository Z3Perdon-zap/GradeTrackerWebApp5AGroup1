package ph.edu.dlsu.lbycpob.gradetrackerwebapp.service;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;
import ph.edu.dlsu.lbycpob.gradetrackerwebapp.model.Student;
import ph.edu.dlsu.lbycpob.gradetrackerwebapp.util.GradeConstants;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
@SessionScope
public class StudentSessionRepository {

    private final List<Student> students = new ArrayList<>();
    
    public boolean addStudent(Student s) {
        if (students.size() >= GradeConstants.MAX_STUDENTS) return false;
        students.add(s);
        return true;
    }

    public List<Student> getAllStudents() {
        return Collections.unmodifiableList(students);
    }

    public Student getStudent(int index) {
        if (index < 0 || index >= students.size()) return null;
        return students.get(index);
    }

    public int getCount() { return students.size(); }

    public void clear() { students.clear(); }

    public boolean isFull() { return students.size() >= GradeConstants.MAX_STUDENTS; }
}
