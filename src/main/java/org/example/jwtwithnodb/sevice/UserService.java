package org.example.jwtwithnodb.sevice;



import org.example.jwtwithnodb.model.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class UserService {

    private final Map<String, User> users = new HashMap<>();
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // Register a new user
    public boolean registerUser(String name, String password) {
        if (users.containsKey(name)) {
            return false; // user already exists
        }
        String hash = passwordEncoder.encode(password);
        users.put(name, new User(name, hash));
        return true;
    }

    // Validate login
    public boolean validateUser(String name, String password) {
        User user = users.get(name);
        if (user == null) return false;
        return passwordEncoder.matches(password, user.getPasswordHash());
    }
}

