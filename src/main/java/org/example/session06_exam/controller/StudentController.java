package org.example.session06_exam.controller;

import org.example.session06_exam.model.Student;
import org.example.session06_exam.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/students")
public class StudentController {

	private final StudentRepository studentRepository;

	public StudentController(StudentRepository studentRepository) {
		this.studentRepository = studentRepository;
	}

	@GetMapping
	public ResponseEntity<List<Student>> getAllStudents() {
		return ResponseEntity.ok(studentRepository.findAll());
	}

	@GetMapping("/{id}")
	public ResponseEntity<Student> getStudentById(@PathVariable Long id) {
		return studentRepository.findById(id)
				.map(ResponseEntity::ok)
				.orElseGet(() -> ResponseEntity.notFound().build());
	}

	@PostMapping
	public ResponseEntity<Student> createStudent(@RequestBody Student student) {
		student.setId(null);
		Student savedStudent = studentRepository.save(student);
		return ResponseEntity.status(HttpStatus.CREATED).body(savedStudent);
	}

	@PutMapping("/{id}")
	public ResponseEntity<Student> updateStudent(@PathVariable Long id, @RequestBody Student request) {
		Optional<Student> optionalStudent = studentRepository.findById(id);
		if (optionalStudent.isEmpty()) {
			return ResponseEntity.notFound().build();
		}

		Student existingStudent = optionalStudent.get();
		existingStudent.setFullName(request.getFullName());
		existingStudent.setEmail(request.getEmail());
		existingStudent.setGpa(request.getGpa());

		Student updatedStudent = studentRepository.save(existingStudent);
		return ResponseEntity.ok(updatedStudent);
	}

	@PatchMapping("/{id}")
	public ResponseEntity<Student> patchStudent(@PathVariable Long id, @RequestBody Map<String, Object> updates) {
		Optional<Student> optionalStudent = studentRepository.findById(id);
		if (optionalStudent.isEmpty()) {
			return ResponseEntity.notFound().build();
		}

		Student existingStudent = optionalStudent.get();

		if (updates.containsKey("fullName")) {
			existingStudent.setFullName((String) updates.get("fullName"));
		}
		if (updates.containsKey("email")) {
			existingStudent.setEmail((String) updates.get("email"));
		}
		if (updates.containsKey("gpa")) {
			Object gpaValue = updates.get("gpa");
			if (gpaValue instanceof Number number) {
				existingStudent.setGpa(number.doubleValue());
			}
		}

		Student updatedStudent = studentRepository.save(existingStudent);
		return ResponseEntity.ok(updatedStudent);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
		if (!studentRepository.existsById(id)) {
			return ResponseEntity.notFound().build();
		}

		studentRepository.deleteById(id);
		return ResponseEntity.noContent().build();
	}
}
