package auca.ac.rw.library.management.Service;

import auca.ac.rw.library.management.model.User;
import auca.ac.rw.library.management.model.UserRole;
import io.micrometer.common.util.StringUtils;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import auca.ac.rw.library.management.model.Gender;
import auca.ac.rw.library.management.model.Location;
import auca.ac.rw.library.management.Repository.UserRepository;
import auca.ac.rw.library.management.config.TokenStorage;
import auca.ac.rw.library.management.dto.UserWithLocationRequest;
import auca.ac.rw.library.management.Repository.LocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final LocationRepository locationRepository;
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private TokenStorage tokenStorage;

    @Autowired
    public UserService(UserRepository userRepository,
            LocationRepository locationRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.locationRepository = locationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User createUser(User user) {
        UUID locationId = user.getLocationId();
        if (locationId == null) {
            throw new IllegalArgumentException("locationId is required");
        }
        Location location = locationRepository.findById(locationId)
                .orElseThrow(() -> new NoSuchElementException("Location not found with ID: " + locationId));
        user.setLocation(location);
        return userRepository.save(user);
    }

    public User getUserById(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found with ID: " + userId));
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User updateUser(UUID userId, User updatedUser) {
        User existingUser = userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found with ID: " + userId));

        if (updatedUser.getLocationId() != null) {
            Location newLocation = locationRepository.findById(updatedUser.getLocationId())
                    .orElseThrow(() -> new NoSuchElementException(
                            "Location not found with ID: " + updatedUser.getLocationId()));
            existingUser.setLocation(newLocation);
        }

        existingUser.setFirstName(updatedUser.getFirstName());
        existingUser.setLastName(updatedUser.getLastName());
        existingUser.setEmail(updatedUser.getEmail());
        existingUser.setPhoneNumber(updatedUser.getPhoneNumber());
        existingUser.setRole(updatedUser.getRole());
        existingUser.setGender(updatedUser.getGender());

        return userRepository.save(existingUser);
    }

    public void deleteUser(UUID userId) {
        if (!userRepository.existsById(userId)) {
            throw new NoSuchElementException("User not found with ID: " + userId);
        }
        userRepository.deleteById(userId);
    }

    public User signup(User user) {
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        System.out.println("Loading user: " + email);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    System.err.println("User not found: " + email);
                    return new UsernameNotFoundException("User not found with email: " + email);
                });

        System.out.println("User found: " + user.getEmail());
        System.out.println("Stored password hash: " + user.getPassword());

        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                Collections.singleton(new SimpleGrantedAuthority(user.getRole().name())));
    }

    public User createUserWithLocation(UserWithLocationRequest request) {

        Location location = new Location();
        location.setLocationName(request.getLocation().getLocationName());
        location.setLocationCode(request.getLocation().getLocationCode());
        location.setLocationType(request.getLocation().getLocationType());

        if (org.springframework.util.StringUtils.hasText(request.getLocation().getParentId())) {
            Location parentLocation = locationRepository.findById(UUID.fromString(request.getLocation().getParentId()))
                    .orElseThrow(() -> new RuntimeException("Parent location not found"));
            location.setParentId(parentLocation.getLocationId());
        }

        Location savedLocation = locationRepository.save(location);

        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(UserRole.valueOf(request.getRole()));
        user.setGender(Gender.valueOf(request.getGender()));
        user.setLocation(savedLocation);

        return userRepository.save(user);
    }

    public void requestPasswordReset(String email) throws MessagingException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String token = UUID.randomUUID().toString();
        tokenStorage.storeToken(token, email);

        String resetLink = "http://localhost:5173/reset-password?token=" + token;
        String emailContent = "<h3>Password Reset Request</h3>" +
                "<p>Click the link below to reset your password:</p>" +
                "<a href='" + resetLink + "'>Reset Password</a>" +
                "<p>This link will expire in 1 hour.</p>";

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);
        helper.setTo(email);
        helper.setSubject("Password Reset Request");
        helper.setText(emailContent, true);
        mailSender.send(message);
    }

    public void resetPassword(String token, String newPassword) {
        String email = tokenStorage.validateToken(token);
        if (email == null) {
            throw new RuntimeException("Invalid or expired reset token");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    public String generateAndSendOtp(String email) throws MessagingException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String otp = String.format("%06d", new Random().nextInt(999999));
        tokenStorage.storeOtp(email, otp);

        String emailContent = "<h3>Your One-Time Password (OTP)</h3>" +
                "<p>Your OTP is: <strong>" + otp + "</strong></p>" +
                "<p>This OTP will expire in 5 minutes.</p>";

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);
        helper.setTo(email);
        helper.setSubject("Your OTP for Login");
        helper.setText(emailContent, true);
        mailSender.send(message);

        return otp;
    }

    public boolean verifyOtp(String email, String otp) {
        return tokenStorage.validateOtp(email, otp);
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
