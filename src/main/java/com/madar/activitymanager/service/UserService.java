/**
 * Clasa serviciu pentru gestionarea utilizatorilor si autentificare
 * @author Madar Gabriel
 * @version 10 Decembrie 2025
 */
package com.madar.activitymanager.service;

import com.madar.activitymanager.model.User;
import com.madar.activitymanager.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Optional;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Utilizatorul nu a fost găsit: " + email));

        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                new ArrayList<>());
    }

    /**
     * Inregistreaza un utilizator nou cu validare manuala
     * 
     * @param user utilizatorul de inregistrat
     * @return utilizatorul salvat
     * @throws IllegalArgumentException daca email-ul exista deja
     */
    @Transactional
    public User registerUser(User user) {
        // Regex pentru validare nume (doar litere, spatii, cratime)
        String namePattern = "^[a-zA-ZăâîșțĂÂÎȘȚ\\s\\-]+$";

        // Validare manuala: email unic
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email-ul este deja folosit");
        }

        // Validare manuala: parola
        if (user.getPassword() == null || user.getPassword().length() < 6) {
            throw new IllegalArgumentException("Parola trebuie să aibă cel puțin 6 caractere");
        }

        // Validare manuala: prenume - lungime
        if (user.getFirstName() == null || user.getFirstName().trim().length() < 2) {
            throw new IllegalArgumentException("Prenumele trebuie să aibă cel puțin 2 caractere");
        }

        // Validare manuala: prenume - format (fara cifre sau caractere speciale)
        if (!user.getFirstName().matches(namePattern)) {
            throw new IllegalArgumentException(
                    "Prenumele poate conține doar litere, spații și cratime (fără cifre sau caractere speciale)");
        }

        // Validare manuala: nume - lungime
        if (user.getLastName() == null || user.getLastName().trim().length() < 2) {
            throw new IllegalArgumentException("Numele trebuie să aibă cel puțin 2 caractere");
        }

        // Validare manuala: nume - format (fara cifre sau caractere speciale)
        if (!user.getLastName().matches(namePattern)) {
            throw new IllegalArgumentException(
                    "Numele poate conține doar litere, spații și cratime (fără cifre sau caractere speciale)");
        }

        // Criptare parola
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        return userRepository.save(user);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }
}
