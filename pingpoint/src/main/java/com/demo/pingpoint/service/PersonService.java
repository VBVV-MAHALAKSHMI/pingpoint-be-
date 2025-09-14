package com.demo.pingpoint.service;

import com.demo.pingpoint.model.Person;
import com.demo.pingpoint.model.EndPoint;
import com.demo.pingpoint.repository.EndPointRepository;
import com.demo.pingpoint.repository.PersonRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import com.demo.pingpoint.dto.RegisterRequest;
import org.springframework.stereotype.Service;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.User;

import java.util.List;
import java.util.ArrayList;
import java.util.Set;

@Service
public class PersonService implements UserDetailsService {

    private final PersonRepository personRepository;
    private final EndPointRepository endPointRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public PersonService(PersonRepository personRepository,
                         EndPointRepository endPointRepository,
                         BCryptPasswordEncoder passwordEncoder) {
        this.personRepository = personRepository;
        this.endPointRepository = endPointRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public BCryptPasswordEncoder getPasswordEncoder() {
        return passwordEncoder;
    }


    public List<Person> getAll() {
        return personRepository.findAll();
    }

    public Person getById(int id) {
        return personRepository.findById(id).orElseThrow();
    }

    public Person create(Person person) {
        person.setId(0);
        return personRepository.save(person);
    }

    public Person update(int id, Person updated) {
        Person existing = getById(id);
        existing.setUsername(updated.getUsername());
        existing.setEmail(updated.getEmail());
        return personRepository.save(existing);
    }

    public void delete(int id) {
        Person existing = getById(id);
        personRepository.delete(existing);
    }

    public Person subscribeToEndpoint(int userId, Long endpointId) {
        Person person = getById(userId);
        EndPoint endpoint = endPointRepository.findById(endpointId).orElseThrow();
        person.getSubscribedEndpoints().add(endpoint);
        return personRepository.save(person);
    }

    public Set<EndPoint> getSubscribedEndpoints(int userId) {
        return getById(userId).getSubscribedEndpoints();
    }

    public Person registerUser(RegisterRequest req) {
        String username = req.getUsername().trim();
        String email = req.getEmail().trim();
        String rawPassword = req.getPassword();

        if (username.isEmpty() || email.isEmpty() || rawPassword.isEmpty()) {
            throw new IllegalArgumentException("Username, email, and password must not be empty");
        }

        String encodedPassword = passwordEncoder.encode(rawPassword);

        Person person = Person.builder()
                .username(username)
                .email(email)
                .password(encodedPassword)
                .roles("ROLE_USER")
                .build();

        try {
            System.out.println("Attempting to save person: " + person);
            Person savedPerson = personRepository.save(person);
            System.out.println("Registration successful for: " + savedPerson.getUsername());
            return savedPerson;
        } catch (Exception e) {
            System.err.println("Error during registration: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Registration failed. Check logs for details.");
        }
    }

    public Person findByUsername(String username) {
        return personRepository.findByUsername(username).orElse(null);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Fetch your person from DB
        Person person = personRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        // For simplicity, empty authorities (roles)
        return new User(person.getUsername(), person.getPassword(), new ArrayList<>());
    }
}


