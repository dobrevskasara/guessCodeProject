package mk.ukim.finki.wp.guesscodeproject.service;

import mk.ukim.finki.wp.guesscodeproject.model.User;

public interface IUserService {

    User register(String username, String email, String password);

    User findByUsername(String username);

    boolean usernameExists(String username);

    boolean emailExists(String email);
}