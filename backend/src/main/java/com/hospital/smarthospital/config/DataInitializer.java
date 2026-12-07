package com.hospital.smarthospital.config;

import com.hospital.smarthospital.entity.Department;
import com.hospital.smarthospital.entity.Role;
import com.hospital.smarthospital.entity.User;
import com.hospital.smarthospital.repository.DepartmentRepository;
import com.hospital.smarthospital.repository.RoleRepository;
import com.hospital.smarthospital.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (roleRepository.count() == 0) {
            logger.info("Initializing default roles in empty database...");
            Role adminRole = roleRepository.save(new Role(null, "ROLE_ADMIN", "Hospital Administrator with full access"));
            Role doctorRole = roleRepository.save(new Role(null, "ROLE_DOCTOR", "Medical Doctor with clinical record access"));
            Role recepRole = roleRepository.save(new Role(null, "ROLE_RECEPTIONIST", "Front-desk Receptionist for appointments and billing"));

            if (userRepository.count() == 0) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setEmail("admin@smarthospital.org");
                admin.setFullName("System Administrator");
                admin.setPhone("9876543210");
                admin.setRole(adminRole);
                admin.setActive(true);
                userRepository.save(admin);

                User doc = new User();
                doc.setUsername("dr.amit");
                doc.setPassword(passwordEncoder.encode("doctor123"));
                doc.setEmail("amit.sharma@smarthospital.org");
                doc.setFullName("Dr. Amit Sharma");
                doc.setPhone("9876500001");
                doc.setRole(doctorRole);
                doc.setActive(true);
                userRepository.save(doc);

                User recep = new User();
                recep.setUsername("receptionist");
                recep.setPassword(passwordEncoder.encode("recep123"));
                recep.setEmail("reception@smarthospital.org");
                recep.setFullName("Aarav Gupta");
                recep.setPhone("9876500009");
                recep.setRole(recepRole);
                recep.setActive(true);
                userRepository.save(recep);
                logger.info("Default demo users created (admin, dr.amit, receptionist).");
            }
        }

        if (departmentRepository.count() == 0) {
            List<String[]> depts = List.of(
                    new String[]{"Cardiology", "CARD", "Heart and cardiovascular care center", "Dr. Amit Sharma", "Block A, 2nd Floor"},
                    new String[]{"Neurology", "NEUR", "Brain, spine and nervous system care", "Dr. Priya Verma", "Block B, 3rd Floor"},
                    new String[]{"Orthopedics", "ORTH", "Bone, joint and musculoskeletal trauma center", "Dr. Rajesh Patel", "Block A, 1st Floor"},
                    new String[]{"Dermatology", "DERM", "Skin, hair and allergy clinics", "Dr. Sunita Rao", "Block C, Ground Floor"},
                    new String[]{"Pediatrics", "PED", "Child healthcare and adolescent medicine", "Dr. Sneha Joshi", "Block B, 1st Floor"},
                    new String[]{"General Medicine", "GEN", "Primary care and internal medicine", "Dr. Vikram Mehta", "Block A, Ground Floor"},
                    new String[]{"Gynecology", "GYN", "Maternal care and women health services", "Dr. Ananya Sen", "Block C, 2nd Floor"}
            );
            for (String[] d : depts) {
                Department dept = new Department();
                dept.setName(d[0]);
                dept.setCode(d[1]);
                dept.setDescription(d[2]);
                dept.setHeadDoctorName(d[3]);
                dept.setLocation(d[4]);
                dept.setActive(true);
                departmentRepository.save(dept);
            }
            logger.info("Default 7 sample departments initialized.");
        }
    }
}
