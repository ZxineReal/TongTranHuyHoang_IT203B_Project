package dao;

import model.User;

import java.util.List;

public interface UserDao {
    List<User> getAllUsers();
    boolean addUser(User user);
    boolean updateUser(User user);
    boolean deleteUser(int id);
    boolean findUserByName(String keyword);
    User getUserById(int id);
    User login(String username, String password);
    List<User> getSupportStaff();

}